#!/bin/sh

REPO_ROOT_DIR="$(git rev-parse --show-toplevel)"

# only run if there are staged .java or .kt files
files=$((git diff --name-only --staged --diff-filter=ACMR | grep -Ei '.*(\.java|\.kt)') || true)
if [ ! -z "${files}" ]; then
	echo "Running static analysis..."

	cd ${REPO_ROOT_DIR}/android_gradle/
	./gradlew spotlessApply

	result=$?

	cd -

	# re-add the files (in case spotless made any modifications)
	echo "$files" | xargs git add

	if [ "$result" = 0 ] ; then
		echo "Static analysis found no problems."
		exit 0
	else
		echo 1>&2 "Static analysis found violations that cannot be fixed automatically."
		exit 1
	fi
fi
