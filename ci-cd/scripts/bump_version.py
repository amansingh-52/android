from os import environ, system
from re import sub, findall

from gradle_utils import MAJOR_VERSION_PATTERN, MINOR_VERSION_PATTERN, PATCH_VERSION_PATTERN, \
    read_gradle_file_data, write_gradle_file_data, \
    get_current_major_version, get_current_minor_version, get_current_patch_version, \
    get_current_version_name, get_current_version_code, create_version_code, create_version_name

MAJOR_VERSION_REPLACEMENT_PATTERN = 'def final versionMajor = {0}'
MINOR_VERSION_REPLACEMENT_PATTERN = 'def final versionMinor = {0}'
PATCH_VERSION_REPLACEMENT_PATTERN = 'def final versionPatch = {0}'

VERSION_EXAMPLE_PATTERN = '\/\/ Ex: \(*(\\d+)\) -> MAJOR VERSION: *(\\d+) \| MINOR\(BETA\/PROD\) VERSION: *(\\d+)\/*(\\d+) \| PATCH VERSION: *(\\d+)'
VERSION_EXAMPLE_REPLACEMENT_PATTERN = '// Ex: ({0}) -> MAJOR VERSION: {1} | MINOR(BETA/PROD) VERSION: {2}/{3} | PATCH VERSION: {4}'

UPDATE_TYPE_MAJOR = 'major'
UPDATE_TYPE_MINOR_PROD = 'minor-prod'
UPDATE_TYPE_MINOR_BETA = 'minor-beta'
UPDATE_TYPE_PATCH = 'patch'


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


def bump_version(repository, update_type, gradle_file, ci_type):
    branch = None
    if update_type == UPDATE_TYPE_MINOR_PROD and ci_type == "BRANCH_CUT":
        branch = "beta_release"

    current_version_name = get_current_version_name(repository, branch)
    print("Current Version Code: {0} and Current Version Name: {1}".format(
        get_current_version_code(repository, branch), current_version_name))

    new_major_version, new_minor_version, new_patch_version = \
        get_new_versions(update_type,
                         get_current_major_version(repository, branch),
                         get_current_minor_version(repository, branch),
                         get_current_patch_version(repository, branch))

    new_version_code = create_version_code(new_major_version, new_minor_version, new_patch_version)
    new_version_name = create_version_name(new_major_version, new_minor_version, new_patch_version)
    print("New Version Code: {0} and New Version Name: {1}".format(new_version_code, new_version_name))

    new_file_data = sub(MAJOR_VERSION_PATTERN,
                        MAJOR_VERSION_REPLACEMENT_PATTERN.format(new_major_version),
                        read_gradle_file_data())

    new_file_data = sub(MINOR_VERSION_PATTERN,
                        MINOR_VERSION_REPLACEMENT_PATTERN.format(new_minor_version),
                        new_file_data)

    new_file_data = sub(PATCH_VERSION_PATTERN,
                        PATCH_VERSION_REPLACEMENT_PATTERN.format(new_patch_version),
                        new_file_data)

    if update_type == UPDATE_TYPE_PATCH:
        example_data = findall(VERSION_EXAMPLE_PATTERN, read_gradle_file_data())[0]
        new_file_data = sub(VERSION_EXAMPLE_PATTERN,
                            VERSION_EXAMPLE_REPLACEMENT_PATTERN.format(new_version_code,
                                                                       example_data[1],
                                                                       example_data[2],
                                                                       example_data[3],
                                                                       '%01d' % new_patch_version),
                            new_file_data)
    else:
        if update_type == UPDATE_TYPE_MINOR_PROD:
            version_example_replacement_pattern = VERSION_EXAMPLE_REPLACEMENT_PATTERN \
                .format(new_version_code,
                        '%03d' % new_major_version,
                        '%03d' % (new_minor_version - 1),
                        '%03d' % new_minor_version,
                        '%01d' % new_patch_version)
        elif update_type == UPDATE_TYPE_MINOR_BETA:
            version_example_replacement_pattern = VERSION_EXAMPLE_REPLACEMENT_PATTERN \
                .format(new_version_code,
                        '%03d' % new_major_version,
                        '%03d' % new_minor_version,
                        '%03d' % (new_minor_version + 1),
                        '%01d' % new_patch_version)
        else:
            version_example_replacement_pattern = VERSION_EXAMPLE_REPLACEMENT_PATTERN \
                .format(new_version_code,
                        '%03d' % new_major_version,
                        '%03d' % new_minor_version,
                        '%03d' % (new_minor_version + 1),
                        '%01d' % new_patch_version)

        new_file_data = sub(VERSION_EXAMPLE_PATTERN, version_example_replacement_pattern, new_file_data)

    write_gradle_file_data(new_file_data)

    system('git add {0}'.format(gradle_file))
    system('git commit -S -m "Version Bumped from {0} to {1}"'.format(current_version_name, new_version_name))
    system('git push')


if __name__ == '__main__':
    REPOSITORY = environ['REPOSITORY']
    UPDATE_TYPE = environ['UPDATE_TYPE']
    GRADLE_FILE = environ['GRADLE_FILE']
    CI_TYPE = environ.get('CI_TYPE', None)

    if REPOSITORY is None:
        print('Repository is a required field')
        exit(1)
    elif GRADLE_FILE is None:
        print('Gradle File is a required field')
        exit(1)
    elif UPDATE_TYPE is None:
        print('Update Type is a required field')
        exit(1)

    bump_version(REPOSITORY, UPDATE_TYPE, GRADLE_FILE, CI_TYPE)
