#!/bin/bash

initialRolloutPercentage=$1
releaseEndDuration=$2 # in days
initialDelay=$3 # in days
FILE_PATH=$4

pip install requests
result=$(python $GITHUB_WORKSPACE/DevTools/release-bot/huawei_app_upload.py $HUAWEI_CLIENT_ID $HUAWEI_CLIENT_SECRET $HUAWEI_APP_ID $FILE_PATH $VERSION_NAME $initialRolloutPercentage $releaseEndDuration $initialDelay)

communication_platform="slack"
payload_type="normal"
chmod +x $GITHUB_WORKSPACE/DevTools/communicators/get-slack-message.py

if [[ $result = "Error"* ]]
then
  echo "Upload failed: $result"
  message="App updated failed for Huawei Store - v$VERSION_NAME\nPlease do it manually, Sorry :'("
  payload=`python $GITHUB_WORKSPACE/DevTools/communicators/get-slack-message.py "$payload_type" "$message"`
  bash DevTools/communicators/communicator.sh "$communication_platform" ${{ env.DROID_CONSUMER_ID }} ${{ env.DROID_CONSUMER_TOKEN }} ${{ env.WORKSPACE_ID }} "$payload"
  exit 1
else
  message="App updated for Huawei Store - v$VERSION_NAME\nCurrently rolled out for $initialRolloutPercentage% users"
  payload=`python $GITHUB_WORKSPACE/DevTools/communicators/get-slack-message.py "$payload_type" "$message"`
  bash DevTools/communicators/communicator.sh "$communication_platform" ${{ env.DROID_CONSUMER_ID }} ${{ env.DROID_CONSUMER_TOKEN }} ${{ env.WORKSPACE_ID }} "$payload"
fi