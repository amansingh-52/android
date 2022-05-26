print_blue(){
    printf "\e[1;34m$1\e[0m"
}
print_blue "\n Running zomato:connectedProductionGmsDebugAndroidTest\n"

cd $GITHUB_WORKSPACE/android_gradle
./gradlew zomato:connectedProductionGmsDebugAndroidTest


