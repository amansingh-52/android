import os
from os import environ

from constants import (
	BRANCH_CUT_PR_NAME_TEMPLATE,
	BRANCH_CUT_REPOSITORY_PR_BODY_TEMPLATE,
	BRANCH_CUT_SUB_REPOSITORY_PR_BODY_TEMPLATE
)
from github_api_utils import get_commits_between_branches, create_pull_request_and_merge, create_pull_request
from github_changelog_utils import get_github_changelog
from gradle_utils import (
	get_current_major_version, get_current_minor_version, get_current_patch_version,
	get_new_versions, create_version_name_with_v
)


def create_pr(repository, current_branch, target_branch, pr_title, pr_body, commits, merge_pr):
	print(pr_title)
	print(pr_body)

	if not commits:
		print("Commits are empty for {0}".format(repository))
		return None, True

	if merge_pr:
		return create_pull_request_and_merge(repository, current_branch, target_branch, pr_title, pr_body)
	else:
		return create_pull_request(repository, current_branch, target_branch, pr_title, pr_body), False


def create_sub_repository_pr(repository, update_type, current_branch, target_branch, merge_pr):
	if update_type == 'none':
		major_version, minor_version, patch_version = get_current_major_version(repository), get_current_minor_version(
			repository), get_current_patch_version(repository)
	else:
		major_version, minor_version, patch_version = get_new_versions(
			update_type,
			get_current_major_version(repository),
			get_current_minor_version(repository),
			get_current_patch_version(repository)
		)

	version_with_v = create_version_name_with_v(major_version, minor_version, patch_version)

	pr_title = BRANCH_CUT_PR_NAME_TEMPLATE.format(current_branch, target_branch, version_with_v).strip()

	commits = get_commits_between_branches(repository, current_branch, target_branch)

	pr_body = BRANCH_CUT_SUB_REPOSITORY_PR_BODY_TEMPLATE.format(get_github_changelog(repository, commits)).strip()

	return create_pr(repository, current_branch, target_branch, pr_title, pr_body, commits, merge_pr)


def create_repository_pr(repository, sub_repository_pull_url, update_type, current_branch, target_branch, merge_pr):
	if update_type == 'none':
		major_version, minor_version, patch_version = get_current_major_version(repository), get_current_minor_version(
			repository), get_current_patch_version(repository)
	else:
		major_version, minor_version, patch_version = get_new_versions(
			update_type,
			get_current_major_version(repository),
			get_current_minor_version(repository),
			get_current_patch_version(repository)
		)

	version_with_v = create_version_name_with_v(major_version, minor_version, patch_version)

	pr_title = BRANCH_CUT_PR_NAME_TEMPLATE.format(
		CURRENT_BRANCH_NAME, TARGET_BRANCH_NAME, version_with_v).strip()

	commits = get_commits_between_branches(repository, current_branch, target_branch)

	pr_body = BRANCH_CUT_REPOSITORY_PR_BODY_TEMPLATE.format(
		get_github_changelog(repository, commits), sub_repository_pull_url
	).strip()

	return create_pr(repository, current_branch, target_branch, pr_title, pr_body, commits, merge_pr)


def create_both_prs(repository, sub_repository, update_type, current_branch, target_branch, merge_pr):
	sub_repository_pr_url, is_sub_repo_pr_merged_success = create_sub_repository_pr(sub_repository, update_type, current_branch, target_branch, merge_pr)
	main_repository_pr_url, is_main_repo_pr_merged_success = create_repository_pr(repository, sub_repository_pr_url, update_type, current_branch, target_branch, merge_pr)

	return is_sub_repo_pr_merged_success and is_main_repo_pr_merged_success


if __name__ == '__main__':
	REPOSITORY = environ['REPOSITORY']
	SUB_REPOSITORY = environ['SUB_REPOSITORY']
	CURRENT_BRANCH_NAME = environ['CURRENT_BRANCH_NAME']
	TARGET_BRANCH_NAME = environ['TARGET_BRANCH_NAME']
	UPDATE_TYPE = environ['UPDATE_TYPE']
	ACTION_TYPE = environ['ACTION_TYPE']

	required_fields = [REPOSITORY, SUB_REPOSITORY, CURRENT_BRANCH_NAME, TARGET_BRANCH_NAME, UPDATE_TYPE, ACTION_TYPE]

	if None in required_fields:
		print('One or more required fields are missing')
		exit(1)

	should_merge_prs = ACTION_TYPE == 'create_and_merge'
	is_merge_success = create_both_prs(REPOSITORY, SUB_REPOSITORY, UPDATE_TYPE, CURRENT_BRANCH_NAME, TARGET_BRANCH_NAME, should_merge_prs)

	with open(os.environ['GITHUB_ENV'], 'a') as fh:
		print(f'IS_BRANCH_CUT_MERGE_SUCCESS={is_merge_success}', file=fh)
