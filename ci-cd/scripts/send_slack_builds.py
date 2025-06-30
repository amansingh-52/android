from os import environ

from constants import ANDROID_RELEASE_CHANNEL_ID, SLACK_FILE_PATH_GLOBS
from slack_changelog_utils import upload_files

if __name__ == '__main__':
	THREAD_ID = environ['THREAD_ID']
	upload_files(SLACK_FILE_PATH_GLOBS, ANDROID_RELEASE_CHANNEL_ID, THREAD_ID)
