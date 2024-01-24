from os import environ
from re import findall

from constants import PULL_REQUEST_PATTERN, LABEL_FOR_BRANCH_CUT_MERGE
from github_api_utils import get_commits_between_branches, get_labels_from_pull_request_number

CURRENT_BRANCH_NAME = environ['CURRENT_BRANCH_NAME']
TARGET_BRANCH_NAME = environ['TARGET_BRANCH_NAME']


def get_pull_request(short_message):
	pull_request_number_groups = findall(PULL_REQUEST_PATTERN, short_message)
	pull_request_number = pull_request_number_groups[0] if pull_request_number_groups else ''

	pull_request_number_without_hash = pull_request_number.replace('#', '')

	return pull_request_number_without_hash


def check_merge_validity_in_repo(repository):
	commits_between_branches = get_commits_between_branches(repository, CURRENT_BRANCH_NAME, TARGET_BRANCH_NAME)

	for commit in commits_between_branches:
		commit_message = commit.get('commit', {}).get('message', '')
		short_commit_message_end_index = commit_message.find('\n')

		short_message = commit_message[:short_commit_message_end_index] if short_commit_message_end_index != -1 \
			else commit_message

		pull_request_number = get_pull_request(short_message.strip())

		if pull_request_number:
			labels = get_labels_from_pull_request_number(repository, pull_request_number)

			if LABEL_FOR_BRANCH_CUT_MERGE in labels:
				return True

	return False


def check_merge_validity(repository, sub_repository):
	return check_merge_validity_in_repo(repository) or check_merge_validity_in_repo(sub_repository)


if __name__ == '__main__':
	REPOSITORY = environ['REPOSITORY']
	SUB_REPOSITORY = environ['SUB_REPOSITORY']

	if REPOSITORY is None:
		print('Repository is a required field')
		exit(1)
	elif SUB_REPOSITORY is None:
		print('Sub Repository is a required field')
		exit(1)

	result = check_merge_validity(REPOSITORY, SUB_REPOSITORY)

	if not result:
		print('Merge validity check failed. Exiting with status 1.')
		exit(1)
