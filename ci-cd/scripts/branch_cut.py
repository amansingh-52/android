from os import environ

from constants import BRANCH_CUT_PR_NAME_TEMPLATE, BRANCH_CUT_REPOSITORY_PR_BODY_TEMPLATE, \
    BRANCH_CUT_SUB_REPOSITORY_PR_BODY_TEMPLATE
from github_api_utils import get_commits_between_branches, create_pull_request
from github_changelog_utils import get_github_changelog
from gradle_utils import get_current_version_name_with_v

CURRENT_BRANCH_NAME = environ['CURRENT_BRANCH_NAME']
TARGET_BRANCH_NAME = environ['TARGET_BRANCH_NAME']


def create_sub_repository_pr(repository):
    pr_title = BRANCH_CUT_PR_NAME_TEMPLATE.format(
        CURRENT_BRANCH_NAME, TARGET_BRANCH_NAME, get_current_version_name_with_v()).strip()
    print(pr_title)

    pr_body = BRANCH_CUT_SUB_REPOSITORY_PR_BODY_TEMPLATE.format(
        get_github_changelog(
            repository, get_commits_between_branches(repository, TARGET_BRANCH_NAME, CURRENT_BRANCH_NAME)
        )
    ).strip()
    print(pr_body)

    return create_pull_request(repository, TARGET_BRANCH_NAME, CURRENT_BRANCH_NAME, pr_title, pr_body)


def create_repository_pr(repository, sub_repository_pull_url):
    pr_title = BRANCH_CUT_PR_NAME_TEMPLATE.format(
        CURRENT_BRANCH_NAME, TARGET_BRANCH_NAME, get_current_version_name_with_v()).strip()
    print(pr_title)

    pr_body = BRANCH_CUT_REPOSITORY_PR_BODY_TEMPLATE.format(
        get_github_changelog(
            repository, get_commits_between_branches(repository, TARGET_BRANCH_NAME, CURRENT_BRANCH_NAME)
        ), sub_repository_pull_url
    ).strip()
    print(pr_body)

    return create_pull_request(repository, TARGET_BRANCH_NAME, CURRENT_BRANCH_NAME, pr_title, pr_body)


def create_prs(repository, sub_repository):
    create_repository_pr(repository, create_sub_repository_pr(sub_repository))


if __name__ == '__main__':
    REPOSITORY = environ['REPOSITORY']
    SUB_REPOSITORY = environ['SUB_REPOSITORY']

    if REPOSITORY is None:
        print('Repository is a required field')
        exit(1)
    elif SUB_REPOSITORY is None:
        print('Sub Repository is a required field')
        exit(1)

    create_prs(REPOSITORY, SUB_REPOSITORY)
