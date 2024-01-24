import os
from os import environ
from re import findall

from constants import (MAJOR_VERSION_PATTERN, MINOR_VERSION_PATTERN, PATCH_VERSION_PATTERN, VERSION_CODE_PREFIX,
                       UPDATE_TYPE_MAJOR, UPDATE_TYPE_MINOR_PROD, UPDATE_TYPE_MINOR_BETA, UPDATE_TYPE_PATCH)
from github_api_utils import get_file_data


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


def get_new_version_name_with_v(update_type, repository=None, branch=None):
    new_major_version, new_minor_version, new_patch_version = \
        get_new_versions(update_type,
                         get_current_major_version(repository, branch),
                         get_current_minor_version(repository, branch),
                         get_current_patch_version(repository, branch))

    return create_version_name_with_v(new_major_version, new_minor_version, new_patch_version)


def get_new_versions(update_type, major_version, minor_version, patch_version):
    if update_type == UPDATE_TYPE_MAJOR:
        major_version += 1
        minor_version = 0
        patch_version = 0

    elif update_type == UPDATE_TYPE_MINOR_PROD:
        minor_version += 1
        patch_version = 0

        while minor_version % 2 != 1:
            minor_version += 1

    elif update_type == UPDATE_TYPE_MINOR_BETA:
        minor_version += 1
        patch_version = 0

        while minor_version % 2 != 0:
            minor_version += 1

    elif update_type == UPDATE_TYPE_PATCH:
        patch_version += 1

    else:
        print("Invalid Update Type")
        exit(1)

    if major_version > 999:
        print('Major Version can\'t be more than 999')
        exit(1)
    elif minor_version > 999:
        print('Minor Version can\'t be more than 999')
        exit(1)
    elif patch_version > 9:
        print('Patch Version can\'t be more than 9')
        exit(1)

    return major_version, minor_version, patch_version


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
