#!/bin/bash

# this scripts builds all the libraries together as a single build, hence Grand Build script

LIB_INFO=$1
LIBS_UPDATED_VERSION=$2
CONSUMER_BRANCH=$3

# add libs in the map in the format lib_map[RepoName]="$branch~versionKey"
# parsing lib_info json, jq -r '.keyName', keyName must exist in the PR template

# order of libs in the map is very important, must be added in ascending order of dependency
# for eg, sushi is independent from any other lib so it's on the top
# whereas chat is dependent on atomic, mqtt, location and network so it's last

declare -A lib_map # creating an associative array
lib_map[Sushi-Android]="${LIB_INFO | jq -r '.sushi'}~sushiVersion"
lib_map[android-image-loader]="${LIB_INFO | jq -r '.imageloader'}~imageLoaderVersion"
lib_map[android-auth-kit]="${LIB_INFO | jq -r '.auth'}~authKitVersion"
lib_map[Jumbo2-Android]="${LIB_INFO | jq -r '.jumbo'}~jumbo2Version"
lib_map[atomic-uikit-android]="${LIB_INFO | jq -r '.atomic'}~atomicUiKitVersion"
lib_map[network-kit-android]="${LIB_INFO | jq -r '.network'}~commonsKitVersion"
lib_map[locations-kit-android]="${LIB_INFO | jq -r '.location'}~locationKitVersion"
lib_map[mqtt-sdk-android]="${LIB_INFO | jq -r '.mqtt'}~mqttVersion"
lib_map[voip-sdk-android]="${LIB_INFO | jq -r '.voip'}~sonicVersion"
lib_map[android-zeus]="${LIB_INFO | jq -r '.zeus'}~zeusVersion"
lib_map[AndroidPaymentsSDK]="${LIB_INFO | jq -r '.payments'}~paymentSDK"
lib_map[chat-sdk-android]="${LIB_INFO | jq -r '.chat'}~chatSdkVersion"

updated_libs=()

for lib_name in "${!lib_map[@]}"
do
  branch=${lib_map[$lib_name]##~*}
  echo "BRANCH NAME - $branch"

  # jq returns null if a key in not present in JSON
  if [ "${branch}" != "null" ]; then
    # the array will be used to update the version in build.gradle of consumer
    echo "BRANCH PRESENT - $branch"
    updated_libs+=${lib_map[$lib_name]#*~}
    generateAar $lib_name $branch
  fi
done

pwd
bash $GITHUB_WORKSPACE/DevTools/Airport/consumer_build.sh "$CONSUMER_BRANCH" "$updated_libs" "$LIBS_UPDATED_VERSION"

# publishes all the libraries locally and updates their version name
function generateAar(lib, branch) {
  link="http://github.com/Zomato/$lib"

  git clone $link
  pwd
  cd $lib
  pwd

  source version.properties
  VERSION_CODE_VALUE=$VERSION_CODE

  git fetch origin $branch
  git checkout $branch

  # updating version of all the libs to LIBS_UPDATED_VERSION
  cat > version.properties <<EOF
VERSION_CODE=$VERSION_CODE_VALUE
VERSION_NAME=$LIBS_UPDATED_VERSION
EOF

  bash localPublish.sh
  cd ..
}