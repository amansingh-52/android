import glob
import json
import ntpath
from os import environ
from re import sub, findall

from slack_sdk.errors import SlackApiError
from slack_sdk.web import WebClient

from check_message_validity import is_message_valid
from constants import PR_TEAM_IDENTIFIER_PATTERN, \
    JIRA_ID_PATTERN, SLACK_JIRA_ID_URL_PATTERN, \
    PULL_REQUEST_PATTERN, SLACK_PULL_REQUEST_URL_PATTERN
from github_api_utils import get_commits_since_previous_release
from pr_utils import get_team_identifier_from_pr_title
from slack_api_utils import get_user_id_from_email
from gradle_utils import get_current_version_name


def format_message_for_changelog(repository, short_message):
    pull_request_number_groups = findall(PULL_REQUEST_PATTERN, short_message)
    pull_request_number = ''
    if len(pull_request_number_groups):
        pull_request_number = pull_request_number_groups[0]
    pull_request_number_without_hash = pull_request_number.replace('#', '')

    new_pull_request_number = SLACK_PULL_REQUEST_URL_PATTERN.format(
        repository, pull_request_number_without_hash, pull_request_number)

    short_message = sub(PULL_REQUEST_PATTERN, '', short_message, 1)

    jira_id_groups = findall(JIRA_ID_PATTERN, short_message)
    jira_id = ''
    if len(jira_id_groups):
        jira_id = jira_id_groups[0]
    new_jira_id = SLACK_JIRA_ID_URL_PATTERN.format(jira_id)

    short_message = sub(JIRA_ID_PATTERN, new_jira_id, short_message, 1)

    team_identifier = get_team_identifier_from_pr_title(short_message.strip()) or 'OTHER'

    short_message = sub(PR_TEAM_IDENTIFIER_PATTERN, '', short_message, 1)

    return team_identifier.strip(), short_message.strip(), new_pull_request_number.strip()


def get_slack_changelog(repository, diff_commits_from_previous_release):
    changelogs = dict()
    for commit in diff_commits_from_previous_release:
        commit_message = commit['commit']['message']
        short_commit_message_end_index = commit_message.find('\n')

        if short_commit_message_end_index != -1:
            short_message = commit_message[0:short_commit_message_end_index]
        else:
            short_message = commit_message

        if is_message_valid(short_message):
            team_identifier, short_message, pull_request = \
                format_message_for_changelog(repository, short_message.strip())

            author_message = None

            try:
                author = commit['commit']['author']
                if author is not None:
                    email = author['email']
                    if email is not None:
                        user_id = get_user_id_from_email(email)
                        if user_id is not None:
                            author_message = '<@{0}>'.format(user_id)
            except Exception as e:
                try:
                    print(json.dumps(e, indent=4))
                except Exception as e:
                    print(e)

            short_message = short_message.strip() \
                .encode('ascii', 'ignore').decode('ascii') \
                .encode('utf-8').decode('utf-8')

            changelogs[team_identifier] = changelogs.get(team_identifier) or dict()
            changelogs[team_identifier][short_message] = (pull_request, author_message)

    print("Changelog for {0}:\n{1}".format(repository, changelogs))

    return changelogs


def merge_slack_changelogs(repository_changelogs, sub_repository_changelogs):
    changelogs_dict = dict()

    for team_identifier, team_changelog in repository_changelogs.items():
        sub_repository_team_identifier_changelogs = sub_repository_changelogs.get(team_identifier) or dict()

        changelog_counter = 1

        formatted_message = ''

        for message, pull_request_and_author in team_changelog.items():
            formatted_message += str(changelog_counter) + '. ' + message

            sub_repository_pull_request_and_author = sub_repository_team_identifier_changelogs.get(message)

            if pull_request_and_author and pull_request_and_author[1]:
                formatted_message += ' by ' + pull_request_and_author[1]

            if sub_repository_pull_request_and_author and sub_repository_pull_request_and_author[1] and \
                    sub_repository_pull_request_and_author[1] != pull_request_and_author[1]:
                formatted_message += ' and ' + sub_repository_pull_request_and_author[1]

            if pull_request_and_author and pull_request_and_author[0]:
                formatted_message += ' at ' + pull_request_and_author[0]

            if sub_repository_pull_request_and_author and sub_repository_pull_request_and_author[0]:
                formatted_message += ' and ' + sub_repository_pull_request_and_author[0]

                sub_repository_team_identifier_changelogs.pop(message)

            changelog_counter += 1

            formatted_message += '\n'

        for message, pull_request_and_author in sub_repository_team_identifier_changelogs.items():
            formatted_message += str(changelog_counter) + '. ' + message

            if pull_request_and_author and pull_request_and_author[1]:
                formatted_message += ' by ' + pull_request_and_author[1]

            if pull_request_and_author and pull_request_and_author[0]:
                formatted_message += ' at ' + pull_request_and_author[0]

            changelog_counter += 1

            formatted_message += '\n'

        changelogs_dict[team_identifier] = \
            formatted_message.encode('ascii', 'ignore').decode('ascii').encode('utf-8').decode('utf-8')

        if sub_repository_changelogs.get(team_identifier) is not None:
            sub_repository_changelogs.pop(team_identifier)

    for team_identifier, team_changelog in sub_repository_changelogs.items():
        changelog_counter = 1

        formatted_message = ''

        for message, pull_request_and_author in team_changelog.items():
            formatted_message += str(changelog_counter) + '. ' + message

            if pull_request_and_author and pull_request_and_author[1]:
                formatted_message += ' by ' + pull_request_and_author[1]

            if pull_request_and_author and pull_request_and_author[0]:
                formatted_message += ' at ' + pull_request_and_author[0]

            changelog_counter += 1

            formatted_message += '\n'

        changelogs_dict[team_identifier] = \
            formatted_message.encode('ascii', 'ignore').decode('ascii').encode('utf-8').decode('utf-8')

    print("Merged Changelogs:\n{0}".format(changelogs_dict))

    return changelogs_dict


def send_message(channel, blocks, text="", file_path_globs=None, thread_ts=None, app_download_link=None):
    slack_client = WebClient(token=environ['SLACK_BOT_TOKEN'], timeout=1000)
    print(thread_ts)

    try:
        response = slack_client.chat_postMessage(
            username="Android Release Bot", icon_emoji=":android:",
            channel=channel, blocks=blocks, text=json.dumps(text), thread_ts=thread_ts
        )
        response_ts = response["ts"]
        print(response_ts)

        if file_path_globs:
            try:
                file_uploads = []

                for file_path_glob in file_path_globs:
                    files = glob.glob(file_path_glob, recursive=True)
                    for file in files:
                        file_name = ntpath.basename(file)
                        file_uploads.append({"file": file, "filename": file_name, "title": file_name})

                print(file_uploads)
                if len(file_uploads) > 0:
                    slack_client.files_upload_v2(file_uploads=file_uploads, channel=channel, thread_ts=response_ts)

                if app_download_link:
                    slack_client.chat_postMessage(
                        channel=channel,
                        text="Link to download: {0}".format(app_download_link),
                        title=get_current_version_name(),
                        thread_ts=response_ts
                    )

            except SlackApiError as e:
                print(json.dumps(e.response['error'], indent=4))
            except Exception as e:
                print(json.dumps(e, indent=4))

        return response_ts

    except SlackApiError as e:
        print(json.dumps(e.response['error'], indent=4))
        exit(1)
    except Exception as e:
        print(json.dumps(e, indent=4))
        exit(1)


def upload_files(file_path_globs, channel, thread_ts=None):
    slack_client = WebClient(token=environ['SLACK_BOT_TOKEN'], timeout=1000)

    try:
        file_uploads = []

        for file_path_glob in file_path_globs:
            files = glob.glob(file_path_glob, recursive=True)
            for file in files:
                file_name = ntpath.basename(file)
                file_uploads.append({
                    "file": file,
                    "filename": file_name,
                    "title": file_name
                })

        if not file_uploads:
            print("No files matched the provided patterns.")
            return

        print("Uploading files:", file_uploads)
        slack_client.files_upload_v2(file_uploads=file_uploads, channel=channel, thread_ts=thread_ts)

    except SlackApiError as e:
        print("Slack API Error:", json.dumps(e.response["error"], indent=4))
    except Exception as e:
        print("Unexpected Error:", json.dumps(str(e), indent=4))

if __name__ == '__main__':
    REPOSITORY = environ['REPOSITORY']
    SUB_REPOSITORY = environ['SUB_REPOSITORY']

    if REPOSITORY is None:
        print('Repository is a required field')
        exit(1)
    elif SUB_REPOSITORY is None:
        print('Sub Repository is a required field')
        exit(1)

    print(
        merge_slack_changelogs(get_slack_changelog(REPOSITORY, get_commits_since_previous_release(REPOSITORY)),
                               get_slack_changelog(SUB_REPOSITORY, get_commits_since_previous_release(SUB_REPOSITORY)))
    )
