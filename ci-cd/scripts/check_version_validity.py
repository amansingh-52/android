from os import environ
from gradle_utils import get_current_minor_version, get_current_version_name
from constants import RELEASE_TRACK_BETA, RELEASE_TRACK_PROD


def is_release_valid(release_track, minor_version):
	if release_track == RELEASE_TRACK_BETA and minor_version % 2 == 0:
		return True
	elif release_track == RELEASE_TRACK_PROD and minor_version % 2 == 1:
		return True
	else:
		return False


if __name__ == '__main__':
	RELEASE_TRACK = environ['RELEASE_TRACK']

	if RELEASE_TRACK is None:
		print('Release Track is a required field')
		exit(1)

	if is_release_valid(RELEASE_TRACK, get_current_minor_version()):
		print(
			'Current Version {0} is valid for {1} Track.'
			.format(get_current_version_name(), RELEASE_TRACK.capitalize())
		)
	else:
		print(
			'Current Version: {0} is invalid for {1} Track. '
			'Always remember, PROD is ODD (minor version) which implies BETA is EVEN.'
			.format(get_current_version_name(), RELEASE_TRACK.capitalize())
		)
		exit(1)
