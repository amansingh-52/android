exec > $PWD/logfile.txt
BASE_DIR=/Users/zomato/Desktop/Zomato-Android/Android/android_gradle
APK_LOCATION=$BASE_DIR/zomato/build/outputs/apk/internal/debug
PROJECT_DIR=$BASE_DIR/AndroidOrderSDK/ChatSDK/src/main/assets/

echo "GZipping your file..."
# Gzip the android.jsbundle file
gzip $1

# Moved jsbundle.gz file to app directory
mv $2/uploads/android.jsbundle.gz $PROJECT_DIR

echo "Building Apk..."
# navigate to app directory

# navigating to android_gradle
cd /
cd $BASE_DIR

# run 3 git commands
git fetch
git checkout chat_bundle_generation
git reset --hard origin/development


rm -rf products/FoodAtWorkSDK/
rm -rf AndroidCoreKit/Jumbo2/
rm -rf androiduikit/Sushi/
git submodule update —init —recursive

# build apk
./gradlew clean assembleInternalDebug

# create a new directory

mkdir $2/apk

# copy debug apk from app directory to script directory

cp $APK_LOCATION/*.apk $2/apk

echo "Apk downloaded on your machine!"



