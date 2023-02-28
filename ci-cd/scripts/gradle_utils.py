import os
from os import environ
from re import findall

from github_api_utils import get_file_data

MAJOR_VERSION_PATTERN = 'def final versionMajor *= *(\\d+)'
MINOR_VERSION_PATTERN = 'def final versionMinor *= *(\\d+)'
PATCH_VERSION_PATTERN = 'def final versionPatch *= *(\\d+)'

VERSION_CODE_PREFIX = 28


def read_gradle_file_data(repository=None, branch=None):
    gradle_file = environ['GRADLE_FILE']

    if gradle_file is None:
        print('Gradle File is a required field')
        exit(1)

    if branch is None or repository is None:
        with open(gradle_file) as f:
            file_data = f.read()
    else:
        file_data = get_file_data(repository, branch, gradle_file)

    return file_data


def write_gradle_file_data(new_file_data):
    gradle_file = environ['GRADLE_FILE']

    if gradle_file is None:
        print('Gradle File is a required field')
        exit(1)

    with open(gradle_file, 'w') as f:
        f.write(new_file_data)


def get_int_version_from_pattern(pattern, repository=None, branch=None):
    return int(findall(pattern, read_gradle_file_data(repository, branch))[0])


def get_current_major_version(repository=None, branch=None):
    return get_int_version_from_pattern(MAJOR_VERSION_PATTERN, repository, branch)


def get_current_minor_version(repository=None, branch=None):
    return get_int_version_from_pattern(MINOR_VERSION_PATTERN, repository, branch)


def get_current_patch_version(repository=None, branch=None):
    return get_int_version_from_pattern(PATCH_VERSION_PATTERN, repository, branch)


def get_current_version_code(repository=None, branch=None):
    return create_version_code(
        get_current_major_version(repository, branch),
        get_current_minor_version(repository, branch),
        get_current_patch_version(repository, branch))


def get_current_version_code_str(repository=None, branch=None):
    return create_version_code_str(
        get_current_major_version(repository, branch),
        get_current_minor_version(repository, branch),
        get_current_patch_version(repository, branch))


def get_current_version_name(repository=None, branch=None):
    return create_version_name(
        get_current_major_version(repository, branch),
        get_current_minor_version(repository, branch),
        get_current_patch_version(repository, branch))


def get_current_version_name_with_v(repository=None, branch=None):
    return create_version_name_with_v(
        get_current_major_version(repository, branch),
        get_current_minor_version(repository, branch),
        get_current_patch_version(repository, branch))


def create_version_code(major_version, minor_version, patch_version):
    return VERSION_CODE_PREFIX * 10000000 + major_version * 10000 + minor_version * 10 + patch_version


def create_version_code_str(major_version, minor_version, patch_version):
    return str(create_version_code(major_version, minor_version, patch_version))


def create_version_name(major_version, minor_version, patch_version):
    return '%d.%d.%d' % (major_version, minor_version, patch_version)


def create_version_name_with_v(major_version, minor_version, patch_version):
    return "v{0}".format(create_version_name(major_version, minor_version, patch_version))


if __name__ == '__main__':
    env_file = os.getenv('GITHUB_ENV')
    with open(env_file, "a") as env:
        env.write("VERSION_TAG={0}".format(get_current_version_name_with_v()))
