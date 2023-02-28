import json
import mimetypes
import ntpath
from json import dumps
from os import environ

import requests

from is_prerelease import is_prerelease

RELEASES_URL_PATTERN = 'https://api.github.com/repos/grofers/{0}/releases'
LATEST_RELEASE_URL_PATTERN = 'https://api.github.com/repos/grofers/{0}/releases/latest'
COMPARE_BRANCHES_URL_PATTERN = 'https://api.github.com/repos/grofers/{0}/compare/{1}...{2}'

FILE_URL_PATTERN = 'https://raw.githubusercontent.com/grofers/{0}/{1}/{2}'

PULLS_URL_PATTERN = 'https://api.github.com/repos/grofers/{0}/pulls'

ACCEPT = 'Accept'
ACCEPT_TYPE_JSON = 'application/vnd.github.v3+json'
CONTENT_TYPE = 'Content-Type'
CONTENT_TYPE_JSON = 'application/json'
AUTHORIZATION = 'Authorization'


def get_response_from_github_url(url, exit_on_failure=True):
    response = requests.get(
        url, headers={
            CONTENT_TYPE: CONTENT_TYPE_JSON,
            AUTHORIZATION: 'token ' + environ['GITHUB_TOKEN']
        })

    if not response.ok:
        print('Received {1} from GitHub Api: {0}'.format(url, response.status_code))
        print('Message: {0}'.format(response.json()['message']))
        print(dumps(response.json(), indent=4))
        if exit_on_failure:
            exit(1)
        return ''

    try:
        return response.json()
    except requests.exceptions.JSONDecodeError:
        return response.text


def post_response_to_github_url(url, headers=None, data=None, json_data=None, params=None, files=None,
                                exit_on_failure=True):
    if headers is None:
        headers = {
            ACCEPT: ACCEPT_TYPE_JSON,
            CONTENT_TYPE: CONTENT_TYPE_JSON,
        }

    headers[AUTHORIZATION] = 'token ' + environ['GITHUB_TOKEN']

    response = requests.post(url, headers=headers, data=data, json=json_data, params=params, files=files)

    if not response.ok:
        print('Received {1} from GitHub Api: {0}'.format(url, response.status_code))
        print('Message: {0}'.format(response.json()['message']))
        print(dumps(response.json(), indent=4))
        if exit_on_failure:
            exit(1)
        return ''

    try:
        return response.json()
    except requests.exceptions.JSONDecodeError:
        return response.text


def get_releases_from_github(repository):
    return get_response_from_github_url(RELEASES_URL_PATTERN.format(repository))


def get_latest_release_from_github(repository):
    return get_response_from_github_url(LATEST_RELEASE_URL_PATTERN.format(repository))


def get_previous_release_tag(repository):
    if is_prerelease():
        response = get_releases_from_github(repository)

        for release in response:
            if release['prerelease']:
                return release['tag_name']

    else:
        response = get_latest_release_from_github(repository)
        return response['tag_name']


def get_commits_since_previous_release(repository):
    previous_release_tag = get_previous_release_tag(repository)

    print("Previous Release Tag for {0}: {1}\n".format(repository, previous_release_tag))

    compare_branch_url = COMPARE_BRANCHES_URL_PATTERN.format(repository, previous_release_tag, environ['BRANCH'])

    response = get_response_from_github_url(compare_branch_url)

    return response['commits']


def get_commits_between_branches(repository, target_branch, current_branch=None):
    if current_branch is None:
        current_branch = environ['BRANCH']

    compare_branch_url = COMPARE_BRANCHES_URL_PATTERN.format(repository, target_branch, current_branch)

    response = get_response_from_github_url(compare_branch_url)

    return response['commits']


def get_file_data(repository, branch, file_path):
    file_url = FILE_URL_PATTERN.format(repository, branch, file_path)

    response = get_response_from_github_url(file_url)

    return response


def create_pull_request(repository, target_branch, current_branch, title, body):
    data = {'head': current_branch, 'base': target_branch, 'title': title, 'body': body}

    pulls_url = PULLS_URL_PATTERN.format(repository)

    response = post_response_to_github_url(pulls_url, data=json.dumps(data))

    return response['html_url']


def create_github_release(repository, body):
    releases_url = RELEASES_URL_PATTERN.format(repository)

    response = post_response_to_github_url(releases_url, data=json.dumps(body))

    upload_url = response['upload_url']

    return upload_url[:upload_url.index('{?')]


def upload_file(url, file):
    mime_type = mimetypes.guess_type(file)[0]
    if mime_type is None:
        mime_type = "application/octet-stream"

    print('Uploading {0}'.format(ntpath.basename(file)))
    print('MimeType: {0}'.format(mime_type))

    with open(file, 'rb') as f_data:
        response = post_response_to_github_url(
            url,
            headers={CONTENT_TYPE: mime_type},
            params={'name': ntpath.basename(file)},
            files={'file': f_data},
            exit_on_failure=False
        )
        if response != '':
            print('File {0} Uploaded Successfully'.format(ntpath.basename(file)))


if __name__ == '__main__':
    REPOSITORY = environ['REPOSITORY']

    if REPOSITORY is None:
        print('Repository is a required field')
        exit(1)

    print(get_commits_since_previous_release(REPOSITORY))
