import httplib2
from googleapiclient.discovery import build
from oauth2client.service_account import ServiceAccountCredentials
from oauth2client.client import AccessTokenRefreshError
import json

def update_rollout(credentials_json, track, package_name, user_fraction, version_code, version_name):
    credentials = ServiceAccountCredentials.from_json_keyfile_dict(
          credentials_json, scopes='https://www.googleapis.com/auth/androidpublisher')

    http = httplib2.Http()
    http = credentials.authorize(http)

    service = build('androidpublisher', 'v3', http=http)

    try:
        edit_request = service.edits().insert(body={}, packageName=package_name)
        result = edit_request.execute()
        edit_id = result['id']
        display_user_fraction = user_fraction
        if (user_fraction==1):
            status = u'completed'
            user_fraction=None
        else:
            status = u'inProgress'
        rollout_body = {u'releases': [{
            u'name': version_name,
            u'versionCodes': version_code,
            u'userFraction': user_fraction,
            u'status': status,
        }]}   


        track_response = service.edits().tracks().update(
            editId=edit_id,
            track=track,
            packageName=package_name,
            body=rollout_body
            ).execute()

        print (track_response)
        print ('Track %s is set with releases: %s' % (
            track_response['track'], str(track_response['releases'])))

        commit_request = service.edits().commit(
            editId=edit_id, packageName=package_name).execute()

        print ('Edit "%s" has been committed' % (commit_request['id']))
        print ('Existing release rollout increased to %d%% on %s: %s' % (display_user_fraction * 100, track, version_name))
    except AccessTokenRefreshError:
        print ('The credentials have been revoked or expired, please re-run the '
            'application to re-authorize') 