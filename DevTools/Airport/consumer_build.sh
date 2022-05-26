#!/bin/bash

CONSUMER_BRANCH=$1
UPDATED_LIBS=$2
LIBS_UPDATED_VERSION=$3

echo "$CONSUMER_BRANCH: $LIBS_UPDATED_VERSION"

# edit build.gradle to add mavenLocal()
path_to_gradle="build.gradle"
repository_block="repositories {"
mavenLocal_block="mavenLocal()"

line_number=$(grep -n "$repository_block" "$path_to_gradle" | tail -n1 | cut -d: -f1)
echo $line_number

if [[ "$OSTYPE" == "darwin"* ]]; then
  sed -i '' "${line_number}a\\
        $mavenLocal_block\\
" "$path_to_gradle"
else
  sed -i "${line_number}a\\
        $mavenLocal_block\\
" "$path_to_gradle"
fi

# editing version names in build.gradle
for lib in "${UPDATED_LIBS[@]}"
do
  lib_version_block="$lib"

  if [[ "$OSTYPE" == "darwin"* ]]; then
    sed -i '' -e "s/.*$lib_version_block.*/\t$lib_version_block = '$LIBS_UPDATED_VERSION'/" "$path_to_gradle"
  else
    sed -i -e "s/.*$lib_version_block.*/\t$lib_version_block = '$LIBS_UPDATED_VERSION'/" "$path_to_gradle"
  fi
done