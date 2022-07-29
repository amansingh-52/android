import json
import os
import re
import requests

ANDROID = "Android"
QUICK_DELIVERY_SDK = "quick-delivery-sdk-android"

RELEASES_URL_PATTERN = 'https://api.github.com/repos/grofers/{0}/releases'
LATEST_RELEASE_URL_PATTERN = 'https://api.github.com/repos/grofers/{0}/git/refs/tags'
COMPARE_BRANCHES_URL_PATTERN = 'https://api.github.com/repos/grofers/{0}/compare/{1}...{2}'
TAG_URL_PATTERN = 'https://github.com/grofers/{0}/releases/tag/{1}'

PULL_REQUEST_URL_PATTERN = "<https://github.com/grofers/{0}/pull/{1}|({2})>"
PULL_REQUEST_PATTERN = "\((#\d\d\d\d)\)"

JIRA_ID_GITHUB_URL_PATTERN = "[{0}](https://grofers.atlassian.net/browse/{0})"
JIRA_ID_SLACK_URL_PATTERN = "<https://grofers.atlassian.net/browse/{0}|{0}>"
JIRA_ID_PATTERN = "\w+-\d+"

ANDROID_BRANCH_NAME = os.environ.get('ANDROID_BRANCH_NAME', 'release')
QUICK_DELIVERY_BRANCH_NAME = os.environ.get('QD_BRANCH_NAME', 'release')

RELEASE_TYPE = os.environ.get('RELEASE_TYPE', '')
RELEASE_TRACK = os.environ.get('RELEASE_TRACK', '')
PLATFORM = os.environ.get('PLATFORM', '')

#NON_NATIVE_REACT_RELEASE_PATTERN = '## {0} {1} Release'
#NATIVE_REACT_RELEASE_PATTERN = '## .* Release .* {0}'

ACCESS_TOKEN = os.environ['GITHUB_TOKEN']

CONTENT_TYPE = 'Content-Type'
CONTENT_TYPE_JSON = 'application/json'
AUTHORIZATION = 'Authorization'
AUTHORIZATION_ACCESS_TOKEN = 'token ' + ACCESS_TOKEN
REF_KEY = 'ref'
VERSION_PREFIX = 'v'

def get_response_from_github_url(url):
    response = requests.get(url,
                            headers={
                                CONTENT_TYPE: CONTENT_TYPE_JSON,
                                AUTHORIZATION: AUTHORIZATION_ACCESS_TOKEN
                            })

    if not response.ok:
        print('Received {1} from GitHub Api: {0}'.format(
            url, response.status_code))
        print('Message: {0}'.format(
            response.json()['message']))
        print(json.dumps(response.json(), indent=4))
        exit(1)

    return response.json()


def is_release_required(repository, current_version):
    releases_url = RELEASES_URL_PATTERN.format(repository)
    response = get_response_from_github_url(releases_url)

    if not current_version.startswith('v'):
        current_version_with_v = 'v{0}'.format(current_version)
        current_version_without_v = current_version
    else:
        current_version_with_v = current_version
        current_version_without_v = current_version[1:]

    for release in response:
        if release['tag_name'] == current_version_with_v or \
                release['tag_name'] == current_version_without_v:
            return False
        elif release['name'] == current_version_with_v or \
                release['name'] == current_version_without_v:
            return False

    return True


def is_prerelease():
    if "beta" in RELEASE_TRACK.lower() or \
        "beta" in ANDROID_BRANCH_NAME.lower() or \
        "beta" in QUICK_DELIVERY_BRANCH_NAME.lower():
        return True
    return False


def get_version_from_file(source_file, pattern):
    if os.path.exists(os.path.join(os.getcwd(), source_file)):
        with open(source_file) as pjson:
            file_data = pjson.read()
        version = re.findall(pattern, file_data)[0]
        return 'v{0}'.format(version)

    print("{0} not found".format(source_file))
    exit(1)


def get_release_track():
    if is_prerelease():
        return "Beta"
    return RELEASE_TRACK

# def get_previous_non_react_release_tag(repository):
#     if not is_prerelease():
#         return ''  # returning empty as the the release is not prerelease and hence we want the latest release tag

#     releases_url = RELEASES_URL_PATTERN.format(repository)
#     response = get_response_from_github_url(releases_url)

#     for release in response:
#         if release['prerelease']:
#             return release['tag_name']

#     return ''


# def get_previous_react_native_release_tag(repository):
#     releases_url = RELEASES_URL_PATTERN.format(repository)
#     response = get_response_from_github_url(releases_url)

#     react_release_pattern = NATIVE_REACT_RELEASE_PATTERN.format(
#         PLATFORM)

#     for release in response:
#         if is_prerelease() and not release['prerelease']:
#             continue

#         if re.search(react_release_pattern, release['body']):
#             return release['tag_name']

#     return ''


# def get_previous_react_release_tag(repository):
#     if RELEASE_TYPE == "Native":
#         return get_previous_react_native_release_tag(repository)

#     releases_url = RELEASES_URL_PATTERN.format(repository)
#     response = get_response_from_github_url(releases_url)

#     release_track = get_release_track()

#     react_release_pattern = NON_NATIVE_REACT_RELEASE_PATTERN.format(
#         RELEASE_TYPE, release_track)

#     for release in response:
#         if react_release_pattern in release['body']:
#             return release['tag_name']

#     return ''

def version_to_tuple(v):
    return tuple(map(int, (v.split("."))))

# Fetches all versions and find the highest one among them
def get_previous_release_tag(repository):
    # if repository == ANDROID:
    #     previous_release_tag = get_previous_react_release_tag(repository)
    # else:
    #     previous_release_tag = get_previous_non_react_release_tag(repository)
    # if previous_release_tag:
    #     return previous_release_tag

    latest_release_url = LATEST_RELEASE_URL_PATTERN.format(repository)
    response = get_response_from_github_url(latest_release_url)
    latest_release_tag='0'
    for r in response:
        if REF_KEY in r and r[REF_KEY] is not None and VERSION_PREFIX in r[REF_KEY]:
            v_idx=r[REF_KEY].index(VERSION_PREFIX)
            version=r[REF_KEY][v_idx+1:]
            if version_to_tuple(version)>version_to_tuple(latest_release_tag):
                latest_release_tag=version
    version_s=VERSION_PREFIX+str(latest_release_tag)

    return version_s


def get_commits_since_previous_release(repository):
    previous_release_tag = get_previous_release_tag(repository)

    #print("Previous Release Tag for {0}: {1}\n".format(repository, previous_release_tag))

    if repository==ANDROID:
        branch_name=ANDROID_BRANCH_NAME
    else:
        branch_name=QUICK_DELIVERY_BRANCH_NAME

    compare_branch_url = COMPARE_BRANCHES_URL_PATTERN.format(
        repository, previous_release_tag, branch_name)

    response = get_response_from_github_url(compare_branch_url)

    return response['commits']


def is_message_valid(short_message):
    lower_short_message = short_message.lower()

    return 'pf-111' not in lower_short_message and \
        'merge' not in lower_short_message and \
        'merging' not in lower_short_message and \
        'version bump' not in lower_short_message and \
        'bump version' not in lower_short_message and \
        'conflict' not in lower_short_message


def format_message_for_github(short_message):
    jira_id_groups = re.findall(JIRA_ID_PATTERN, short_message)
    jira_id = ''
    if len(jira_id_groups):
        jira_id = jira_id_groups[0]

    new_jira_id = JIRA_ID_GITHUB_URL_PATTERN.format(jira_id)

    short_message = re.sub(JIRA_ID_PATTERN, new_jira_id, short_message, 1)

    return short_message


def get_github_changelog(repository):
    diff_commits_from_previous_release = get_commits_since_previous_release(repository)

    changelog = ''
    changelog_counter = 1
    for commit in diff_commits_from_previous_release:
        commit_message = commit['commit']['message']
        short_commit_message_end_index = commit_message.find('\n')

        if short_commit_message_end_index != -1:
            short_message = commit_message[0:short_commit_message_end_index]
        else:
            short_message = commit_message

        if is_message_valid(short_message):
            short_message = format_message_for_github(short_message.strip())

            changelog += str(changelog_counter) + '. ' + short_message.strip() + '\n'
            changelog_counter += 1

    changelog = changelog.encode('ascii', 'ignore').decode('ascii')

    #print("GitHub Changelog for {0}:\n{1}".format(repository, changelog))

    return changelog.encode('utf-8').decode('utf-8')


def format_message_for_slack(repository, short_message):
    pull_request_number_groups = re.findall(
        PULL_REQUEST_PATTERN, short_message)
    pull_request_number = ''
    if len(pull_request_number_groups):
        pull_request_number = pull_request_number_groups[0]
    pull_request_number_without_hash = pull_request_number.replace('#', '')

    new_pull_request_number = PULL_REQUEST_URL_PATTERN.format(
        repository, pull_request_number_without_hash, pull_request_number)

    short_message = re.sub(PULL_REQUEST_PATTERN,
                           new_pull_request_number, short_message, 1)

    jira_id_groups = re.findall(JIRA_ID_PATTERN, short_message)
    jira_id = ''
    if len(jira_id_groups):
        jira_id = jira_id_groups[0]

    new_jira_id = JIRA_ID_SLACK_URL_PATTERN.format(jira_id)

    short_message = re.sub(JIRA_ID_PATTERN, new_jira_id, short_message, 1)

    return short_message


def get_slack_changelog(repository):
    diff_commits_from_previous_release = get_commits_since_previous_release(repository)

    changelog = ''
    changelog_counter = 1
    for commit in diff_commits_from_previous_release:
        commit_message = commit['commit']['message']
        short_commit_message_end_index = commit_message.find('\n')

        if short_commit_message_end_index != -1:
            short_message = commit_message[0:short_commit_message_end_index]
        else:
            short_message = commit_message

        if is_message_valid(short_message):
            short_message = format_message_for_slack(repository, short_message.strip())

            changelog += str(changelog_counter) + '. ' + short_message.strip() + '\n'
            changelog_counter += 1

    changelog = changelog.encode('ascii', 'ignore').decode('ascii')

    #print("Slack Changelog for {0}:\n{1}".format(repository, changelog))

    return changelog.encode('utf-8').decode('utf-8')