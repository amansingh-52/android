# returns next release tag. if its beta(ie a.b.c Beta) next release tag is a.b.d( d after c)

milestone_regex="v\d*[\.\d]+"

# get the tag of last release
git_open_milestones=$(hub api https://api.github.com/repos/Zomato/Android/milestones?state=open&sort=due_on&direction=asc)

#milestones=$ echo $git_open_milestones | awk 'match($0,/v\d*[\.\d]+/)  { print substr( $0, RSTART, RLENGTH )}'
#13.4.3 13.4.3[.2]
milestones=$ echo "$git_open_milestones" | awk 'match($0, /v[0-9]+[\.][0-9]+[\.][0-9]+[\.]*[0-9]*/) { print substr( $0, RSTART, RLENGTH )}'

# print the output
echo "$milestones"