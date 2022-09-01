import httplib2
import os
import sys
import json
import pandas
from googleapiclient.discovery import build
from oauth2client.service_account import ServiceAccountCredentials
from oauth2client.client import AccessTokenRefreshError
from google.cloud import bigquery
from google.oauth2 import service_account
from datetime import date
from datetime import timedelta
from updateRollout import update_rollout
from getRollout import get_rollout
from uploadRelease import upload_bundle

PACKAGE_NAME = (
    'com.grofers.customerapp'
)

PRODUCTION_TRACK = (
    1,
    5,
    10,
    20,
    50,
    99)

BETA_TRACK = (
    1,
    5,
    50,
    99,
    100)

PROJECT_ID = 'grofers-consumer-app'

CRASH_FREE_PERCENT_THRESHOLD = 99.3
DEFAULT_USER_FRACTION = 0.01

def main():
    track = sys.argv[1]
    credentials_string = sys.argv[2]
    # Convert JSON string to dict.
    credentials_json = json.loads(credentials_string)
    # In the private key, 1-char newline got replaced with 2-char '\n'
    credentials_json['private_key'] = credentials_json['private_key'].replace('\\n', '\n')

    action = sys.argv[3]
    if action == 'upload-aab':
        aab_path = sys.argv[4]
        version_name = sys.argv[5]
        upload_bundle(credentials_json, track, PACKAGE_NAME, aab_path, DEFAULT_USER_FRACTION, version_name)
    elif action == 'update-rollout':
        current_rollout_percentage, version_code, version_name, active_release_found, message = get_rollout(credentials_json, track, PACKAGE_NAME)
        if active_release_found == 'true':
            print (current_rollout_percentage, version_code, version_name)
            next_rollout_percentage = getNextValue(track, current_rollout_percentage)
            bigquery_credentials_string = sys.argv[4]
            rollout_update_check = should_update_rollout(bigquery_credentials_string, track, current_rollout_percentage, version_code, version_name)
            if (rollout_update_check == 'true'):
                print("update rollout")
                update_rollout(credentials_json, track, PACKAGE_NAME,next_rollout_percentage/100, version_code, version_name)
            else: print ("Error updating rollout - %s" % rollout_update_check)
        else: print (message)
    else: print ("Invalid action")

def should_update_rollout(credentials_string, track, current_rollout_percentage, version_code, version_name):
    next_rollout_percentage = getNextValue(track, current_rollout_percentage)
    if (next_rollout_percentage is not None and next_rollout_percentage > current_rollout_percentage):
        crash_free_percentage = getUserCrashMetrics(credentials_string, version_name)
        if (crash_free_percentage > CRASH_FREE_PERCENT_THRESHOLD):
            return 'true'
        return ('Crash-free-users percentage is low to %s on %s for %s' % (crash_free_percentage, track, version_name))    
    return ('Existing release already at maximum specified rollout of %d%% on %s: %s' % (current_rollout_percentage, track, version_name))

def getUserCrashMetrics(credentials_string, version_name):
    key_path="temporary.json"
    credentials_json = json.loads(credentials_string)
    json_object = json.dumps(credentials_json, indent = 4) 
    with open(key_path, "w") as outfile: 
        outfile.write(json_object) 
    credentials = service_account.Credentials.from_service_account_file(
        key_path, scopes=["https://www.googleapis.com/auth/cloud-platform"],
    )
    print ("credentials compiled")
    version_name_formatted=version_name.replace("v", "")
    client = bigquery.Client(credentials= credentials,project=PROJECT_ID)
    print ("bigquery client compiled")
    formatted_today = date.today().strftime("%Y%m%d")
    formatted_yesterday = (date.today() - timedelta(days = 3)).strftime("%Y%m%d")
    print("today: %s" % formatted_today)
    print("from: %s" % formatted_yesterday)
    sql_query = """
    with c as ( SELECT 
    event_date dt
    , user_pseudo_id
    , Count(*) crashes 
    FROM `grofers-consumer-app.analytics_152023780.events_*` 
    WHERE 
    _TABLE_SUFFIX BETWEEN 
    '{}' --@DS_START_DATE 
    and
    '{}' --@DS_END_DATE
    and
    event_name = 'app_exception'
    and
    platform = 'ANDROID'
    and
    app_info.version = '{}'
    GROUP BY 1,2
    )
    select 
    e.event_date dt
    ,e.platform
    ,count(distinct e.user_pseudo_id)                                                       as users
    ,count(distinct (if(c.user_pseudo_id is not null, c.user_pseudo_id, null)))             as crashedUsers
    ,count(distinct (if(c.user_pseudo_id is     null, e.user_pseudo_id, null)))             as crashFreeUsers
    ,sum(c.crashes)                                                                         as crashes
    FROM `grofers-consumer-app.analytics_152023780.events_*` e
    left join c on c.user_pseudo_id = e.user_pseudo_id and c.dt=e.event_date
    WHERE 
    _TABLE_SUFFIX BETWEEN 
    '{}' --@DS_START_DATE 
    and
    '{}' --@DS_END_DATE
    and
    e.platform = 'ANDROID'
    and
    e.app_info.version = '{}'
    GROUP BY 1,2
    ORDER BY 1 
    """.format(formatted_yesterday, formatted_today, version_name_formatted, formatted_yesterday, formatted_today, version_name_formatted)
    print ("sql query:  %s" % sql_query)
    query_job = client.query(sql_query)
    results = query_job.result() # Wait for the job to complete.
    print ("total rows available: ", results.total_rows)
    if (results.total_rows > 0):
        df = results.to_dataframe()
        print ("df:", df)
        users = df['users'][0]
        crashedUsers = df['crashedUsers'][0]
        crashFreeUsers = df['crashFreeUsers'][0]
        crashes = df['crashes'][0]
        print ("users:%s, crashedUsers:%s, crashes:%s" % (users, crashedUsers, crashFreeUsers))
        crash_free_percentage = crashFreeUsers / users * 100
        print ("crashFreePercentage:%s" % crash_free_percentage)
        return crash_free_percentage
    os.remove(key_path)
    return -1

def getNextValue(track, value):
    arr = []
    if (track == 'alpha' or track == 'beta'):
        arr = BETA_TRACK
    elif (track == 'production'):
        arr = PRODUCTION_TRACK
    for i in range(0, len(arr), 1):
        if (arr[i] > value):
            return arr[i]

if __name__ == '__main__':
    main()