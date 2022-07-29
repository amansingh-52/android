import json,sys
from slackclient import SlackClient
from release_utils import ANDROID, QUICK_DELIVERY_SDK
from release_utils import ANDROID, get_version_from_file, get_release_track, get_github_changelog, get_slack_changelog,TAG_URL_PATTERN

CRASHLYTICS_LINK="https://console.firebase.google.com/project/grofers-consumer-app/crashlytics/app/android:com.grofers.customerapp/issues?state=open&time=last-seven-days&type=crash&tag=all&versions={0}"
REDASH_LINK="https://redash-queries.grofers.com/dashboard/device-app-versions"

MESSAGE_TEMPLATE_START = """
[
    {{
        "type": "header",
        "text": {{
            "type": "plain_text",
            "text": ":android_gangsta:  ANDROID RELEASE INITIATED",
            "emoji": true
        }}
    }},
    {{
        "type": "header",
        "text": {{
            "type": "plain_text",
            "text": ":rocket: {0} Release for {1} :rocket:",
            "emoji": true
        }}
    }},
    {{
        "type": "divider"
    }},"""

MESSAGE_TEMPLATE_END = """
    {{
        "type": "divider"
    }},
    {{
        "type": "section",
        "text": {{
            "type": "mrkdwn",
            "text": "*Adoption*"
        }},
        "accessory": {{
            "type": "button",
            "text": {{
                "type": "plain_text",
                "text": "View Dashboard",
                "emoji": true
            }},
            "style": "primary",
            "url": "{1}"
        }}
    }},
    {{
        "type": "divider"
    }},
    {{
        "type": "section",
        "text": {{
            "type": "mrkdwn",
            "text": "*Crash Monitoring*"
        }}
    }},
    {{
        "type": "actions",
        "elements": [
            {{
                "type": "button",
                "text": {{
                    "type": "plain_text",
                    "emoji": true,
                    "text": "Firebase Android Crashlytics"
                }},
                "style": "danger",
                "url": "{0}"
            }}
        ]
    }},
    {{
        "type": "divider"
    }}
]
"""

RELEASE_NOTES_TEMPLATE = """*<https://github.com/grofers/{0}/releases/tag/{1}|{2} Change Log:>*
{3}"""
AIRPORT_LINK_TEMPLATE = """*<{0} Please test build here:>*"""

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


PACKAGE_JSON_FILE = './package.json'
PACKAGE_JSON_VERSION_PATTERN = '"version": *\"(.*)\"'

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


def get_slack_android_release_notes(data):
    tag = data["android_tag"]

    release_notes = RELEASE_NOTES_TEMPLATE.format(
        ANDROID, tag, "Android", data["android_slack_changelog"])

    return get_block_from_release_notes(release_notes)


def get_slack_qd_release_notes(data):
    tag = data["qd_tag"]

    release_notes = RELEASE_NOTES_TEMPLATE.format(
        QUICK_DELIVERY_SDK, tag, "SDK", data["qd_changelog"])

    return get_block_from_release_notes(release_notes)


def format_message(data):
    android_version_without_v = data["android_tag"]
    if android_version_without_v.startswith('v'):
        android_version_without_v = android_version_without_v[1:]

    blocks = MESSAGE_TEMPLATE_START.strip().format(
        data["release_track"],
        data["release_track"],
        data["platform"],
        data["android_tag"],
        data["rollout_percentage"]
    )
    blocks+= RELEASE_NOTE_SECTION_TEMPLATE.format("\""+AIRPORT_LINK_TEMPLATE.strip().format(
        data["airport_url"]
    )+"\"")
    blocks += DIVIDER

    blocks += get_slack_android_release_notes(data)

    blocks += DIVIDER

    blocks += get_slack_qd_release_notes(data)

    blocks += MESSAGE_TEMPLATE_END.strip().format(CRASHLYTICS_LINK.strip().format(android_version_without_v),REDASH_LINK)

    print(blocks)

    return blocks


def send_message(token, channel, changelog, blocks):
    slack_client = SlackClient(token=token)

    response = slack_client.api_call(
        "chat.postMessage",
        username="Frontend Release Bot",
        icon_emoji=":react:",
        channel=channel,
        blocks=blocks,
        text=json.dumps(changelog)
    )

    if not response.get("ok", False):
        print(json.dumps(response, indent=4))
        exit(1)


def post_messages(token, channels, data):
    changelog = data["android_changelog"]
    
    blocks = format_message(data)

    if isinstance(channels, str):
        send_message(token, channels, changelog, blocks)

    elif isinstance(channels, list):
        for channel in channels:
            if isinstance(channel, str):
                send_message(token, channel, changelog, blocks)

    exit(0)

def get_release_object(version,release_track,airport_url):
    qd_changelog = get_github_changelog(QUICK_DELIVERY_SDK)
    qd_slack_changelog = get_slack_changelog(QUICK_DELIVERY_SDK)

    android_changelog = get_github_changelog(ANDROID)
    android_slack_changelog = get_slack_changelog(ANDROID)
    android_tag = version
    release_object = {
        "qd_changelog": qd_changelog,
        "qd_slack_changelog": qd_slack_changelog,
        "android_tag": android_tag,
        "android_changelog": android_changelog,
        "android_slack_changelog": android_slack_changelog,
        "release_track": release_track,
        "platform": "Android",
        "rollout_percentage": 1,
        "qd_tag": android_tag,
        "airport_url": airport_url
    }

    return release_object


def calculate_and_post_messages(token,version,release_track,airport_url):
    release_object = get_release_object(version,release_track,airport_url)
    post_messages(token,"#frontend-chapter",release_object)

if __name__ == '__main__':
    type = sys.argv[1]
    if (type=='post'):
        token = sys.argv[2]
        version=sys.argv[3]
        release_track=sys.argv[4]
        airport_url=sys.argv[5]
        calculate_and_post_messages(token,version,release_track,airport_url)
    elif (type=='get-github-changelog'):
        version=sys.argv[2]
        release_track=sys.argv[3]
        release_object=get_release_object(version,release_track,"")
        repo=sys.argv[4]
        if (repo=='qd'):
            print(release_object["qd_changelog"])
        else:
            qd_tag=sys.argv[5]
            changelog=release_object["android_changelog"]+"\nqd tag: "+TAG_URL_PATTERN.format(QUICK_DELIVERY_SDK,qd_tag)
            print(changelog)