from os import environ

from github_api_utils import get_releases_from_github
from gradle_utils import get_current_version_name_with_v

RELEASES_URL_PATTERN = 'https://api.github.com/repos/grofers/{0}/releases'


def is_release_required(repository, current_version):
    response = get_releases_from_github(repository)

    if not current_version.startswith('v'):
        current_version_with_v = 'v{0}'.format(current_version)
        current_version_without_v = current_version
    else:
        current_version_with_v = current_version
        current_version_without_v = current_version[1:]

    for release in response:
        if release['tag_name'] == current_version_with_v or release['tag_name'] == current_version_without_v:
            return False
        elif release['name'] == current_version_with_v or release['name'] == current_version_without_v:
            return False

    return True


if __name__ == '__main__':
    REPOSITORY = environ['REPOSITORY']

    if REPOSITORY is None:
        print('Repository is a required field')
        exit(1)

    if is_release_required(REPOSITORY, get_current_version_name_with_v()):
        print("Release is required")
    else:
        print("Release is not required")
        exit(1)
