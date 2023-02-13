from os import environ

from playstore_api_utils import get_release_status


def check_playstore_release_validity(credentials_json, package_name, track):
    release_status = get_release_status(credentials_json, package_name, track)
    if release_status == 'inProgress':
        return False
    else:
        return True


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

    if check_playstore_release_validity(SERVICE_ACCOUNT_JSON_PATH, PACKAGE_NAME, RELEASE_TRACK):
        print('Previous Release is 100% rolled out. You can continue with this release.')
    else:
        print('Previous Release is still in progress. Please halt the previous release to create a new one.')
        exit(1)
