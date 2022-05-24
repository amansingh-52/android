# This filter and returns list of PRs which  we have to ship in next release
# logic - get next milestone,fiter PR with that tag and required labels.
# 

next_release_milestone=$1

required_labels="Backend Not Live\|App version check need" # Filter labels
final_message=""

# Fetch latest 50 PRs which are open corresponding to source_branch 
pr_list=$(hub pr list -s open -L 50 --base development -f '%i^%au^%t^%U^%Mt^%l!!%n')

# Fetch PR list for milestones
pr_filtered_list=$(printf -- '%s\n' "${pr_list[@]}" \
| grep "$required_labels" \
| grep "$next_release_milestone")

# print output as an array
pr_filtered_list_arr=$(echo "$pr_filtered_list" | awk '{split($0,pr_info,"!!"); print pr_info[1]}')

for item in "${pr_filtered_list_arr[@]}"
do 
	item_length=${#item}
  if ((item_length > 3));
	then
		individual_pr_info=$(echo "$item" | awk '{split($0,individual_pr,"^"); print "- " individual_pr[3] " @" individual_pr[2] " [("individual_pr[1]")](" individual_pr[4] ")"}')
   	final_message="$final_message$individual_pr_info\n"
  fi
done

final_message_length=${#final_message}
if ((final_message_length > 5));
then
	echo "$final_message"
fi