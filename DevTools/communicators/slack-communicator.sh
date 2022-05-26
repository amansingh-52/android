channelId=$1
accessToken=$2
workspaceId=$3
# Replaced double quotes with single quotes to remove reading issues
message=$4

url=https://hooks.slack.com/services/$workspaceId/$channelId/$accessToken

# Send update to Consumer Android
curl -X POST \
  "$url" \
  -H 'cache-control: no-cache' \
  -H 'content-type: application/json' \
  --data "$message"