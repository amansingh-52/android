stale_pr_label="Stale"
final_message=""

pr_list=$(hub pr list -s open -L 30 --sort-ascending -f '%i^%au^%t^%U^%l!!%n')

# Fetch PR list for stale label
pr_filtered_list=$(printf -- '%s\n' "${pr_list[@]}" \
| grep "$stale_pr_label")

# print output as an array
pr_filtered_list_arr=$(echo "$pr_filtered_list" | awk '{split($0,pr_info,"!!"); print pr_info[1]}')

for item in "${pr_filtered_list_arr[@]}"
do
	item_length=${#item}
  if ((item_length > 3));
	then
		individual_pr_info=$(echo "$item" | awk '{split($0,individual_pr,"^"); print  "- " individual_pr[3] " @" individual_pr[2] " [("individual_pr[1]")](" individual_pr[4] ")"}')
		final_message="$final_message$individual_pr_info\n"
	fi
done

final_message_length=${#final_message}
if ((final_message_length > 5));
then
	echo "$final_message"
fi