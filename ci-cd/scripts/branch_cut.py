from os import environ

from github_api_utils import get_commits_between_branches, create_pull_request
from github_changelog_utils import get_github_changelog
from gradle_utils import get_current_version_name_with_v

CURRENT_BRANCH_NAME = environ['CURRENT_BRANCH_NAME']
TARGET_BRANCH_NAME = environ['TARGET_BRANCH_NAME']

PR_NAME_TEMPLATE = "Branch Cut from {0} to {1} for {2}"
PR_BODY_TEMPLATE = """### Summary
{0}"""


def create_pr(repository):
    pr_title = PR_NAME_TEMPLATE.format(
        CURRENT_BRANCH_NAME, TARGET_BRANCH_NAME, get_current_version_name_with_v()).strip()
    print(pr_title)

    pr_body = PR_BODY_TEMPLATE.format(
        get_github_changelog(
            repository, get_commits_between_branches(repository, TARGET_BRANCH_NAME, CURRENT_BRANCH_NAME))
    ).strip()
    print(pr_body)

    create_pull_request(repository, TARGET_BRANCH_NAME, CURRENT_BRANCH_NAME, pr_title, pr_body)


if __name__ == '__main__':
    REPOSITORY = environ['REPOSITORY']
    SUB_REPOSITORY = environ['SUB_REPOSITORY']

    if REPOSITORY is None:
        print('Repository is a required field')
        exit(1)
    elif SUB_REPOSITORY is None:
        print('Sub Repository is a required field')
        exit(1)

    create_pr(REPOSITORY)
    create_pr(SUB_REPOSITORY)
