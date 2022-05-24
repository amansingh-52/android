# COMMENT_HASH should be a match value in the "end of string". for example on how to use, see, compare_apk_size.sh
GITHUB_TOKEN=$1
ISSUE_NUMBER=$2
COMMENT=$3
COMMENT_HASH=$4

comment_list=$(curl \
  -X GET \
  "https://api.github.com/repos/grofers/Android/issues/$ISSUE_NUMBER/comments" \
  -H "Content-Type: application/json" \
  -H "Authorization: token $GITHUB_TOKEN")
jq -c '.[] | select(.body|test(".*'"$COMMENT_HASH"'$"))' <<< $comment_list | while read i; do
  userid=$(jq -r '.user.id' <<< $i)
done

curl \
  -X POST \
  "https://api.github.com/repos/grofers/Android/issues/$ISSUE_NUMBER/comments" \
  -H "Content-Type: application/json" \
  -H "Authorization: token $GITHUB_TOKEN" \
  --data '{ "body": "'"$COMMENT"'" }'
