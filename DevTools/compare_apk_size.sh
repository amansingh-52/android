new_size=$(stat -c%s ${NEW_APK})
prev_size=$(stat -c%s ${OLD_APK})

diff=`expr $new_size - $prev_size`
if [ $diff -gt 0 ]; then
  comment=":worried: Increase in apk size ($diff bytes)."
elif [ $diff -lt 0 ]; then
  comment=":satisfied: Decrease in apk size ($diff bytes)."
else
  comment=":confused: No change in apk size ($diff bytes)."
fi
chmod +x $(dirname "$0")/single_comment.sh
$(dirname "$0")/single_comment.sh ${GITHUB_TOKEN} ${PULL_REQUEST_NUMBER} "$comment" "bytes\\\)."
