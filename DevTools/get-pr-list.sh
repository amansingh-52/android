# sh get-pr-list.sh development v15.1.4.1 Beta
source_branch=$1
upcoming_milestone=$2
should_have_labels=$3 # Filters that needs to be present
removable_labels="Backend Not Live\|Needs Review\|DO NOT MERGE" # Filter labels

# Fetch last 50 PRs that are open corresponding to source_branch (argument)
pr_list=$(hub pr list -s open -L 50 --base $source_branch -f '%H %l %Mt %n')

# Fetch PR list for milestones
pr_filtered_list=$(printf -- '%s\n' "${pr_list[@]}" \
| grep -v "$removable_labels" \
| grep "$should_have_labels" \
| grep "$upcoming_milestone")

# print output as an array
pr_filtered_list_arr=$(echo "$pr_filtered_list" | awk '{print $1;}')
echo "${pr_filtered_list_arr[@]}"