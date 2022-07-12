import httplib2
from googleapiclient.discovery import build
from oauth2client.service_account import ServiceAccountCredentials
from oauth2client.client import AccessTokenRefreshError
import os
import sys
import json
from updateRollout import update_rollout

def upload_bundle(
    credentials_json,
    track,
    package_name,
    aab_file,
    user_fraction,
    version_name,
    ):
    credentials = \
        ServiceAccountCredentials.from_json_keyfile_dict(credentials_json,
            scopes='https://www.googleapis.com/auth/androidpublisher')

    http = httplib2.Http()
    http = credentials.authorize(http)

    service = build('androidpublisher', 'v3', http=http)

    try:
        edit_request = service.edits().insert(body={},
                packageName=package_name)
        result = edit_request.execute()
        edit_id = result['id']
        aab_response = service.edits().bundles().upload(editId=edit_id,
                packageName=package_name, media_body=aab_file, media_mime_type="application/octet-stream").execute()
        version_code = aab_response['versionCode']
        print ('Version code %d has been uploaded' % version_code)

        rollout_body = {u'releases': [{
            u'name': version_name,
            u'versionCodes': version_code,
            u'userFraction': user_fraction,
            u'status': u'inProgress',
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

        return 'success'
    except AccessTokenRefreshError:

        print ('The credentials have been revoked or expired, please re-run the application to re-authorize')
        return 'failure'