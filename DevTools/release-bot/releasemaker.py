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

PACKAGE_NAME = (
    'com.application.zomato'
)

PRODUCTION_TRACK = (
    1,
    5,
    20,
    50,
    99)

BETA_TRACK = (
    10,
    50,
    100)

PROJECT_ID = 'zomato.com:plenary-beach-838'

CRASH_FREE_PERCENT_THRESHOLD = 99.3
TOTAL_USER_BASE = 26249350
TOTAL_BETA_USER_BASE = 110077

def main():
    track = sys.argv[1]
    print (track)
    credentials_string = sys.argv[2]
    # Convert JSON string to dict.
    credentials_json = json.loads(credentials_string)
    # In the private key, 1-char newline got replaced with 2-char '\n'
    credentials_json['private_key'] = credentials_json['private_key'].replace('\\n', '\n')
    current_rollout_percentage, version_code, version_name, active_release_found, message = get_rollout(credentials_json, track)
    if active_release_found == 'true':
        print (current_rollout_percentage, version_code, version_name)
        next_rollout_percentage = getNextValue(track, current_rollout_percentage)
        rollout_update_check = should_update_rollout(credentials_string, track, current_rollout_percentage, version_code, version_name)
        if (rollout_update_check == 'true'):
            print("update rollout")
            update_rollout(credentials_json, track, next_rollout_percentage/100, version_code, version_name)
        else: print ("Error updating rollout - %s\n" % rollout_update_check)
    else: print (message)

def should_update_rollout(credentials_string, track, current_rollout_percentage, version_code, version_name):
    next_rollout_percentage = getNextValue(track, current_rollout_percentage)
    if (next_rollout_percentage is not None and next_rollout_percentage > current_rollout_percentage):
        adoption = getUserAdoption(credentials_string, version_name, track, current_rollout_percentage)
        ideal_adoption = float(current_rollout_percentage/8)
        print ("ideal adoption %s" % ideal_adoption)
        if (adoption > ideal_adoption):
            crash_free_percentage = getUserCrashMetrics(credentials_string, version_name)
            if (crash_free_percentage > CRASH_FREE_PERCENT_THRESHOLD):
                return 'true'
            return ('Crash-free-users percentage is low to %s on %s for %s' % (crash_free_percentage, track, version_name))
        adoptionMessage = adoption    
        if (adoption < 0.01):
            adoptionMessage = "less than 0.01%"        
        return ('Decent adoption awaited (current - %s) on %s: %s\n' % (adoptionMessage, track, version_name))
    return ('Existing release already at maximum specified rollout of %d%% on %s: %s\n' % (current_rollout_percentage, track, version_name))

def getUserAdoption(credentials_string, version_name, track, current_rollout_percentage):
    key_path="temporary.json"
    credentials_json = json.loads(credentials_string)
    json_object = json.dumps(credentials_json, indent = 4) 
    with open(key_path, "w") as outfile: 
        outfile.write(json_object) 
    credentials = service_account.Credentials.from_service_account_file(
        key_path, scopes=["https://www.googleapis.com/auth/cloud-platform"],
    )
    print ("credentials compiled")
    client = bigquery.Client(credentials= credentials,project=PROJECT_ID)
    print ("bigquery client compiled")
    formatted_today = date.today().strftime("%Y%m%d")
    formatted_week_ago = (date.today() - timedelta(days = 7)).strftime("%Y%m%d")
    print("today: %s" % formatted_today)
    print("week ago: %s" % formatted_week_ago)
    sql_query = """
    select count(distinct user_pseudo_id) as users
    FROM `zomato.com:plenary-beach-838.analytics_153126745.events_*`
    WHERE _TABLE_SUFFIX BETWEEN 
    '{}' --@DS_START_DATE 
    and 
    '{}' --@DS_END_DATE
    and
    platform = 'ANDROID'
    and
    app_info.version = '{}'
    """.format(formatted_week_ago, formatted_today, version_name)
    print ("sql query:  %s" % sql_query)
    query_job = client.query(sql_query)
    results = query_job.result() # Wait for the job to complete.
    print ("total rows available: ", results.total_rows)
    if (results.total_rows > 0):
        df = results.to_dataframe()
        print ("df:", df)
        users = df['users'][0]
        print ("users:%s" % users)
        if (track == 'alpha' or track == 'beta'):
            current_beta_user_base = TOTAL_BETA_USER_BASE * (current_rollout_percentage / 100)
            adoption = users / current_beta_user_base * 100
        elif (track == 'production'):
            current_user_base = TOTAL_USER_BASE * (current_rollout_percentage / 100)
            adoption = users / current_user_base * 100
        print ("adoption:%s" % adoption)
        adoption = round(adoption, 2)        
        return adoption
    os.remove(key_path)
    return -1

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
    client = bigquery.Client(credentials= credentials,project=PROJECT_ID)
    print ("bigquery client compiled")
    formatted_today = date.today().strftime("%Y%m%d")
    formatted_yesterday = (date.today() - timedelta(days = 1)).strftime("%Y%m%d")
    print("today: %s" % formatted_today)
    print("yesterday: %s" % formatted_yesterday)
    sql_query = """
    with c as ( SELECT 
    event_date dt
    , user_pseudo_id
    , Count(*) crashes 
    FROM `zomato.com:plenary-beach-838.analytics_153126745.events_*` 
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
    FROM `zomato.com:plenary-beach-838.analytics_153126745.events_*` e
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
    """.format(formatted_yesterday, formatted_today, version_name, formatted_yesterday, formatted_today, version_name)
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

def get_rollout(credentials_json, track):
    credentials = ServiceAccountCredentials.from_json_keyfile_dict(
          credentials_json, scopes='https://www.googleapis.com/auth/androidpublisher')

    http = httplib2.Http()
    http = credentials.authorize(http)

    service = build('androidpublisher', 'v3', http=http)

    try:
        edit_request = service.edits().insert(body={}, packageName=PACKAGE_NAME)
        result = edit_request.execute()
        edit_id = result['id']

        track_result = service.edits().tracks().get(
        editId=edit_id, packageName=PACKAGE_NAME, track=track).execute()

        for release in track_result['releases']:
            if 'inProgress' == release['status']:
                current_rollout_percentage = release['userFraction'] * 100
                return current_rollout_percentage, release['versionCodes'], release['name'], 'true', 'Success'

        return '','','', 'false', 'No active release found on %s\n' % (track)
    except AccessTokenRefreshError:
        print ('The credentials have been revoked or expired, please re-run the '
               'application to re-authorize')


def update_rollout(credentials_json, track, user_fraction, version_code, version_name):
    credentials = ServiceAccountCredentials.from_json_keyfile_dict(
          credentials_json, scopes='https://www.googleapis.com/auth/androidpublisher')

    http = httplib2.Http()
    http = credentials.authorize(http)

    service = build('androidpublisher', 'v3', http=http)

    try:
        edit_request = service.edits().insert(body={}, packageName=PACKAGE_NAME)
        result = edit_request.execute()
        edit_id = result['id']

        track_response = service.edits().tracks().update(
            editId=edit_id,
            track=track,
            packageName=PACKAGE_NAME,
            body={u'releases': [{
            u'name': version_name,
            u'versionCodes': version_code,
            u'userFraction': user_fraction,
            u'status': u'inProgress',
            }]}).execute()

        print (track_response)
        print ('Track %s is set with releases: %s' % (
            track_response['track'], str(track_response['releases'])))

        commit_request = service.edits().commit(
            editId=edit_id, packageName=PACKAGE_NAME).execute()

        print ('Edit "%s" has been committed' % (commit_request['id']))
        print ('Existing release rollout increased to %d%% on %s: %s\n' % (user_fraction * 100, track, version_name))
    except AccessTokenRefreshError:
        print ('The credentials have been revoked or expired, please re-run the '
            'application to re-authorize')

if __name__ == '__main__':
    main()
