import json
import mimetypes
import ntpath
from json import dumps
from os import environ, getenv

import requests

from constants import (
	CONTENT_TYPE, CONTENT_TYPE_JSON, ACCEPT, GITHUB_ACCEPT_TYPE_JSON, AUTHORIZATION,
	GITHUB_RELEASES_URL_PATTERN, GITHUB_LATEST_RELEASE_URL_PATTERN,
	GITHUB_COMPARE_BRANCHES_URL_PATTERN, GITHUB_FILE_URL_PATTERN, GITHUB_PULLS_URL_PATTERN,
	GITHUB_MERGE_URL_PATTERN, GITHUB_PULL_LABELS_URL_PATTERN, GITHUB_UPDATE_REPO_VARIABLE, GITHUB_ACCEPT_TYPE_RAW
)
from is_prerelease import is_prerelease


def get_response_from_github_url(url, read_raw_response=False, exit_on_failure=True):
	request_headers = {
		CONTENT_TYPE: CONTENT_TYPE_JSON,
		AUTHORIZATION: 'token ' + environ['GITHUB_TOKEN']
	}
	if read_raw_response:
		request_headers[ACCEPT] = GITHUB_ACCEPT_TYPE_RAW
	response = requests.get(url, headers=request_headers)

	if not response.ok:
		print('Received {1} from GitHub Api: {0}'.format(url, response.status_code))
		try:
			print('Message: {0}'.format(response.json()['message']))
			print(dumps(response.json(), indent=4))
		except requests.exceptions.JSONDecodeError:
			print('Message: {0}'.format(response.text))
		if exit_on_failure:
			exit(1)
		return ''

	try:
		return response.json()
	except requests.exceptions.JSONDecodeError:
		return response.text


def post_github_request(url, headers=None, data=None, json_data=None, params=None, files=None, exit_on_failure=True):
	return send_github_request(url, method='POST', headers=headers, data=data, json_data=json_data, params=params,
	                           files=files, exit_on_failure=exit_on_failure)


def put_github_request(url, headers=None, data=None, json_data=None, params=None, files=None, exit_on_failure=True):
	return send_github_request(url, method='PUT', headers=headers, data=data, json_data=json_data, params=params,
	                           files=files, exit_on_failure=exit_on_failure)


def patch_github_request(url, headers=None, data=None, json_data=None, params=None, files=None, exit_on_failure=True):
	return send_github_request(url, method='PATCH', headers=headers, data=data, json_data=json_data, params=params,
	                           files=files, exit_on_failure=exit_on_failure)


def send_github_request(url, method, headers=None, data=None, json_data=None, params=None, files=None,
                        exit_on_failure=True):
	if headers is None:
		headers = {
			ACCEPT: GITHUB_ACCEPT_TYPE_JSON,
			CONTENT_TYPE: CONTENT_TYPE_JSON,
		}

	headers[AUTHORIZATION] = 'token ' + environ['GITHUB_TOKEN']

	response = requests.request(method, url, headers=headers, data=data, json=json_data, params=params, files=files)

	if not response.ok:
		print('Received {1} from GitHub API: {0}'.format(url, response.status_code))
		print('Message: {0}'.format(response.json().get('message', '')))
		print(dumps(response.json(), indent=4))
		if exit_on_failure:
			exit(1)
		return ''

	try:
		return response.json()
	except requests.exceptions.JSONDecodeError:
		return response.text


def get_releases_from_github(repository):
	return get_response_from_github_url(GITHUB_RELEASES_URL_PATTERN.format(repository))


def get_latest_release_from_github(repository):
	return get_response_from_github_url(GITHUB_LATEST_RELEASE_URL_PATTERN.format(repository))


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

	compare_branch_url = GITHUB_COMPARE_BRANCHES_URL_PATTERN.format(repository, previous_release_tag, environ['BRANCH'])

	response = get_response_from_github_url(compare_branch_url)

	return response['commits']


def get_commits_between_branches(repository, current_branch, target_branch):
	if current_branch is None:
		current_branch = environ['BRANCH']

	compare_branch_url = GITHUB_COMPARE_BRANCHES_URL_PATTERN.format(repository, target_branch, current_branch)

	response = get_response_from_github_url(compare_branch_url)

	return response['commits']


def get_labels_from_pull_request_number(repository, pull_request_number):
	if pull_request_number is None:
		return []

	labels_url = GITHUB_PULL_LABELS_URL_PATTERN.format(repository, pull_request_number)

	response_data = get_response_from_github_url(labels_url)

	if isinstance(response_data, list):
		label_names = [label['name'] for label in response_data]

		return label_names
	else:
		print("Unexpected response format.")
		return []


def get_file_data(repository, branch, file_path):
	file_url = GITHUB_FILE_URL_PATTERN.format(repository, branch, file_path)

	response = get_response_from_github_url(file_url, read_raw_response=True, exit_on_failure=False)

	return response


def create_pull_request(repository, current_branch, target_branch, title, body):
	data = {'head': current_branch, 'base': target_branch, 'title': title, 'body': body}

	pulls_url = GITHUB_PULLS_URL_PATTERN.format(repository)

	response = post_github_request(url=pulls_url, data=json.dumps(data))

	return response['html_url']


def create_pull_request_and_merge(repository, current_branch, target_branch, title, body):
	data = {'head': current_branch, 'base': target_branch, 'title': title, 'body': body}

	pulls_url = GITHUB_PULLS_URL_PATTERN.format(repository)

	print('create_pull_request_and_merge: {0}'.format(pulls_url))
	response = post_github_request(url=pulls_url, data=json.dumps(data))

	pr_number = response['number']
	pr_url = response['html_url']
	is_merged = False

	if pr_number is not None:
		merge_url = GITHUB_MERGE_URL_PATTERN.format(repository, pr_number)
		merge_data = {
			'commit_title': title,
			'merge_method': 'merge'
		}
		response = put_github_request(url=merge_url, data=json.dumps(merge_data))
		is_merged = response.get('merged', False)

		print(response)

	return pr_url, is_merged


def create_github_release(repository, body):
	releases_url = GITHUB_RELEASES_URL_PATTERN.format(repository)

	response = post_github_request(url=releases_url, data=json.dumps(body))

	upload_url = response['upload_url']

	return upload_url[:upload_url.index('{?')]


def update_repo_variables_value(repository, name, value):
	update_url = GITHUB_UPDATE_REPO_VARIABLE.format(repository, name)
	update_data = {
		'name': name,
		'value': value
	}

	print(patch_github_request(url=update_url, data=json.dumps(update_data)))


def upload_file(url, file):
	mime_type = mimetypes.guess_type(file)[0]
	if mime_type is None:
		mime_type = "application/octet-stream"

	print('Uploading {0}'.format(ntpath.basename(file)))
	print('MimeType: {0}'.format(mime_type))

	with open(file, 'rb') as f_data:
		response = post_github_request(
			url=url,
			headers={CONTENT_TYPE: mime_type},
			params={'name': ntpath.basename(file)},
			files={'file': f_data},
			exit_on_failure=False
		)
		if response != '':
			print('File {0} Uploaded Successfully'.format(ntpath.basename(file)))

def set_github_output(key, value):
	github_output = getenv("GITHUB_OUTPUT")
	if github_output:
		try:
			with open(github_output, 'a') as file:
				file.write(f"{key}={value}\n")
		except IOError as e:
			raise Exception(f"failed to write to GITHUB_OUTPUT file: {e}")

	try:
		environ[f"GITHUB_OUTPUT_{key.upper()}"] = value
	except Exception as e:
		raise Exception(f"failed to set environment variable: {e}")

	print(f"Set GitHub output: {key}={value}")


if __name__ == '__main__':
	REPOSITORY = environ['REPOSITORY']

	if REPOSITORY is None:
		print('Repository is a required field')
		exit(1)

	print(get_commits_since_previous_release(REPOSITORY))
