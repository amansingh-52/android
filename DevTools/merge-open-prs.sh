default_branch=$1

git config user.name ${GITHUB_ACTOR}
git config user.email ${GITHUB_ACTOR}@zomato.com        

git fetch
git fetch origin -u $default_branch:$default_branch

chmod +x $GITHUB_WORKSPACE/DevTools/get-pr-list.sh
pr_list=$($GITHUB_WORKSPACE/DevTools/get-pr-list.sh $default_branch)
echo "open pr list: $pr_list"

git checkout origin/$default_branch -f
git checkout $default_branch -f
git pull origin $default_branch

for i in "${pr_list[@]}"
do
   : 
   git merge origin/$i --no-ff --no-edit --allow-unrelated-histories
done

git push origin HEAD:$default_branch
