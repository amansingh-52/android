current_path=$(pwd)
cd $1/quick-delivery-sdk/
git fetch origin $2
git checkout origin/$2
cd $current_path
