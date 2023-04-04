from os import environ

from constants import BETA_RELEASE_PATTERN

RELEASE_TRACK = environ.get('RELEASE_TRACK', '')
BRANCH = environ.get('BRANCH', '')


def is_prerelease(custom_check_list=None):
    if BETA_RELEASE_PATTERN in RELEASE_TRACK.lower() or BETA_RELEASE_PATTERN in BRANCH.lower():
        return True

    if custom_check_list is not None:
        for check_item in custom_check_list:
            if BETA_RELEASE_PATTERN in check_item.lower():
                return True

    return False


if __name__ == '__main__':
    if is_prerelease(environ.get('CUSTOM_CHECK_LIST', None)):
        print("Release is Pre-release")
    else:
        print("Release is not Pre-release")
        exit(1)
