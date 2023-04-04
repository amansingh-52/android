from re import findall

from constants import PR_TITLE_PATTERN, PR_VALID_TEAM_IDENTIFIERS


def get_team_identifier_from_pr_title(title):
    matches = findall(PR_TITLE_PATTERN, title)
    if len(matches) == 0:
        return None
    return matches[0][0]


def is_pr_title_valid(title):
    return get_team_identifier_from_pr_title(title) in PR_VALID_TEAM_IDENTIFIERS
