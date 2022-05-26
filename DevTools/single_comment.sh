GITHUB_TOKEN=$1
ISSUE_NUMBER=$2
COMMENT=$3
# This needs to be a part of the comment to uniquely identify what it is about and
# delete any previous same-type of comment if made by a bot
# For e.g. we keep deleting the older pr validation and hms-conflict comments
COMMENT_HASH=$4

comment_list=$(curl \
  -X GET \
  "https://api.github.com/repos/Zomato/Android/issues/$ISSUE_NUMBER/comments" \
  -H "Content-Type: application/json" \
  -H "Authorization: token $GITHUB_TOKEN")

# This block is ran to find older comments by a bot containing this comment_hash so we can delete them
# so that the PR comments are lean and clean.
# -----------------------------------------------------------------------------------------------------
# Learn about jq from here: https://www.baeldung.com/linux/jq-command-json
# jq command (Command to transform json data) and further logic explained
# -----------------------------------------------------------------------------------------------------
# 1. for the whole json in comment_list run this jq command
# 2. find the array using .[]
# 3. For each json element in array, select it's body only if it passes the test block
# 4. Test block checks for a regex that says:
#     Start with anything .* followed by comment_hash and ended by anything .*
#     That means that the comment must have comment_hash somewhere inside it
jq -c '.[] | select(.body|test(".*'"$COMMENT_HASH"'.*"))' <<<$comment_list | while read i; do
  # 5. For each such element's body, we extract the user_id
  userid=$(jq -r '.user.id' <<<$i)
  # 6. We only delete the comments made by certain bots
  # First user id is travis bot and second is github-actions[bot]
  if [[ $userid = "28433059" || $userid = "41898282" ]]; then
    # 6. We now extract the comment id
    id=$(jq -r '.id' <<<$i)
    # 7. We delete the old comment
    curl \
      -X DELETE \
      "https://api.github.com/repos/Zomato/Android/issues/comments/$id" \
      -H "Content-Type: application/json" \
      -H "Authorization: token $GITHUB_TOKEN"
  fi
done

curl \
  -X POST \
  "https://api.github.com/repos/Zomato/Android/issues/$ISSUE_NUMBER/comments" \
  -H "Content-Type: application/json" \
  -H "Authorization: token $GITHUB_TOKEN" \
  --data '{ "body": "'"$COMMENT"'" }'
