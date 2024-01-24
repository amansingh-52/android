import json
from os import environ

from constants import (
	SLACK_TEAM_IDENTIFIER_MAPPING, ANDROID_TECH_CHANNEL_ID, SLACK_FILE_PATH_GLOBS
)
from github_api_utils import get_commits_since_previous_release
from gradle_utils import get_current_version_name, get_current_version_name_with_v
from slack_changelog_utils import get_slack_changelog
from slack_changelog_utils import merge_slack_changelogs
from slack_changelog_utils import send_message
from message_template_constants import (
    DIVIDER, SECTION_TEMPLATE_SECTION_WITH_MARKDOWN
)

MESSAGE_TEMPLATE_START = """
[
    {
        "type": "header",
        "text": {
            "type": "plain_text",
            "text": "Final Change Logs",
            "emoji": true
        }
    },
    {
        "type": "divider"
    },"""

MESSAGE_TEMPLATE_END = """
    {
        "type": "section",
        "text": {
            "type": "mrkdwn",
            "text": "Please test the below shared builds"
        }
    }
]
"""

RELEASE_NOTES_TEMPLATE = """{0}
{1}"""


def get_release_data(repository, sub_repository):
	tag = get_current_version_name_with_v()
	version = get_current_version_name()

	repository_changelog = get_slack_changelog(repository, get_commits_since_previous_release(repository))
	sub_repository_changelog = get_slack_changelog(sub_repository, get_commits_since_previous_release(sub_repository))

	changelog = merge_slack_changelogs(repository_changelog, sub_repository_changelog)

	release_track = environ['RELEASE_TRACK'].capitalize()

	return tag, version, changelog, release_track


def get_block_from_release_notes(release_notes):
	release_notes_block = ''

	release_notes = release_notes.split("\n")

	release_notes_section = ''

	for release_note in release_notes:
		if len(release_notes_section + release_note) > 2999:
			release_notes_block += SECTION_TEMPLATE_SECTION_WITH_MARKDOWN.format(
				json.dumps(release_notes_section))
			release_notes_section = ''
		release_notes_section += release_note + "\n"

	if release_notes_section:
		release_notes_block += SECTION_TEMPLATE_SECTION_WITH_MARKDOWN.format(
			json.dumps(release_notes_section))

	return release_notes_block


def format_message(repository, sub_repository):
	tag, version, changelog, release_track = get_release_data(repository, sub_repository)

	blocks = MESSAGE_TEMPLATE_START.strip()

	for mapping in SLACK_TEAM_IDENTIFIER_MAPPING:
		team_changelog = changelog.get(mapping[0])

		if team_changelog is not None and len(team_changelog.strip()) > 0:
			blocks += get_block_from_release_notes(RELEASE_NOTES_TEMPLATE.format(mapping[1], team_changelog))
			blocks += DIVIDER

	blocks += MESSAGE_TEMPLATE_END.strip()

	print(blocks)

	return blocks, changelog


# Saved Thread time_ts format is "Version#Thread_TS" in GitHub variables
# We try to get thread_ts if version matches with current version otherwise None
def get_thread_ts_if_version_matches(version_with_thread_ts):
	print(version_with_thread_ts)
	tag = get_current_version_name_with_v()
	splits = version_with_thread_ts.split("#")
	thread_ts = None

	if len(splits) >= 2 and splits[0] == tag:
		thread_ts = splits[1]
	else:
		print("Error: Insufficient elements or the first element does not match the specified tag.")

	return thread_ts


def post_messages(repository, sub_repository, version_with_thread_ts):
	thread_ts = get_thread_ts_if_version_matches(version_with_thread_ts)

	if thread_ts is None:
		exit(1)

	blocks, changelog = format_message(repository, sub_repository)
	send_message(channel=ANDROID_TECH_CHANNEL_ID, blocks=blocks, text=changelog, file_path_globs=SLACK_FILE_PATH_GLOBS,
	             thread_ts=thread_ts)


if __name__ == '__main__':
	REPOSITORY = environ['REPOSITORY']
	SUB_REPOSITORY = environ['SUB_REPOSITORY']
	VERSION_WITH_THREAD_TS = environ['RELEASE_PLAN_THREAD_ID']

	if REPOSITORY is None:
		print('Repository is a required field')
		exit(1)
	elif VERSION_WITH_THREAD_TS is None:
		print('Thread is a required field')
		exit(1)
	elif SUB_REPOSITORY is None:
		print('Sub Repository is a required field')
		exit(1)

	post_messages(REPOSITORY, SUB_REPOSITORY, VERSION_WITH_THREAD_TS)
