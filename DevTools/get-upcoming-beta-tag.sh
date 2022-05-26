git config user.name ${GITHUB_ACTOR}
git config user.email ${GITHUB_ACTOR}@zomato.com        

# get the tag of last release
git fetch
git_latest_tag=$(git describe --tags `git rev-list --tags --max-count=1`)

# get the tag for upcoming release
#if tag is beta tag, remove the last 2 digits
number_of_dots=$(echo $git_latest_tag | grep -o "\." | wc -l)
if [ $number_of_dots == '2' ] ; then
  git_latest_tag="$git_latest_tag.0"
fi

git_upcoming_tag="$(echo $git_latest_tag | awk -F. -v OFS=. 'NF==1{print ++$NF}; NF>1{if(length($NF+1)>length($NF))$(NF-1)++; $NF=sprintf("%0*d", length($NF), ($NF+1)%(10^length($NF))); print}')"

# print the output
echo "$git_upcoming_tag"