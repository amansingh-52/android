accesstoken=$1
message="$2"
url=https://oapi.dingtalk.com/robot/send?access_token=$accesstoken
curl -X POST \
  $url \
  -H 'cache-control: no-cache' \
  -H 'content-type: application/json' \
  -d '{
    "msgtype" : "text" ,
    "text" : {
        "content" : "'"$message"'"
    }
}'