import json
from os import environ
from re import sub, findall

from check_message_validity import is_message_valid
from github_api_utils import get_commits_since_previous_release

JIRA_ID_URL_PATTERN = "[{0}](https://grofers.atlassian.net/browse/{0})"
JIRA_ID_PATTERN = "\w+-\d+"


def format_message_for_changelog(short_message):
    if not is_message_valid(short_message):
        return None

    jira_id_groups = findall(JIRA_ID_PATTERN, short_message)
    jira_id = ''
    if len(jira_id_groups):
        jira_id = jira_id_groups[0]
    new_jira_id = JIRA_ID_URL_PATTERN.format(jira_id)

    short_message = sub(JIRA_ID_PATTERN, new_jira_id, short_message, 1)

    return short_message


def get_github_changelog(repository, diff_commits_from_previous_release):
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
            short_message = format_message_for_changelog(short_message.strip())

            changelog += str(changelog_counter) + '. ' + short_message.strip()

            try:
                author = commit['author']
                if author is not None:
                    author_login = author['login']
                    if author_login is not None:
                        changelog += ' by @{0}'.format(author_login)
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

    print(get_github_changelog(REPOSITORY, get_commits_since_previous_release(REPOSITORY)))
