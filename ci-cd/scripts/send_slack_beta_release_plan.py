import json
from os import environ

from common_utils import read_json_from_assets
from constants import RELEASE_PLAN_JSON_PATH, SLACK_TEAM_IDENTIFIER_MAPPING, UPDATE_TYPE_MINOR_BETA, \
	ANDROID_TECH_CHANNEL_ID, RELEASE_PLAN_REPO_VAR_NAME, VERSION_WITH_THREAD_TS
from github_api_utils import update_repo_variables_value
from gradle_utils import get_new_version_name_with_v
from message_template_constants import (
	MESSAGE_TEMPLATE_END_TAG_ANDROID_DEV, SECTION_TEMPLATE_SECTION_WITH_MARKDOWN,
)
from slack_changelog_utils import send_message

MESSAGE_TEMPLATE_START = """
[
    {{
        "type": "header",
        "text": {{
            "type": "plain_text",
            "text": ":blinkit: Beta Release Plan for {0} :blinkit:",
            "emoji": true
        }}
    }},
    {{
        "type": "section",
        "text": {{
            "type": "mrkdwn",
            "text": "Branch Cut on *{1}*"
        }}
    }},
    {{
        "type": "divider"
    }},"""


def format_message(repository, release_plan_json):
	app_version = get_new_version_name_with_v(update_type=UPDATE_TYPE_MINOR_BETA, repository=repository, branch='beta_release')

	branch_cut_time = release_plan_json['branch_cut_time']
	block_message = MESSAGE_TEMPLATE_START.strip().format(app_version, branch_cut_time)

	all_empty = all(not feature_list for feature_list in release_plan_json["features"].values())

	if all_empty:
		print('Features list is empty')
		exit(1)

	for mapping in SLACK_TEAM_IDENTIFIER_MAPPING:
		team_features = release_plan_json['features'][mapping[0]]
		count = 1

		if team_features:
			text = mapping[1] + ' \n '
			for feature in team_features:
				text += str(count) + '. ' + feature + ' \n '
				count += 1
			block_message += SECTION_TEMPLATE_SECTION_WITH_MARKDOWN.format(json.dumps(text))

	block_message += MESSAGE_TEMPLATE_END_TAG_ANDROID_DEV.strip()

	print(block_message)

	return block_message, app_version


if __name__ == '__main__':
	REPOSITORY = environ['REPOSITORY']

	if REPOSITORY is None:
		print('Repository is a required field')
		exit(1)

	json_data = read_json_from_assets(RELEASE_PLAN_JSON_PATH)
	print(json_data)

	blocks, version_with_v = format_message(REPOSITORY, json_data)

	thread_ts = send_message(channel=ANDROID_TECH_CHANNEL_ID, blocks=blocks)
	print(thread_ts)

	update_repo_variables_value(REPOSITORY, RELEASE_PLAN_REPO_VAR_NAME, VERSION_WITH_THREAD_TS.format(version_with_v, str(thread_ts)))
