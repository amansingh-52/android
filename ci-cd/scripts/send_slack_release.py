import glob
import json
import ntpath
from os import environ

from slack_sdk.errors import SlackApiError
from slack_sdk.web import WebClient

from constants import SLACK_TEAM_IDENTIFIER_MAPPING, SLACK_FILE_PATH_GLOBS, SLACK_CHANNELS, \
    PLAY_CONSOLE_PROD_LINK, PLAY_CONSOLE_BETA_LINK, AIRPORT_PROD_LINK, AIRPORT_BETA_LINK
from github_api_utils import get_commits_since_previous_release
from gradle_utils import get_current_version_name, get_current_version_name_with_v
from is_prerelease import is_prerelease
from slack_changelog_utils import get_slack_changelog
from slack_changelog_utils import merge_slack_changelogs

MESSAGE_TEMPLATE_START = """
[
    {{
        "type": "header",
        "text": {{
            "type": "plain_text",
            "text": ":blinkit: ANDROID RELEASE :blinkit:",
            "emoji": true
        }}
    }},
    {{
        "type": "header",
        "text": {{
            "type": "plain_text",
            "text": ":android: {0} Release {1} for 1% Users :android:",
            "emoji": true
        }}
    }},
    {{
        "type": "divider"
    }},"""

MESSAGE_TEMPLATE_END = """
    {{
        "type": "section",
        "text": {{
            "type": "mrkdwn",
            "text": "*cc: <!subteam^S03SQGBR11R>*"
        }}
    }},
    {{
        "type": "divider"
    }},
    {{
        "type": "actions",
        "elements": [
            {{
                "type": "button",
                "text": {{
                    "type": "plain_text",
                    "text": "{0} Release",
                    "emoji": true
                }},
                "url": "https://github.com/grofers/{1}/releases/tag/{2}"
            }},
            {{
                "type": "button",
                "text": {{
                    "type": "plain_text",
                    "text": "{3} Release",
                    "emoji": true
                }},
                "url": "https://github.com/grofers/{4}/releases/tag/{5}"
            }}
        ]
    }},
    {{
        "type": "divider"
    }},
    {{
        "type": "actions",
        "elements": [
            {{
                "type": "button",
                "text": {{
                    "type": "plain_text",
                    "text": "Crashlytics",
                    "emoji": true
                }},
                "style": "danger",
                "url": "https://console.firebase.google.com/project/grofers-consumer-app/crashlytics/app/android:com.grofers.customerapp/issues?state=open&time=last-seven-days&type=crash&tag=all&versions={6}"
            }},
            {{
                "type": "button",
                "text": {{
                    "type": "plain_text",
                    "text": "Adoption Dashboard",
                    "emoji": true
                }},
                "style": "primary",
                "url": "https://redash-queries.grofers.com/dashboard/device-app-versions"
            }},
            {{
                "type": "button",
                "text": {{
                    "type": "plain_text",
                    "text": "Play Console",
                    "emoji": true
                }},
                "style": "primary",
                "url": "{7}"
            }},
            {{
                "type": "button",
                "text": {{
                    "type": "plain_text",
                    "text": "Airport Build",
                    "emoji": true
                }},
                "style": "primary",
                "url": "{8}"
            }}
        ]
    }},
    {{
        "type": "divider"
    }},
    {{
        "type": "section",
        "text": {{
            "type": "mrkdwn",
            "text": "*Please find the builds attached in the thread*"
        }}
    }}
]
"""

RELEASE_NOTES_TEMPLATE = """{0}
{1}"""

RELEASE_NOTE_SECTION_TEMPLATE = """
    {{
        "type": "section",
        "text": {{
            "type": "mrkdwn",
            "text": {0}
        }}
    }},"""

DIVIDER = """
    {
        "type": "divider"
    },"""


def get_release_data(repository, sub_repository):
    tag = get_current_version_name_with_v()
    version = get_current_version_name()

    repository_changelog = get_slack_changelog(repository, get_commits_since_previous_release(repository))
    sub_repository_changelog = get_slack_changelog(sub_repository, get_commits_since_previous_release(sub_repository))

    changelog = merge_slack_changelogs(repository_changelog, sub_repository_changelog)

    release_track = environ['RELEASE_TRACK'].capitalize()

    play_console_link = PLAY_CONSOLE_PROD_LINK
    airport_link = AIRPORT_PROD_LINK.format(tag)
    if is_prerelease():
        play_console_link = PLAY_CONSOLE_BETA_LINK
        airport_link = AIRPORT_BETA_LINK.format(tag)

    return tag, version, changelog, release_track, play_console_link, airport_link


def get_block_from_release_notes(release_notes):
    release_notes_block = ''

    release_notes = release_notes.split("\n")

    release_notes_section = ''

    for release_note in release_notes:
        if len(release_notes_section + release_note) > 2999:
            release_notes_block += RELEASE_NOTE_SECTION_TEMPLATE.format(json.dumps(release_notes_section))
            release_notes_section = ''
        release_notes_section += release_note + "\n"

    if release_notes_section:
        release_notes_block += RELEASE_NOTE_SECTION_TEMPLATE.format(json.dumps(release_notes_section))

    return release_notes_block


def format_message(repository, sub_repository):
    tag, version, changelog, release_track, play_console_link, airport_link = \
        get_release_data(repository, sub_repository)

    blocks = MESSAGE_TEMPLATE_START.strip().format(release_track, tag)

    for mapping in SLACK_TEAM_IDENTIFIER_MAPPING:
        team_changelog = changelog.get(mapping[0])

        if team_changelog is not None and len(team_changelog.strip()) > 0:
            blocks += get_block_from_release_notes(RELEASE_NOTES_TEMPLATE.format(mapping[1], team_changelog))
            blocks += DIVIDER

    blocks += MESSAGE_TEMPLATE_END.strip().format("Android", repository, tag,
                                                  "Quick Delivery SDK", sub_repository, tag,
                                                  version, play_console_link, airport_link)

    print(blocks)

    return blocks, changelog


def send_message(channel, changelog, blocks):
    slack_client = WebClient(token=environ['SLACK_BOT_TOKEN'], timeout=1000)

    try:
        response = slack_client.chat_postMessage(
            username="Android Release Bot", icon_emoji=":android:",
            channel=channel, blocks=blocks, text=json.dumps(changelog)
        )

        try:
            response_ts = response["ts"]

            file_uploads = []

            for file_path_glob in SLACK_FILE_PATH_GLOBS:
                files = glob.glob(file_path_glob)
                for file in files:
                    file_name = ntpath.basename(file)
                    file_uploads.append({"file": file, "filename": file_name, "title": file_name})

            print(file_uploads)
            if len(file_uploads) > 0:
                slack_client.files_upload_v2(file_uploads=file_uploads, channel=channel, thread_ts=response_ts)

        except SlackApiError as e:
            print(json.dumps(e.response['error'], indent=4))
        except Exception as e:
            print(json.dumps(e, indent=4))

    except SlackApiError as e:
        print(json.dumps(e.response['error'], indent=4))
        exit(1)
    except Exception as e:
        print(json.dumps(e, indent=4))
        exit(1)


def post_messages(repository, sub_repository):
    blocks, changelog = format_message(repository, sub_repository)

    for channel in SLACK_CHANNELS:
        send_message(channel, changelog, blocks)


if __name__ == '__main__':
    REPOSITORY = environ['REPOSITORY']
    SUB_REPOSITORY = environ['SUB_REPOSITORY']

    if REPOSITORY is None:
        print('Repository is a required field')
        exit(1)
    elif SUB_REPOSITORY is None:
        print('Sub Repository is a required field')
        exit(1)

    post_messages(REPOSITORY, SUB_REPOSITORY)
