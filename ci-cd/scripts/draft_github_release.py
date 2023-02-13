import glob
from datetime import datetime
from os import environ

from github_api_utils import get_commits_since_previous_release, \
    create_github_release, upload_file
from github_changelog_utils import get_github_changelog
from gradle_utils import get_current_version_name_with_v
from is_prerelease import is_prerelease
from is_release_required import is_release_required

FILE_PATH_GLOBS = ['**/build/outputs/apk/**/**/*.apk', '**/build/outputs/bundle/**/*.aab']

RELEASE_NOTES_TEMPLATE = """# Release Notes ({0})
{1}

## Quick Delivery SDK Version: [{2}](https://github.com/grofers/{3}/releases/tag/{2})"""

SUB_RELEASE_NOTES_TEMPLATE = """# Release Notes ({0})
{1}

## Android Version: [{2}](https://github.com/grofers/{3}/releases/tag/{2})"""


def get_release_data(repository, sub_repository):
    tag = get_current_version_name_with_v()

    changelog = get_github_changelog(repository, get_commits_since_previous_release(repository))
    sub_changelog = get_github_changelog(sub_repository, get_commits_since_previous_release(sub_repository))

    return tag, changelog, sub_changelog


def create_release_tag_and_upload(repository, branch, release_notes, tag):
    if is_release_required(repository, tag):
        body = {
            'tag_name': tag,
            'target_commitish': branch,
            'name': tag,
            'body': release_notes,
            'draft': False,
            'prerelease': is_prerelease()
        }

        upload_url = create_github_release(repository, body)

        print("{0} Release for {1} Created Successfully".format(tag, repository))

        for file_path_glob in FILE_PATH_GLOBS:
            files = glob.glob(file_path_glob)
            for file in files:
                upload_file(upload_url, file)
    else:
        print("GitHub Tag {0} for {1} already exists. Cannot create tag".format(tag, repository))
        exit(1)


def create_release(repository, sub_repository):
    tag, changelog, sub_changelog = get_release_data(repository, sub_repository)

    release_notes = RELEASE_NOTES_TEMPLATE.format(datetime.now().strftime('%d-%m-%y'), changelog, tag, sub_repository)

    print(release_notes)

    sub_release_notes = SUB_RELEASE_NOTES_TEMPLATE \
        .format(datetime.now().strftime('%d-%m-%y'), sub_changelog, tag, repository)

    print(sub_release_notes)

    create_release_tag_and_upload(repository, environ['BRANCH'], release_notes, tag)
    create_release_tag_and_upload(sub_repository, environ['QD_BRANCH'], sub_release_notes, tag)


if __name__ == '__main__':
    REPOSITORY = environ['REPOSITORY']
    SUB_REPOSITORY = environ['SUB_REPOSITORY']

    if REPOSITORY is None:
        print('Repository is a required field')
        exit(1)
    elif SUB_REPOSITORY is None:
        print('Sub Repository is a required field')
        exit(1)

    create_release(REPOSITORY, SUB_REPOSITORY)
