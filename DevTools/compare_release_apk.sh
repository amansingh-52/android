last_release=$(curl \
  -X GET \
  "https://api.github.com/repos/${GITHUB_REPOSITORY}/releases/latest" \
  -H "Authorization: token ${GITHUB_TOKEN}" \
  -H "Content-Type: application/json")
old_size=$(jq -r '.assets[] | select(.name|test(".apk")) | .size' <<< $last_release)
new_size=$(stat -c%s ${APK_FILE})

{
  value=`expr $new_size - $old_size`
} || {
  value=0
}

echo $value