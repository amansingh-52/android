current_path=$(pwd)
cd $1/quick-delivery-sdk/
git fetch
git checkout origin/$2
cd $current_path
