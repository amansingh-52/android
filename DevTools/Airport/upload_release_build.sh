#!/bin/bash

FIRESTORE_CREDS=$1
FCM_TOKEN=$2
IS_BETA=$3
CHANGELOGS=$4

source version.properites
VERSION_NAME=$(echo $VERSION_NAME)

IS_RECURRING_BUILD="true"
IS_RELEASE="true"

if [[ $IS_BETA = "true" ]]; then
  APP_ID="beta-$VERSION_NAME"
  BUILD_NAME="Beta $VERSION_NAME"
  APP_LINK="http://zoma.to/consumerbeta/$VERSION_NAME"
else
  APP_ID="release-$VERSION_NAME"
  BUILD_NAME="Release $VERSION_NAME"
  APP_LINK="http://zoma.to/consumerprod/$VERSION_NAME"
fi

pip install google-cloud-firestore
pip install firebase-admin
pip install pyfcm
pip install requests
chmod +x $GITHUB_WORKSPACE/DevTools/Airport/upload_appdata.py

result=$(python $GITHUB_WORKSPACE/DevTools/Airport/upload_appdata.py "$FIRESTORE_CREDS" "$FCM_TOKEN" "$IS_RECURRING_BUILD" "$APP_LINK" "$APP_ID" "$IS_RELEASE" "$BUILD_NAME" "$CHANGELOGS")

echo $result

if [[ $result = "Error"* ]]
then
  comment="Airport upload failed! Check logs for more detail."
else
  comment="Your app has been uploaded to Airport! 🚀"
fi

echo $comment