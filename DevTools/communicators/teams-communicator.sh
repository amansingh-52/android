group_id=$1
tenant_id=$2
webhook_id=$3
owner_id=$4
message=$5

url=https://zomato.webhook.office.com/webhookb2/$group_id@$tenant_id/IncomingWebhook/$webhook_id/$owner_id

curl -H 'Content-Type: application/json' \
      -d "$message" \
      "$url"