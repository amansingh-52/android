URL_file=$1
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
FILES_ARRAY=($FILES)
change_in_snippets=false
for i in "${FILES_ARRAY[@]}"
do
  if [[ ($i == *"lib/organisms/snippets"*) || ($i == *"utils/rv/viewrenderer"*) || ($i == *"androiduikit/lib/src/main/res/layout"*)]]; then
      change_in_snippets=true
  fi
done
echo $change_in_snippets