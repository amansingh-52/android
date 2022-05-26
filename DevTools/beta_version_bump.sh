VERSION_PROPERTIES_PATH=$1
DEFAULT_BRANCH="development"
COMMIT_BRANCH="beta"

git config user.name ${GITHUB_ACTOR}
git config user.email ${GITHUB_ACTOR}@zomato.com

# get the tag of last release
git fetch

# Get upcoming beta tag
chmod +x $GITHUB_WORKSPACE/DevTools/get-upcoming-beta-tag.sh
git_upcoming_tag=$($GITHUB_WORKSPACE/DevTools/get-upcoming-beta-tag.sh)
echo "upcoming tag: $git_upcoming_tag"

# Create the upcoming beta branch
git checkout $DEFAULT_BRANCH
git pull origin $DEFAULT_BRANCH
git checkout -b $COMMIT_BRANCH/$git_upcoming_tag
git reset --hard origin/$DEFAULT_BRANCH

# Get the list of prs
chmod +x $GITHUB_WORKSPACE/DevTools/get-pr-list.sh
pr_list=($($GITHUB_WORKSPACE/DevTools/get-pr-list.sh $DEFAULT_BRANCH $git_upcoming_tag Beta))
echo "${pr_list[@]}"

# merge the prs
for each in "${pr_list[@]}"
	do
	   git merge "origin/$each" --no-ff --no-edit --allow-unrelated-histories
	done

VERSION_CODE_VAR="VERSION_CODE"
VERSION_NAME_VAR="VERSION_NAME"
NETWORK_VERSION_CODE_VAR="NETWORK_VERSION_CODE"
BETA_NETWORK_VERSION_CODE_VAR="BETA_NETWORK_VERSION_CODE"

#Remove 'v' character in tag
VERSION_NAME_VALUE=${git_upcoming_tag#"v"}

# Get version code from VERSION_NAME
base_version_code='1710000000'
version_code_addition="${VERSION_NAME_VALUE//./}"
VERSION_CODE_VALUE=`expr $base_version_code + $version_code_addition`
NETWORK_VERSION_CODE_VALUE=${VERSION_CODE_VALUE:6:3}

# Print version properties
echo "Printing version.properties"
echo "VERSION_CODE: $VERSION_CODE_VALUE"
echo "VERSION_NAME: $VERSION_NAME_VALUE"
echo "NETWORK_VERSION_CODE: $NETWORK_VERSION_CODE_VALUE"

source $VERSION_PROPERTIES_PATH
BETA_NETWORK_VERSION_CODE_VALUE=`expr $BETA_NETWORK_VERSION_CODE \+ 1`
echo "BETA_NETWORK_VERSION_CODE: $BETA_NETWORK_VERSION_CODE_VALUE"

# Update version.properties

# Write to file
cat > $VERSION_PROPERTIES_PATH <<EOF
$VERSION_CODE_VAR=$VERSION_CODE_VALUE
$VERSION_NAME_VAR=$VERSION_NAME_VALUE
$NETWORK_VERSION_CODE_VAR=$NETWORK_VERSION_CODE_VALUE
$BETA_NETWORK_VERSION_CODE_VAR=$BETA_NETWORK_VERSION_CODE_VALUE
EOF

# # upgrade version
git add $VERSION_PROPERTIES_PATH
git commit -m "Going live | $VERSION_NAME_VALUE"

# # Commit and push
git push origin $COMMIT_BRANCH/$git_upcoming_tag --force
