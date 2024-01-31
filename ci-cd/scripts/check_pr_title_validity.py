from os import environ

from pr_utils import is_pr_title_valid, is_pr_raised_from_non_protected_branch_to_release_branch, \
	has_hotfix_or_revert_in_pr_title, is_allowed_release_tag

if __name__ == '__main__':
	TITLE = environ['TITLE']
	SOURCE_BRANCH = environ['SOURCE_BRANCH']
	TARGET_BRANCH = environ['TARGET_BRANCH']

	if TITLE is None:
		print('Short Message is a required field')
		exit(1)

	if is_pr_raised_from_non_protected_branch_to_release_branch(SOURCE_BRANCH, TARGET_BRANCH) and \
		not is_allowed_release_tag(TITLE):
		if not has_hotfix_or_revert_in_pr_title(TITLE):
			print("PR title for '{0}' should have 'HOTFIX' or 'REVERT' keywords".format(TARGET_BRANCH))
			exit(1)

	if is_pr_title_valid(TITLE):
		print("{0} is a valid PR title".format(TITLE))
	else:
		print("{0} is not a valid PR title".format(TITLE))
		exit(1)
