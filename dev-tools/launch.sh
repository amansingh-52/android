#!/bin/bash

# Replace 'your.package.name' with the package name of the app you want to launch
PACKAGE_NAME="com.grofers.customerapp"

# Number of times to launch the app
NUM_LAUNCHES=100

# Loop through the specified number of launches
for ((i=1; i<=$NUM_LAUNCHES; i++)); do
	adb shell am force-stop $PACKAGE_NAME
    # Launch the app using ADB
    sleep 1
    adb shell am start-activity -W -n "$PACKAGE_NAME/com.grofers.customerapp.ui.screens.home.HomeActivity" | grep "TotalTime" | cut -d ' ' -f 2
    sleep 2  # Adjust the sleep duration as needed (in seconds)
done
