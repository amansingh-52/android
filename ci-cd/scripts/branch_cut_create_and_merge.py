import os
from os import environ

from constants import (
	BRANCH_CUT_PR_NAME_TEMPLATE,
	BRANCH_CUT_REPOSITORY_PR_BODY_TEMPLATE,
	BRANCH_CUT_SUB_REPOSITORY_PR_BODY_TEMPLATE
)
from github_api_utils import get_commits_between_branches, create_pull_request_and_merge
from github_changelog_utils import get_github_changelog
from gradle_utils import (
	get_current_major_version, get_current_minor_version, get_current_patch_version,
	get_new_versions, create_version_name_with_v
)

CURRENT_BRANCH_NAME = environ['CURRENT_BRANCH_NAME']
TARGET_BRANCH_NAME = environ['TARGET_BRANCH_NAME']
UPDATE_TYPE = environ['UPDATE_TYPE']


def create_pr(repository, pr_title, pr_body, commits):
	print(pr_title)
	print(pr_body)

	if not commits:
		print("Commits are empty for {0}".format(repository))
		return None, True

	return create_pull_request_and_merge(repository, TARGET_BRANCH_NAME, CURRENT_BRANCH_NAME, pr_title, pr_body)


def create_sub_repository_pr(repository):
	major_version, minor_version, patch_version = get_new_versions(
		UPDATE_TYPE,
		get_current_major_version(repository),
		get_current_minor_version(repository),
		get_current_patch_version(repository)
	)
	new_version_with_v = create_version_name_with_v(major_version, minor_version, patch_version)

	pr_title = BRANCH_CUT_PR_NAME_TEMPLATE.format(CURRENT_BRANCH_NAME, TARGET_BRANCH_NAME, new_version_with_v).strip()

	commits = get_commits_between_branches(repository, TARGET_BRANCH_NAME, CURRENT_BRANCH_NAME)

	pr_body = BRANCH_CUT_SUB_REPOSITORY_PR_BODY_TEMPLATE.format(get_github_changelog(repository, commits)).strip()

	return create_pr(repository, pr_title, pr_body, commits)


def create_repository_pr(repository, sub_repository_pull_url):
	major_version, minor_version, patch_version = get_new_versions(
		UPDATE_TYPE,
		get_current_major_version(repository),
		get_current_minor_version(repository),
		get_current_patch_version(repository)
	)
	new_version_with_v = create_version_name_with_v(major_version, minor_version, patch_version)

	pr_title = BRANCH_CUT_PR_NAME_TEMPLATE.format(
		CURRENT_BRANCH_NAME, TARGET_BRANCH_NAME, new_version_with_v).strip()

	commits = get_commits_between_branches(repository, TARGET_BRANCH_NAME, CURRENT_BRANCH_NAME)

	pr_body = BRANCH_CUT_REPOSITORY_PR_BODY_TEMPLATE.format(
		get_github_changelog(repository, commits), sub_repository_pull_url
	).strip()

	return create_pr(repository, pr_title, pr_body, commits)


def create_and_merge_prs(repository, sub_repository):
	sub_repository_pr_url, is_sub_repo_pr_merged_success = create_sub_repository_pr(sub_repository)
	main_repository_pr_url, is_main_repo_pr_merged_success = create_repository_pr(repository, sub_repository_pr_url)

	return is_sub_repo_pr_merged_success and is_main_repo_pr_merged_success


if __name__ == '__main__':
	REPOSITORY = environ['REPOSITORY']
	SUB_REPOSITORY = environ['SUB_REPOSITORY']

	if REPOSITORY is None:
		print('Repository is a required field')
		exit(1)
	elif SUB_REPOSITORY is None:
		print('Sub Repository is a required field')
		exit(1)

	merge_success = create_and_merge_prs(REPOSITORY, SUB_REPOSITORY)

	with open(os.environ['GITHUB_ENV'], 'a') as fh:
		print(f'BRANCH_CUT_MERGE_SUCCESS={merge_success}', file=fh)
