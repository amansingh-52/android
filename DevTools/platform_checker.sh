#!/bin/bash

# checks if the changed files are platform only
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

platform_file_count=0
# handling shell scripts, workflows, python script, markdown files, disabled yaml files
platform_only_files=(sh yml py md disabled)

for FILE in "${FILES_ARRAY[@]}"
do
  extension=$(echo $FILE | sed 's/^.*\.//')
  if printf '%s\n' "${platform_only_files[@]}" | grep -Fxq $extension; then
    platform_file_count=$((platform_file_count + 1))
  fi
done

# total changed file count == platform file count
if [ ${#FILES_ARRAY[@]} == $platform_file_count ]; then
  echo true
else
  echo false
fi
