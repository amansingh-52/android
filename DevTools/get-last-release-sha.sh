curl_result=$(curl \
  -X GET \
  "https://api.github.com/repos/Zomato/Android/releases" \
  -H "Content-Type: application/json" \
  -H "Authorization: token $GITHUB_TOKEN")
jq -c '.[] | select(.name|test("Release.*$"))' <<< $curl_result | while read i; do
  tag_name=$(jq -r '.tag_name' <<< $i)
  git fetch --all --tags &> /dev/null
  git checkout tags/$tag_name &> /dev/null
  git rev-parse --verify HEAD
  break
done