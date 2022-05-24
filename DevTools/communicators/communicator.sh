type=$1

if [ "$type" == "teams" ];
then
  # for teams, must use get-message-json.py to get the message format
  TEAMS_GROUP_ID=$2
  TEAMS_TENANT_ID=$3
  TEAMS_WEBHOOK_ID=$4
  TEAMS_OWNER_ID=$5
  message=$6

  bash $GITHUB_WORKSPACE/DevTools/communicators/teams-communicator.sh "$TEAMS_GROUP_ID" "$TEAMS_TENANT_ID" "$TEAMS_WEBHOOK_ID" "$TEAMS_OWNER_ID" "$message"

elif [ "$type" == "slack" ];
then
  # for slack, use get-slack-message.py to get the message format
  SLACK_CHANNEL_ID=$2
  SLACK_ACCESS_TOKEN=$3
  SLACK_WORKSPACE_ID=$4
  message=$5

  bash $GITHUB_WORKSPACE/DevTools/communicators/slack-communicator.sh "$SLACK_CHANNEL_ID" "$SLACK_ACCESS_TOKEN" "$SLACK_WORKSPACE_ID" "$message"

else
  # for ding
  DING_ACCESS_TOKEN=$2
  message=$3

  bash $GITHUB_WORKSPACE/DevTools/communicators/ding-communicator.sh "$DING_ACCESS_TOKEN" "$message"
fi