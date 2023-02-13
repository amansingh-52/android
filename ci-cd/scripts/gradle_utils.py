import os
from os import environ
from re import findall

MAJOR_VERSION_PATTERN = 'def final versionMajor *= *(\\d+)'
MINOR_VERSION_PATTERN = 'def final versionMinor *= *(\\d+)'
PATCH_VERSION_PATTERN = 'def final versionPatch *= *(\\d+)'

VERSION_CODE_PREFIX = 28


def read_gradle_file_data():
    gradle_file = environ['GRADLE_FILE']

    if gradle_file is None:
        print('Gradle File is a required field')
        exit(1)

    with open(gradle_file) as f:
        file_data = f.read()
    return file_data


def write_gradle_file_data(new_file_data):
    gradle_file = environ['GRADLE_FILE']

    if gradle_file is None:
        print('Gradle File is a required field')
        exit(1)

    with open(gradle_file, 'w') as f:
        f.write(new_file_data)


def get_int_version_from_pattern(pattern):
    return int(findall(pattern, read_gradle_file_data())[0])


def get_current_major_version():
    return get_int_version_from_pattern(MAJOR_VERSION_PATTERN)


def get_current_minor_version():
    return get_int_version_from_pattern(MINOR_VERSION_PATTERN)


def get_current_patch_version():
    return get_int_version_from_pattern(PATCH_VERSION_PATTERN)


def get_current_version_code():
    return create_version_code(get_current_major_version(), get_current_minor_version(), get_current_patch_version())


def get_current_version_code_str():
    return create_version_code_str(
        get_current_major_version(), get_current_minor_version(), get_current_patch_version())


def get_current_version_name():
    return create_version_name(get_current_major_version(), get_current_minor_version(), get_current_patch_version())


def get_current_version_name_with_v():
    return create_version_name_with_v(
        get_current_major_version(), get_current_minor_version(), get_current_patch_version())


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
