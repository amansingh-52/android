import json
from os import environ

from constants import SLACK_TEAM_IDENTIFIER_MAPPING, ANDROID_RELEASE_CHANNEL_ID, \
	PLAY_CONSOLE_PROD_LINK, PLAY_CONSOLE_BETA_LINK, AIRPORT_PROD_LINK, AIRPORT_BETA_LINK, SLACK_FILE_PATH_GLOBS
from github_api_utils import get_commits_since_previous_release
from gradle_utils import get_current_version_name, get_current_version_name_with_v
from is_prerelease import is_prerelease
from slack_changelog_utils import get_slack_changelog, send_message, merge_slack_changelogs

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
            "text": "*cc: <!subteam^S07H7FZ40BD>*"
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
                "url": "https://reports.grofer.io/dashboard/device-app-versions"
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



def post_messages(repository, sub_repository):
	blocks, changelog = format_message(repository, sub_repository)
	thread_ts = send_message(
		channel=ANDROID_RELEASE_CHANNEL_ID,
		blocks=blocks,
		text=changelog
	)

	github_output = os.environ.get('GITHUB_OUTPUT')
	if github_output:
		with open(github_output, 'a') as fh:
			fh.write(f"thread_id={thread_ts}\n")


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
