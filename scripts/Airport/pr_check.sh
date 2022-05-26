#!/bin/bash

PR_NUMBER=$1
GITHUB_TOKEN=$2

pip install requests

result=$(python scripts/Airport/pr_checker.py "$PR_NUMBER" "$GITHUB_REPOSITORY" "$GITHUB_TOKEN")
echo "$result"

if [[ $result = "Error"* ]]
then
  comment="Airport upload failed! $result"
  bash scripts/single_comment.sh $GITHUB_TOKEN "$PR_NUMBER" "$comment" "airport"
  exit 1
fi

app_name=$(echo $result | awk -F '`' '{print $1}')
echo $app_name
echo "::set-output name=app_name::${app_name}"
