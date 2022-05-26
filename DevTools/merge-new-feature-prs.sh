VERSION_PROPERTIES_PATH=$1
DEFAULT_BRANCH="development"
COMMIT_BRANCH="newfeatures"

git config user.name ${GITHUB_ACTOR}
git config user.email ${GITHUB_ACTOR}@zomato.com

# get the tag of last release
git fetch

# Create the temporary feature branch
git checkout $DEFAULT_BRANCH
git pull origin $DEFAULT_BRANCH
git checkout -b $COMMIT_BRANCH
git reset --hard origin/$DEFAULT_BRANCH

# Get the list of prs
chmod +x $GITHUB_WORKSPACE/DevTools/get-pr-list.sh
pr_list=($($GITHUB_WORKSPACE/DevTools/get-pr-list.sh $DEFAULT_BRANCH "" Daily-Update))
echo "${pr_list[@]}"

if [[ ${#pr_list} -eq 0 ]]; then
  echo "No PRs to merge. Exiting Workflow."
  echo "SHOULD_RUN_STEPS=false" >> $GITHUB_ENV
  exit 0
fi

# merge the prs
for each in "${pr_list[@]}"
	do
	   merge_result=$(git merge "origin/$each" --no-ff --no-edit --allow-unrelated-histories)
	   echo $merge_result
	   if [[ $merge_result = *"CONFLICT"* ]]; then
	   	git add .
	   	git commit -F- <<EOF
Conflicts appeared (while merging branch - origin/$each). Please resolve them manually first:

Merge Log->

$merge_result
EOF
	   	has_conflicts=1
	   fi
	done

VERSION_CODE_VAR="VERSION_CODE"
VERSION_NAME_VAR="VERSION_NAME"
NETWORK_VERSION_CODE_VAR="NETWORK_VERSION_CODE"
BETA_NETWORK_VERSION_CODE_VAR="BETA_NETWORK_VERSION_CODE"

VERSION_CODE_VALUE="1710019000"
VERSION_NAME_VALUE="19.0.0"
NETWORK_VERSION_CODE_VALUE="1100"
BETA_NETWORK_VERSION_CODE_VALUE="45"

# Update version.properties

# Write to file
cat > $VERSION_PROPERTIES_PATH <<EOF
$VERSION_CODE_VAR=$VERSION_CODE_VALUE
$VERSION_NAME_VAR=$VERSION_NAME_VALUE
$NETWORK_VERSION_CODE_VAR=$NETWORK_VERSION_CODE_VALUE
$BETA_NETWORK_VERSION_CODE_VAR=$BETA_NETWORK_VERSION_CODE_VALUE
EOF

git add $VERSION_PROPERTIES_PATH
git commit -m "New Features merge"

if [[ $has_conflicts -eq 1 ]]; then
  git push origin $COMMIT_BRANCH --force

  message="New features release build contains a few conflicts\nPlease resolve them manually to proceed for build creation.\n\nConflicted code pushed on branch: origin/$COMMIT_BRANCH"
  chmod +x $GITHUB_WORKSPACE/DevTools/communicators/get-slack-message.py
  payload=$(python $GITHUB_WORKSPACE/DevTools/communicators/get-slack-message.py "normal" "$message")
  bash $GITHUB_WORKSPACE/DevTools/communicators/communicator.sh "slack" "$DROID_CONSUMER_ID" "$DROID_CONSUMER_TOKEN" "$WORKSPACE_ID" "$payload"

  echo "PRs contain conflicting code. Please fix it first at branch origin/$COMMIT_BRANCH. Exiting Workflow."
  echo "SHOULD_RUN_STEPS=false" >> $GITHUB_ENV
  exit 0
fi

echo "SHOULD_RUN_STEPS=true" >> $GITHUB_ENV