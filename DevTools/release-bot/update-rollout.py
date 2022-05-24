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
USER_FRACTION = 0.5
VERSION_CODE = 1710015231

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

		track_response = service.edits().tracks().update(
			editId=edit_id,
			track=TRACK,
			packageName=PACKAGE_NAME,
			body={u'releases': [{
			u'name': u'15.2.3.1',
			u'versionCodes': VERSION_CODE,
			u'userFraction': USER_FRACTION,
			u'status': u'inProgress',
			}]}).execute()

		print (track_response)
		print ('Track %s is set with releases: %s' % (
			track_response['track'], str(track_response['releases'])))

		commit_request = service.edits().commit(
			editId=edit_id, packageName=PACKAGE_NAME).execute()

		print ('Edit "%s" has been committed' % (commit_request['id']))
	except AccessTokenRefreshError:
		print ('The credentials have been revoked or expired, please re-run the '
			'application to re-authorize')

if __name__ == '__main__':
	main()