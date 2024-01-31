from re import findall

from constants import PR_TITLE_PATTERN, PR_VALID_TEAM_IDENTIFIERS, \
	HOTFIX_OR_REVERT_PR_TITLE_PATTERN, PROTECTED_BRANCH_LIST, RELEASE_BRANCH_LIST, \
	ALLOWED_RELEASE_TAGS


def get_team_identifier_from_pr_title(title):
	matches = findall(PR_TITLE_PATTERN, title)
	if len(matches) == 0:
		return None
	return matches[0][0]


def is_pr_title_valid(title):
	return get_team_identifier_from_pr_title(title) in PR_VALID_TEAM_IDENTIFIERS


def has_hotfix_or_revert_in_pr_title(title):
	matches = findall(HOTFIX_OR_REVERT_PR_TITLE_PATTERN, title)
	if len(matches) == 0:
		return False
	return True


def is_pr_raised_from_non_protected_branch_to_release_branch(source_branch, target_branch):
	return source_branch not in PROTECTED_BRANCH_LIST and target_branch in RELEASE_BRANCH_LIST


def is_allowed_release_tag(title):
	matches = findall(PR_TITLE_PATTERN, title)
	if len(matches) == 0:
		return False
	team_identifier =  matches[0][0]
	return team_identifier in ALLOWED_RELEASE_TAGS
