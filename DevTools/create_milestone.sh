#!/bin/bash

set -eou pipefail

INPUT_TITLE=$1
INPUT_DESCRIPTION=$2

if [ $(echo ${GITHUB_REPOSITORY} | wc -c) -eq 1 ] ; then
  echo -e "\033[31mRepository cannot be empty\033[0m"
  exit 1
fi

if [ $(echo ${INPUT_TITLE} | wc -c) -eq 1 ] ; then
  echo -e "\033[31mMilestone title cannot be empty\033[0m"
  exit 1
fi

if [ $(echo ${INPUT_DESCRIPTION} | wc -c) -gt 1 ] ; then
  jq -nc \
  --arg title "${INPUT_TITLE}" \
  --arg description "${INPUT_DESCRIPTION}" \
  '{
    "title": $title,
    "state": "open",
    "description": $description
  }' \
  > payload.json
else
  jq -nc \
  --arg title "${INPUT_TITLE}" \
  '{
    "title": $title,
    "state": "open"
  }' \
  > payload.json
fi

curl --request POST \
  --url https://api.github.com/repos/${GITHUB_REPOSITORY}/milestones \
  --header "Authorization: Bearer ${GITHUB_TOKEN}" \
  --header 'Content-Type: application/json' \
  --data "$(cat payload.json)" \
  -o response.json \
  -s

sleep 3

printf "::set-output name=number::%s" $(cat response.json | jq .number)