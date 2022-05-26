GITHUB_TOKEN=$1
ISSUE_NUMBER=$2
URL_file=$3
NUM_PAGES=`gh api $URL_file --include | grep '^Link:' | sed -e 's/^Link:.*page=//g' -e 's/>.*$//g'`

if [ -z "$NUM_PAGES" ]; then
    FILES=`gh api $URL_file | jq -r '.[] | .filename'`
else
  for page_num in `seq 1 $NUM_PAGES`; do
    FILES="$FILES 
    `gh api $URL_file?page=$page_num | jq -r '.[] | .filename'`"
  done
fi

FILES=`echo $FILES | tr -d '\r'`
COMMENT=""
FILES_ARRAY=($FILES)
COMMENT_NO_ISSUES="No HMS/GMS conflicts"
COMMENT_ISSUES="Conflict: No corresponding changes found in other flavors for the following files \n"
conflicts=false
for i in "${FILES_ARRAY[@]}"
do
  if [[ $i == *"src/gms"* ]]; then
      j=$(echo $i | sed "s/src\/gms/src\/hms/")
      if [[ $FILES != *"$j"* ]]; then
      COMMENT_ISSUES="$COMMENT_ISSUES $i \n"
      conflicts=true
    fi
  fi
  if [[ $i == *"src/hms"* ]]; then
      j=$(echo $i | sed "s/src\/hms/src\/gms/")
      if [[ $FILES != *"$j"* ]]; then
        conflicts=true
      COMMENT_ISSUES="$COMMENT_ISSUES $i \n"
    fi
  fi
done
if $conflicts; 
then
  COMMENT="$COMMENT_ISSUES :muscle:"
else
  COMMENT="$COMMENT_NO_ISSUES :muscle:"
fi
chmod +x $(dirname "$0")/single_comment.sh
$(dirname "$0")/single_comment.sh $GITHUB_TOKEN $ISSUE_NUMBER "$COMMENT" ":muscle:"