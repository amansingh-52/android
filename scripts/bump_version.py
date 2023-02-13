import os
import re

# Documentation:
# https://grofers.atlassian.net/wiki/spaces/PF/pages/2729017347/App+Versioning
# Usage: UPDATE_TYPE='major/minor/patch/beta' python bump_version.py

GRADLE_FILE = './../blinkit/build.gradle'

VERSION_NAME_PATTERN = 'def *appVersionName *= *\"(.*)\" // USE "python bump_version.py" with UPDATE_TYPE and BRANCH_NAME'
VERSION_CODE_PATTERN = 'def *appVersionCode *= *(28(\d\d\d)(\d\d)(\d\d)) // WARNING: ALWAYS USE SCRIPT TO UPDATE THE VERSIONS'
VERSION_EXAMPLE_PATTERN = '\/\/ *eg. *\((\d*)\) *-> *MAJOR/BETA *APP *VER: *(\d\d\d) *\| *MINOR VERSION: *(\d\d) *\| *PATCH *VERSION: *(\d\d)'

VERSION_NAME_REPLACEMENT_PATTERN = 'def appVersionName = "{0}" // USE "python bump_version.py" with UPDATE_TYPE and BRANCH_NAME'
VERSION_CODE_REPLACEMENT_PATTERN = 'def appVersionCode = {0} // WARNING: ALWAYS USE SCRIPT TO UPDATE THE VERSIONS'
VERSION_EXAMPLE_REPLACEMENT_PATTERN = '// eg. ({0}) -> MAJOR/BETA APP VER: {1} | MINOR VERSION: {2} | PATCH VERSION: {3}'

MAJOR_VERSION_PATTERN = 'def final versionMajor *= *(\\d+)'
MINOR_VERSION_PATTERN = 'def final versionMinor *= *(\\d+)'
PATCH_VERSION_PATTERN = 'def final versionPatch *= *(\\d+)'

VERSION_CODE_PREFIX = '28'

UPDATE_TYPE_MAJOR = 'major'
UPDATE_TYPE_BETA = 'beta'
UPDATE_TYPE_MINOR = 'minor'
UPDATE_TYPE_PATCH = 'patch'

UPDATE_TYPE = os.environ.get('UPDATE_TYPE', '')
BRANCH = os.environ.get('BRANCH')


def get_new_version_code(current_version_code):
    major_version = int(current_version_code[1])
    minor_version = int(current_version_code[2])
    patch_version = int(current_version_code[3])

    if UPDATE_TYPE == UPDATE_TYPE_MAJOR:
        major_version += 1
        minor_version = 0
        patch_version = 0

    elif UPDATE_TYPE == UPDATE_TYPE_BETA:
        major_version += 1
        minor_version = 0
        patch_version = 0

    elif UPDATE_TYPE == UPDATE_TYPE_MINOR:
        minor_version += 1
        patch_version = 0

    elif UPDATE_TYPE == UPDATE_TYPE_PATCH:
        patch_version += 1

    else:
        print("Invalid Update Type")
        exit(1)

    new_version_code = '%s%03d%02d%02d' % (
        VERSION_CODE_PREFIX, major_version, minor_version, patch_version)

    return new_version_code


def get_new_version_name(current_version_name):
    version_tokens = current_version_name.split('.')

    major_version = int(version_tokens[0])
    minor_version = int(version_tokens[1])
    patch_version = int(version_tokens[2])

    new_version_tokens = []

    if UPDATE_TYPE == UPDATE_TYPE_MAJOR:
        major_version += 1
        minor_version = 0
        patch_version = 0

    elif UPDATE_TYPE == UPDATE_TYPE_BETA:
        major_version += 1
        minor_version = 0
        patch_version = 0

    elif UPDATE_TYPE == UPDATE_TYPE_MINOR:
        minor_version += 1
        patch_version = 0

    elif UPDATE_TYPE == UPDATE_TYPE_PATCH:
        patch_version += 1

    else:
        print("Invalid Update Type")
        exit(1)

    if major_version > 999:
        print('Major Version can\'t be more than 999')
        exit(1)
    elif minor_version > 99:
        print('Minor Version can\'t be more than 99')
        exit(1)
    elif patch_version > 99:
        print('Patch Version can\'t be more than 99')
        exit(1)

    new_version_tokens.append(str(major_version))
    new_version_tokens.append(str(minor_version))
    new_version_tokens.append(str(patch_version))

    new_version_name = '.'.join(new_version_tokens)
    return new_version_name


def bump_version():
    local_branch = os.popen('git branch --show-current').read()

    os.system('git stash')
    if BRANCH:
        os.system('git checkout {0}'.format(BRANCH))
        os.system('git pull origin {0}'.format(BRANCH))

    with open(GRADLE_FILE) as f:
        file_data = f.read()

    current_version_name = re.findall(VERSION_NAME_PATTERN, file_data)[0]
    print("Current Version Name: {0}".format(current_version_name))

    current_version_code = re.findall(VERSION_CODE_PATTERN, file_data)[0]
    print("Current Version Code: {0}".format(current_version_code[0]))

    new_version_name = get_new_version_name(current_version_name)
    print("New Version Name: {0}".format(new_version_name))

    new_version_code = get_new_version_code(current_version_code)
    print("New Version Code: {0}".format(new_version_code))

    new_file_data = re.sub(
        VERSION_NAME_PATTERN, VERSION_NAME_REPLACEMENT_PATTERN.format(new_version_name), file_data)

    new_file_data = re.sub(
        VERSION_CODE_PATTERN, VERSION_CODE_REPLACEMENT_PATTERN.format(new_version_code), new_file_data)

    new_file_data = re.sub(VERSION_EXAMPLE_PATTERN, VERSION_EXAMPLE_REPLACEMENT_PATTERN.format(
        new_version_code, new_version_code[2:5], new_version_code[5:7], new_version_code[7:9]), new_file_data)

    with open(GRADLE_FILE, 'w') as f:
        f.write(new_file_data)

    os.system('git add {0}'.format(GRADLE_FILE))
    os.system('git commit -m "PF-111 | Version Bumped from {0} to {1}"'.format(
        current_version_name, new_version_name))
    if BRANCH:
        os.system('git push origin {0}'.format(BRANCH))
        os.system('git checkout {0}'.format(local_branch))
    else:
        os.system('git push')
    os.system('git stash pop')

def get_version_code_external():
    with open(GRADLE_FILE) as f:
        file_data = f.read()
        major_version = int(re.findall(MAJOR_VERSION_PATTERN, file_data)[0])
        minor_version = int(re.findall(MINOR_VERSION_PATTERN, file_data)[0])
        patch_version = int(re.findall(PATCH_VERSION_PATTERN, file_data)[0])
        return '%d.%d.%d' % (major_version, minor_version, patch_version)
    print("Not able to open file")
    exit(1)

if __name__ == '__main__':
    bump_version()
