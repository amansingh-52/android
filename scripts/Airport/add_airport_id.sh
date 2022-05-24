#!/bin/bash

BRANCH=$1
APP_ID=$2
APP_NAME=$3

git config user.name ${GITHUB_ACTOR}
git config user.email ${GITHUB_ACTOR}@blinkit.com

git fetch origin $BRANCH
git checkout $BRANCH

path_to_app_name=blinkit/src/main/res/values/strings.xml
path_to_manifest=blinkit/src/main/AndroidManifest.xml

current_name="Blinkit"
new_name="Blinkit - $APP_NAME"

allow_backup_name="android:allowBackup"
bucket_name_text="android:backupAgent=\"$APP_ID\""
allow_backup_name_line=$(awk "/$allow_backup_name/ {print NR}" $path_to_manifest | head -n 1)
echo "Last occurrence at $allow_backup_name_line"

if [[ "$OSTYPE" == "darwin"* ]]; then
  sed -i '' -e "s/$current_name/$new_name/" "$path_to_app_name"
  sed -i '' -e "${allow_backup_name_line}i\\
        $bucket_name_text
        " "$path_to_manifest"
else
  sed -i -e "s/$current_name/$new_name/" "$path_to_app_name"
  sed -i -e "${allow_backup_name_line}i\\
        $bucket_name_text
        " "$path_to_manifest"
fi