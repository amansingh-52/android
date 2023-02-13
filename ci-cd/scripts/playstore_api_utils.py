from os import environ

import httplib2
from googleapiclient.discovery import build
from oauth2client.client import AccessTokenRefreshError
from oauth2client.service_account import ServiceAccountCredentials


def get_latest_release(credentials_json, package_name, track):
    credentials = ServiceAccountCredentials.from_json_keyfile_name(
        credentials_json, scopes='https://www.googleapis.com/auth/androidpublisher')

    http = httplib2.Http()
    http = credentials.authorize(http)

    service = build('androidpublisher', 'v3', http=http)

    try:
        result = service.edits().insert(body={}, packageName=package_name).execute()

        track_result = service.edits().tracks() \
            .get(editId=result['id'], packageName=package_name, track=track).execute()

        print(track_result)

        return track_result['releases'][0]

    except AccessTokenRefreshError:
        print('The credentials have been revoked or expired, please re-run the application to re-authorize')

    return None


def get_rollout_percentage(credentials_json, package_name, track):
    latest_release = get_latest_release(credentials_json, package_name, track)

    if latest_release is not None:
        if 'userFraction' in latest_release:
            return int(latest_release['userFraction'] * 100)

    return 0


def get_release_status(credentials_json, package_name, track):
    latest_release = get_latest_release(credentials_json, package_name, track)

    if latest_release is not None:
        if 'status' in latest_release:
            return latest_release['status']

    return None


if __name__ == '__main__':
    SERVICE_ACCOUNT_JSON_PATH = environ['SERVICE_ACCOUNT_JSON_PATH']
    PACKAGE_NAME = environ['PACKAGE_NAME']
    RELEASE_TRACK = environ['RELEASE_TRACK']

    if SERVICE_ACCOUNT_JSON_PATH is None:
        print('Service Account JSON Path is a required field')
        exit(1)
    elif PACKAGE_NAME is None:
        print('Package Name is a required field')
        exit(1)
    elif RELEASE_TRACK is None:
        print('Release Track is a required field')
        exit(1)

    print(get_latest_release(SERVICE_ACCOUNT_JSON_PATH, PACKAGE_NAME, RELEASE_TRACK))
