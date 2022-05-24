import httplib2
from googleapiclient.discovery import build
from oauth2client.service_account import ServiceAccountCredentials
from oauth2client.client import AccessTokenRefreshError

PACKAGE_NAME = (
    'com.application.zomato'
)
TRACK = (
    'alpha' # can be one of 'alpha', 'beta', or 'production'
)

def main():
  credentials = ServiceAccountCredentials.from_json_keyfile_name(
    'key.json',
    scopes='https://www.googleapis.com/auth/androidpublisher')

  http = httplib2.Http()
  http = credentials.authorize(http)

  service = build('androidpublisher', 'v3', http=http)

  try:
    edit_request = service.edits().insert(body={}, packageName=PACKAGE_NAME)
    result = edit_request.execute()
    edit_id = result['id']

    track_result = service.edits().tracks().get(
    editId=edit_id, packageName=PACKAGE_NAME, track=TRACK).execute()

    print (track_result)
    for release in track_result['releases']:
        if ('userFraction' in release):
            rolloutPercentage = release['userFraction'] * 100
            if (rolloutPercentage < 100):
                message = "Rollout is on {}%".format(rolloutPercentage)
                print (message)

  except AccessTokenRefreshError:
    print ('The credentials have been revoked or expired, please re-run the '
           'application to re-authorize')

if __name__ == '__main__':
  main()