# DESCRIPTION
# Increases the versions across the repository to mark a new production release
# 1. Upgrades the version.properties file
# 2. Reflects the same versions for internal flavors by modifying build.gradle of zomato module

# INPUTS
VERSION_PROPERTIES_PATH=$1
# build.gradle of the zomato module
BUILD_GRADLE_PATH=$2

# Variables
DEFAULT_BRANCH="development"
COMMIT_BRANCH="release"

# Variable names we update in version.properties
VERSION_CODE_VAR="VERSION_CODE"
VERSION_NAME_VAR="VERSION_NAME"
NETWORK_VERSION_CODE_VAR="NETWORK_VERSION_CODE"
BETA_NETWORK_VERSION_CODE_VAR="BETA_NETWORK_VERSION_CODE"

# Variable names we update in build.gradle of zomato module
INTERNAL_VERSION_CODE_VAR="internalVersionCode"
INTERNAL_VERSION_NAME_VAR="internalVersionName"
INTERNAL_NETWORK_VERSION_CODE_VAR="internalNetworkVersionCode"
INTERNAL_BETA_NETWORK_VERSION_CODE_VAR="internalBetaVersionCode"

# STEP: Setting up git
git config user.name ${GITHUB_ACTOR}
git config user.email ${GITHUB_ACTOR}@zomato.com

# STEP: Get the latest tag of last release
git fetch
git_latest_tag=$(git describe --tags `git rev-list --tags --max-count=1`)

echo "Latest tag: $git_latest_tag"

# STEP: Find the tag for upcoming release
#       If latest tag is beta tag, remove the last 2 digits
number_of_dots=$(echo $git_latest_tag | grep -o "\." | wc -l)
if [ $number_of_dots == '3' ] ; then
  git_latest_tag=${git_latest_tag:0:7}
fi

git_upcoming_tag="$(echo $git_latest_tag | awk -F. -v OFS=. 'NF==1{print ++$NF}; NF>1{if(length($NF+1)>length($NF))$(NF-1)++; $NF=sprintf("%0*d", length($NF), ($NF+1)%(10^length($NF))); print}')"
echo "Upcoming tag: $git_upcoming_tag"

# STEP: Checkout the release branch for upcoming tag
git checkout $DEFAULT_BRANCH
git checkout -b $COMMIT_BRANCH/$git_upcoming_tag
git reset --hard origin/$DEFAULT_BRANCH

# STEP: Update the version.properties
# Remove 'v' character in tag
VERSION_NAME_VALUE=${git_upcoming_tag#"v"}
base_version_code='1710000000'
version_code_addition="${VERSION_NAME_VALUE//./}"
VERSION_CODE_VALUE=`expr $base_version_code + $version_code_addition \* 10`
NETWORK_VERSION_CODE_VALUE=${VERSION_CODE_VALUE:6:3}

source $VERSION_PROPERTIES_PATH
echo "\nPrinting version.properties"
echo "VERSION_CODE: $VERSION_CODE_VALUE"
echo "VERSION_NAME: $VERSION_NAME_VALUE"
echo "NETWORK_VERSION_CODE: $NETWORK_VERSION_CODE_VALUE"
echo "BETA_NETWORK_VERSION_CODE: $BETA_NETWORK_VERSION_CODE"

# Over-write the file
cat >$VERSION_PROPERTIES_PATH <<EOF
$VERSION_CODE_VAR=$VERSION_CODE_VALUE
$VERSION_NAME_VAR=$VERSION_NAME_VALUE
$NETWORK_VERSION_CODE_VAR=$NETWORK_VERSION_CODE_VALUE
$BETA_NETWORK_VERSION_CODE_VAR=$BETA_NETWORK_VERSION_CODE
EOF

# STEP: Update the build.gradle file

# Find the line numbers to update in the file
internalVersionCodeLine=$(awk "/$INTERNAL_VERSION_CODE_VAR/ {print NR}" $BUILD_GRADLE_PATH | head -n 1)
internalVersionNameLine=$(awk "/$INTERNAL_VERSION_NAME_VAR/ {print NR}" $BUILD_GRADLE_PATH | head -n 1)
internalNetworkVersionCodeLine=$(awk "/$INTERNAL_NETWORK_VERSION_CODE_VAR/ {print NR}" $BUILD_GRADLE_PATH | head -n 1)
internalBetaNetworkVersionCodeLine=$(awk "/$INTERNAL_BETA_NETWORK_VERSION_CODE_VAR/ {print NR}" $BUILD_GRADLE_PATH | head -n 1)

# Make the new values that will replace old values
INTERNAL_VERSION_CODE_VALUE="            def ${INTERNAL_VERSION_CODE_VAR} = ${VERSION_CODE_VALUE}"
INTERNAL_VERSION_NAME_VALUE="            def ${INTERNAL_VERSION_NAME_VAR} = \"${VERSION_NAME_VALUE}\""
INTERNAL_NETWORK_VERSION_CODE_VALUE="            def ${INTERNAL_NETWORK_VERSION_CODE_VAR} = ${NETWORK_VERSION_CODE_VALUE}"
INTERNAL_BETA_NETWORK_VERSION_CODE_VALUE="            def ${INTERNAL_BETA_NETWORK_VERSION_CODE_VAR} = ${BETA_NETWORK_VERSION_CODE}"

echo "\nPrinting build.gradle variables"
echo "INTERNAL VERSION CODE line: $internalVersionCodeLine"
echo "INTERNAL VERSION NAME line: $internalVersionNameLine"
echo "INTERNAL NETWORK VERSION CODE line: $internalNetworkVersionCodeLine"
echo "INTERNAL VERSION CODE: ${INTERNAL_VERSION_CODE_VALUE}"
echo "INTERNAL VERSION NAME: ${INTERNAL_VERSION_NAME_VALUE}"
echo "INTERNAL NETWORK VERSION CODE: ${INTERNAL_NETWORK_VERSION_CODE_VALUE}"

# Replace the old lines
if [[ "$OSTYPE" == "darwin"* ]]; then
  sed -i '' -e "${internalVersionCodeLine}s/.*${INTERNAL_VERSION_CODE_VAR}.*/${INTERNAL_VERSION_CODE_VALUE}/" "$BUILD_GRADLE_PATH"
  sed -i '' -e "${internalVersionNameLine}s/.*${INTERNAL_VERSION_NAME_VAR}.*/${INTERNAL_VERSION_NAME_VALUE}/" "$BUILD_GRADLE_PATH"
  sed -i '' -e "${internalNetworkVersionCodeLine}s/.*${INTERNAL_NETWORK_VERSION_CODE_VAR}.*/${INTERNAL_NETWORK_VERSION_CODE_VALUE}/" "$BUILD_GRADLE_PATH"
  sed -i '' -e "${internalBetaNetworkVersionCodeLine}s/.*${INTERNAL_BETA_NETWORK_VERSION_CODE_VAR}.*/${INTERNAL_BETA_NETWORK_VERSION_CODE_VALUE}/" "$BUILD_GRADLE_PATH"
else
  sed -i -e "${internalVersionCodeLine}s/.*${INTERNAL_VERSION_CODE_VAR}.*/${INTERNAL_VERSION_CODE_VALUE}/" "$BUILD_GRADLE_PATH"
  sed -i -e "${internalVersionNameLine}s/.*${INTERNAL_VERSION_NAME_VAR}.*/${INTERNAL_VERSION_NAME_VALUE}/" "$BUILD_GRADLE_PATH"
  sed -i -e "${internalNetworkVersionCodeLine}s/.*${INTERNAL_NETWORK_VERSION_CODE_VAR}.*/${INTERNAL_NETWORK_VERSION_CODE_VALUE}/" "$BUILD_GRADLE_PATH"
  sed -i -e "${internalBetaNetworkVersionCodeLine}s/.*${INTERNAL_BETA_NETWORK_VERSION_CODE_VAR}.*/${INTERNAL_BETA_NETWORK_VERSION_CODE_VALUE}/" "$BUILD_GRADLE_PATH"
fi

# STEP: Commit the changed files and push
git add $VERSION_PROPERTIES_PATH
git add $BUILD_GRADLE_PATH
git commit -m "Going live | $VERSION_NAME_VALUE"
git push origin release/$git_upcoming_tag --force