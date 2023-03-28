from os import environ
from re import findall

PR_TITLE_PATTERN = '([A-Z-]+) \| (.*) '

# Except for CI CD, every other identifier would show in Changelog
TEAM_IDENTIFIERS = ['CI-CD', 'PF', 'FEED', 'PLP', 'SLP', 'PDP', 'CART', 'POX', 'OTHER']


def is_pr_title_valid(title):
    matches = findall(PR_TITLE_PATTERN, title)
    if len(matches) == 0:
        return False
    team_identifier = matches[0][0]
    return team_identifier in TEAM_IDENTIFIERS


if __name__ == '__main__':
    TITLE = environ['TITLE']

    if TITLE is None:
        print('Short Message is a required field')
        exit(1)

    if is_pr_title_valid(TITLE):
        print("{0} is a valid PR title".format(TITLE))
    else:
        print("{0} is not a valid PR title".format(TITLE))
        exit(1)
