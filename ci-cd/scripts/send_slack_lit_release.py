from os import environ

from constants import SLACK_FILE_PATH_GLOBS, ANDROID_LIT_CHANNEL_ID, LIT_RELEASE_APK_LINK
from gradle_utils import get_current_version_name, get_current_version_name_with_v
from slack_changelog_utils import send_message

MESSAGE_TEMPLATE = """
[
    {{
        "type": "header",
        "text": {{
            "type": "plain_text",
            "text": ":smoking: :blinkit:  ANDROID LIT RELEASE  :blinkit: :smoking:",
            "emoji": true
        }}
    }},
    {{
        "type": "header",
        "text": {{
            "type": "plain_text",
            "text": ":android: Release {0} :android:",
            "emoji": true
        }}
    }},
    {{
        "type": "actions",
        "elements": [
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
                    "text": "App Download Link",
                    "emoji": true
                }},
                "style": "primary",
                "url": "{1}"
            }},
            {{
                "type": "button",
                "text": {{
                    "type": "plain_text",
                    "text": "Manage Rollout",
                    "emoji": true
                }},
                "style": "primary",
                "url": "https://app.launchdarkly.com/consumer/production/features/lit-app-latest-version/variations"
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
    }},
    {{
        "type": "divider"
    }}
]
"""


def post_message():
    tag = get_current_version_name_with_v()
    apk_link = LIT_RELEASE_APK_LINK.format(tag)
    blocks = MESSAGE_TEMPLATE.strip().format(tag, apk_link)
    send_message(channel=ANDROID_LIT_CHANNEL_ID, blocks=blocks, file_path_globs=SLACK_FILE_PATH_GLOBS, app_download_link=apk_link)


if __name__ == '__main__':
    REPOSITORY = environ['REPOSITORY']
    SUB_REPOSITORY = environ['SUB_REPOSITORY']

    if REPOSITORY is None:
        print('Repository is a required field')
        exit(1)
    elif SUB_REPOSITORY is None:
        print('Sub Repository is a required field')
        exit(1)

    post_message()
