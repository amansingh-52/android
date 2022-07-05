import httplib2
from googleapiclient.discovery import build
from oauth2client.service_account import ServiceAccountCredentials
from oauth2client.client import AccessTokenRefreshError

def get_rollout(credentials_json, track, package_name):
    credentials = ServiceAccountCredentials.from_json_keyfile_dict(
          credentials_json, scopes='https://www.googleapis.com/auth/androidpublisher')

    http = httplib2.Http()
    http = credentials.authorize(http)

    service = build('androidpublisher', 'v3', http=http)

    try:
        edit_request = service.edits().insert(body={}, packageName=package_name)
        result = edit_request.execute()
        edit_id = result['id']

        track_result = service.edits().tracks().get(
        editId=edit_id, packageName=package_name, track=track).execute()

        for release in track_result['releases']:
            if 'inProgress' == release['status']:
                current_rollout_percentage = release['userFraction'] * 100
                return current_rollout_percentage, release['versionCodes'], release['name'], 'true', 'Success'

        return '','','', 'false', 'No active release found on %s' % (track)
    except AccessTokenRefreshError:
        print ('The credentials have been revoked or expired, please re-run the '
               'application to re-authorize') 