BRANCH_NAME=$1

git config user.name ${GITHUB_ACTOR}
git config user.email ${GITHUB_ACTOR}@zomato.com

git fetch

git checkout $BRANCH_NAME
git pull origin $BRANCH_NAME