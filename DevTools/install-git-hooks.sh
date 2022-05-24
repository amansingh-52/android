#!/bin/sh

REPO_ROOT_DIR="$(git rev-parse --show-toplevel)"

# make .git/hooks folder if doesn't exist already
mkdir -p "${REPO_ROOT_DIR}/.git/hooks"
# remove pre-commit
rm -f "${REPO_ROOT_DIR}/.git/hooks/pre-push"
# copy git hooks into .git/hooks
cp -R "${REPO_ROOT_DIR}/DevTools/git-hooks/." "${REPO_ROOT_DIR}/.git/hooks"
# remove extension for .sh files
for i in "${REPO_ROOT_DIR}"/.git/hooks/*.sh; do mv -f "$i" "${i%.sh}"; done
# make git hooks executable
chmod -R +x $(echo "${REPO_ROOT_DIR}/.git/hooks")