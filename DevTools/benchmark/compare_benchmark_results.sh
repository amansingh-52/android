GITHUB_TOKEN=$1

cd $GITHUB_WORKSPACE/DevTools/benchmark

old_data=$(jq -r '.benchmarks[0].totalRunTimeNs' benchmark_result.json)
echo "$old_data - OldData"

cd $GITHUB_WORKSPACE/android_gradle/zomato/build/outputs/connected_android_test_additional_output/productionGmsDebugAndroidTest/connected/test\(AVD\)\ -\ 10
cp *.json $GITHUB_WORKSPACE/DevTools/benchmark/benchmark_result.json

cd $GITHUB_WORKSPACE/DevTools/benchmark
new_data=$(jq -r '.benchmarks[0].totalRunTimeNs' benchmark_result.json)
echo "$new_data - NewData"

diff=`expr $old_data - $new_data`

if [ $diff -lt 0 ]; then
  comment="Note: Increase in totalRunTimeNs $diff ns."
else
  comment="Congrats: Decrease in totalRunTimeNs $diff ns."
fi

echo "$comment - comment"

version_name=v$($GITHUB_WORKSPACE/DevTools/get-app-version.sh $GITHUB_WORKSPACE/android_gradle/version.properties)

git config user.name ${GITHUB_ACTOR}
git config user.email ${GITHUB_ACTOR}@zomato.com

git checkout -b $version_name-benchmark-result-new-branch
git add -f benchmark_result.json
git commit -m "Added benchmark json file | $version_name"
git push -f origin $version_name-benchmark-result


echo "Creating a pull request!"
#Creating Pull Request
source_branch=$version_name-benchmark-result-new-branch
destination_branch=development
pr_allow_empty="true"
pr_title="Running Benchmark Test | $source_branch"
pr_body=$(bash $GITHUB_WORKSPACE/DevTools/get-changelog.sh "origin/$destination_branch" "origin/$source_branch")
echo "pr body: $pr_body"
args=( "$GITHUB_TOKEN" "$source_branch" "$destination_branch" "$pr_allow_empty" "$pr_title" "$pr_body" )
source $GITHUB_WORKSPACE/DevTools/createpr.sh "${args[@]}"

echo "PR number: $PR_NUMBER"
bash $GITHUB_WORKSPACE/DevTools/single_comment.sh $GITHUB_TOKEN $PR_NUMBER "$comment" "ns\\\)."
