#!/bin/bash

set -e

FIRESTORE_CREDS=$1
FCM_TOKEN=$2
IS_RECURRING_BUILD=$3
APP_LINK=$4
APP_ID=$5
IS_RELEASE=$6

pip install google-cloud-firestore
pip install firebase-admin
pip install pyfcm
pip install requests
chmod +x $GITHUB_WORKSPACE/DevTools/Airport/upload_appdata.py

if [[ $IS_RECURRING_BUILD = "false" ]]
then
  PR_NUMBER=$7
  GITHUB_TOKEN=$8
  result=$(python $GITHUB_WORKSPACE/DevTools/Airport/upload_appdata.py "$FIRESTORE_CREDS" "$FCM_TOKEN" "$IS_RECURRING_BUILD" "$APP_LINK" "$APP_ID" "$IS_RELEASE" "$PR_NUMBER" "$GITHUB_REPOSITORY" "$GITHUB_TOKEN")
else
  BUILD_NAME=$7
  CHANGELOGS=$8
  result=$(python $GITHUB_WORKSPACE/DevTools/Airport/upload_appdata.py "$FIRESTORE_CREDS" "$FCM_TOKEN" "$IS_RECURRING_BUILD" "$APP_LINK" "$APP_ID" "$IS_RELEASE" "$BUILD_NAME" "$CHANGELOGS")
fi

echo $result

if [[ $result = "Error"* ]]
then
  comment="Airport upload failed! Check logs for more detail."
else
  comment="Your app has been uploaded to Airport! 🚀"
fi

echo $comment
echo "::set-output name=comment::${comment}"