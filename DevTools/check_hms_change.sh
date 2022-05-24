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
hms_changed=false
for i in "${FILES_ARRAY[@]}"
do
  if [[ $i == *"src/hms"* ]]; then
      hms_changed=true
  fi
done
if $hms_changed; 
then
  exit 0 #return true/false values are inverted
else
  exit 1
fi
