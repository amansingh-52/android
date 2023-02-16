import json
from os import environ
from re import sub, findall

from check_message_validity import is_message_valid
from github_api_utils import get_commits_since_previous_release
from slack_api_utils import get_user_id_from_email

PULL_REQUEST_URL_PATTERN = "<https://github.com/grofers/{0}/pull/{1}|({2})>"
PULL_REQUEST_PATTERN = "\((#\d\d\d\d)\)"

JIRA_ID_URL_PATTERN = "<https://grofers.atlassian.net/browse/{0}|{0}>"
JIRA_ID_PATTERN = "\w+-\d+"


def format_message_for_changelog(repository, short_message):
    if not is_message_valid(short_message):
        return None

    pull_request_number_groups = findall(PULL_REQUEST_PATTERN, short_message)
    pull_request_number = ''
    if len(pull_request_number_groups):
        pull_request_number = pull_request_number_groups[0]
    pull_request_number_without_hash = pull_request_number.replace('#', '')

    new_pull_request_number = PULL_REQUEST_URL_PATTERN.format(
        repository, pull_request_number_without_hash, pull_request_number)

    short_message = sub(PULL_REQUEST_PATTERN, new_pull_request_number, short_message, 1)

    jira_id_groups = findall(JIRA_ID_PATTERN, short_message)
    jira_id = ''
    if len(jira_id_groups):
        jira_id = jira_id_groups[0]
    new_jira_id = JIRA_ID_URL_PATTERN.format(jira_id)

    short_message = sub(JIRA_ID_PATTERN, new_jira_id, short_message, 1)

    return short_message


def get_slack_changelog(repository, diff_commits_from_previous_release):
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
            short_message = format_message_for_changelog(repository, short_message.strip())

            changelog += str(changelog_counter) + '. ' + short_message.strip()

            try:
                author = commit['commit']['author']
                if author is not None:
                    email = author['email']
                    if email is not None:
                        user_id = get_user_id_from_email(email)
                        if user_id is not None:
                            changelog += ' by <@{0}>'.format(user_id)
            except Exception as e:
                print(json.dumps(e, indent=4))

            changelog += '\n'

            changelog_counter += 1

    changelog = changelog.encode('ascii', 'ignore').decode('ascii')

    print("Changelog for {0}:\n{1}".format(repository, changelog))

    return changelog.encode('utf-8').decode('utf-8')


if __name__ == '__main__':
    REPOSITORY = environ['REPOSITORY']

    if REPOSITORY is None:
        print('Repository is a required field')
        exit(1)

    print(get_slack_changelog(REPOSITORY, get_commits_since_previous_release(REPOSITORY)))
