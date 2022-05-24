#!/bin/bash

BRANCH=$1
APP_ID=$2
APP_NAME=$3

git config user.name ${GITHUB_ACTOR}
git config user.email ${GITHUB_ACTOR}@zomato.com

path_to_app_name=$GITHUB_WORKSPACE/android_gradle/zomato/src/internal/res/values/strings.xml
BUILD_GRADLE_PATH=$GITHUB_WORKSPACE/android_gradle/zomato/build.gradle

current_name='Zomato (internal)'
new_name="Zomato - $APP_NAME"

INTERNAL_VERSION_NAME_VAR="internalVersionName"
INTERNAL_VERSION_NAME_VALUE="            def ${INTERNAL_VERSION_NAME_VAR} = \"${APP_ID}\""

# last occurrence of current version i.e. internal version
internalVersionNameLine=$(awk "/$INTERNAL_VERSION_NAME_VAR/ {print NR}" $BUILD_GRADLE_PATH | head -n 1)
echo "Last occurrence at $internalVersionNameLine"

if [[ "$OSTYPE" == "darwin"* ]]; then
  sed -i '' -e "s/$current_name/$new_name/" "$path_to_app_name"
  sed -i '' -e "${internalVersionNameLine}s/.*${INTERNAL_VERSION_NAME_VAR}.*/${INTERNAL_VERSION_NAME_VALUE}/" "$BUILD_GRADLE_PATH"
else
  sed -i -e "s/$current_name/$new_name/" "$path_to_app_name"
  sed -i -e "${internalVersionNameLine}s/.*${INTERNAL_VERSION_NAME_VAR}.*/${INTERNAL_VERSION_NAME_VALUE}/" "$BUILD_GRADLE_PATH"
fi
