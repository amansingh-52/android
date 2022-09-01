<div align="center">

# Blinkit - Android

⚡️ Get fresh groceries and much more delivered online instantly ⚡️

![Build](https://github.com/grofers/Android/workflows/Internal%20CI/badge.svg)
![Release](https://github.com/grofers/Android/workflows/Release%20Build%20(APK%20+%20AAB)/badge.svg)
![Update](https://github.com/grofers/Android/workflows/Rolls/badge.svg)

<a href='https://play.google.com/store/apps/details?id=com.grofers.customerapp'><img alt='Get it on Google Play' src='https://play.google.com/intl/en_us/badges/images/generic/en_badge_web_generic.png' height="80"/></a>

[![Downloads Badge](https://img.shields.io/endpoint?logo=google-play&url=https://api-playstore.rajkumaar.co.in/downloads?id=com.grofers.customerapp&color=success)](https://play.google.com/store/apps/details?id=com.grofers.customerapp)

| [Crashlytics](https://console.firebase.google.com/u/0/project/grofers-consumer-app/crashlytics/app/android:com.grofers.customerapp/issues?state=open&time=last-seven-days&type=all&tag=all) | [Statistics](https://play.google.com/console/u/0/developers/7650048150730203407/app/4973154530907433755/statistics?metrics=ACTIVE_USERS-ALL-UNIQUE-PER_INTERVAL-DAY&dimension=COUNTRY&dimensionValues=OVERALL%2CIN%2CUS%2CAE%2CGB&dateRange=2022_2_12-2022_3_13&growthRateDimensionValue=OVERALL&tab=APP_STATISTICS&ctpMetric=DAU_MAU-ACQUISITION_UNSPECIFIED-COUNT_UNSPECIFIED-CALCULATION_UNSPECIFIED-DAY&ctpDateRange=2022_2_12-2022_3_13&ctpDimension=COUNTRY&ctpDimensionValue=OVERALL&ctpPeersetKey=3%3A0aabe53f40f1a86f) |
[Performance](https://console.firebase.google.com/u/0/project/grofers-consumer-app/performance/app/android:com.grofers.customerapp/trends?time=last-seven-days) | [Users](https://redash-queries.grofers.com/dashboard/device-app-versions) |

</div>

## Setup

### Android Studio Setup

If you are using MacBook Air, please consider upgrading to MacBook Pro / M1 Pro before proceeding with setup. While things don’t break, performance is poor on Air. The following steps apply to both though.

Setup downloads quite a lot of stuff from internet, so doing it when you have high-speed internet connection is highly recommended. Also, it takes about an hour to complete, so grab some coffee and enjoy :)

1. Clone this repo. It uses [Git Submodules](https://git-scm.com/book/en/v2/Git-Tools-Submodules), so use `--recurse-submodules` with `git clone` to fetch submodules also.

   ```bash
   git clone --recurse-submodules git@github.com:grofers/Android.git
   ```

2. Install Java 11 JDK.

   - Only jdk 11 is supported as of now.
   - Install JDK. JRE is not enough as we need java compiler.
   - Oracle JDK and Open JDK are both fine. Install any one.

3. Install latest version of [Android Studio](https://developer.android.com/studio/index.html).

4. Launch Android Studio and open `Android` project. **IMPORTANT: You will be prompted to update Gradle. Ensure that you refrain from doing that.** Android Studio starts building the project automatically in the background. The first build takes a while as all build dependencies are downloaded. Also, the build process may throw some missing dependency errors. Links to install missing dependencies will likely be provided with error messages. Clicking on the links will install the dependencies. Repeat till you get successful build.

5. Now from top menu bar, select `Build > Select Build Variant...`. Build Variants window will open up below the Project window. In this window, change the build variant for "blinkit" to "devDebug". (Unfortunately, Android sometimes picks default build variant alphabetically. So it has to be manually set during project setup.

6. On Linux, you can install application icon for Android Studio. Open Android Studio and go to `Tools > Create Desktop Entry...`. This will help you create a desktop shortcut for Android Studio.

### Additional Tools Setup

Add `platform-tools` to your path, to get access to android tools like adb (Android Debug Bridge). Run the following commands in a shell.

```bash
echo 'export ANDROID_HOME=$HOME/Library/Android/sdk' >> ~/.zprofile
echo 'export PATH=${PATH}:$ANDROID_HOME/tools:$ANDROID_HOME/platform-tools' >> ~/.zprofile
source ~/.zprofile
```

### AWS Setup

To setup the AWS CodeArtifact Tokens do the following steps:

1. Get AWS Access by raising an access request ticket.
2. Install aws cli using `pip3 install awscli`
3. Configure the cli using `aws configure`
4. Enter the Production Environment `Key ID` and `Secret Key`.
5. When asked for `region name`, enter `ap-southeast-1`
6. You can leave the `output format` blank
7. Finally run `make aws` inside the Android Folder.
8. **FYI: This would need to be run each time a zomato dependency version changes.**

Restart Android Studio for it to see the changes.

## Running

### Real Device Setup

1. Enable `Developer options` on your Android phone. The Developer options screen is hidden by default. To make it visible, go to `Settings > About phone` and tap `Build number` seven times. Return to the previous screen to find `Developer options` at the bottom. If this does not work, google how to do it for your phone model. For example, if you have One Plus 7, google for "enable developer options on One Plus 7".

2. On your phone, go to `Settings > Developer options`. Look for `USB debugging` and turn it on.

3. Connect your phone to your laptop via USB cable. Your phone may prompt you to allow USB debugging on the laptop. Allow it.

### Charles Setup

**<https://letsblinkit.atlassian.net/wiki/spaces/PF/pages/3282894851/Charles+setup+features>**

### Application Id Mapping for Different Flavors and Build Types

|            | **release**                 | **debug**                           |
| ---------- | --------------------------- | ----------------------------------- |
| **normal** | com.grofers.customerapp     | com.grofers.customerapp.staging     |
| **dev**    | com.grofers.customerapp     | com.grofers.customerapp.staging     |
| **beta**   | com.grofers.customerapp     | com.grofers.customerapp.staging     |
| **lit**    | com.grofers.customerapp.lit | com.grofers.customerapp.lit.staging |

### Running via GUI

In Android Studio top menu, Click `Run > Run 'blinkit'`. This will build the app, install it on your phone and run it.

### Running via console

Building takes much less time when done via console, so this is the preferred way on a routine basis.

#### Run

Open Android Studio Terminal (View > Tool Windows > Terminal), and run the following command in it. This command builds the app, installs it on your phone, and runs it.

`./gradlew i<Flavor First Letter><Build Type First Letter> --offline && adb shell am start -n <ApplicationId>/com.grofers.customerapp.ui.screens.splash.SplashActivity`

Eg: `./gradlew iNR --offline && adb shell am start -n com.grofers.customerapp/com.grofers.customerapp.ui.screens.splash.SplashActivity`

The `--offline` flag causes cached versions of gradle dependencies to be used, resulting in significant performance improvement. However, on the rare occassion when some gradle file has changed, you will need to build without `--offline` once to update the cache.

## List of Dependencies

`./gradlew blinkit:dependencies --configuration <flavorAndBuildType><classpath>`

Eg. `./gradlew blinkit:dependencies --configuration normalReleaseRuntimeClasspath`

## Code Flow

```mermaid
    graph LR
        BlinkIt ==> QuickDeliverySDK

        subgraph Android
            BlinkIt(BlinkIt)
            style BlinkIt fill:#267E3E,color:#FFFFFF
            click BlinkIt href "https://github.com/grofers/Android/"
        end

        subgraph quick-delivery-sdk-android
            QuickDeliverySDK(Quick Delivery SDK)
            style QuickDeliverySDK fill:#267E3E,color:#FFFFFF
            click QuickDeliverySDK href "https://github.com/grofers/quick-delivery-sdk-android/tree/dev/quick-delivery-sdk"

            CommonWidgetizedUIKit(Common Widgetized UI Kit)
            style CommonWidgetizedUIKit fill:#267E3E,color:#FFFFFF
            click CommonWidgetizedUIKit href "https://github.com/grofers/quick-delivery-sdk-android/tree/dev/common-widgetized-ui-kit"

            BlinkitCommonsKit(Blinkit Commons Kit)
            style BlinkitCommonsKit fill:#267E3E,color:#FFFFFF
            click BlinkitCommonsKit href "https://github.com/grofers/quick-delivery-sdk-android/tree/dev/blinkit-commons-kit"

            BlinkitAnalytics(Blinkit Analytics)
            style BlinkitAnalytics fill:#267E3E,color:#FFFFFF
            click BlinkitAnalytics href "https://github.com/grofers/quick-delivery-sdk-android/tree/dev/blinkit-analytics"

            AnalyticsNotifier(Analytics Notifier)
            style AnalyticsNotifier fill:#267E3E,color:#FFFFFF
            click AnalyticsNotifier href "https://github.com/grofers/quick-delivery-sdk-android/tree/dev/analyticsnotifier"

            NetworkLogger(Network Logger)
            style NetworkLogger fill:#267E3E,color:#FFFFFF
            click NetworkLogger href "https://github.com/grofers/AndroidVarys"


            QuickDeliverySDK -.-> CommonWidgetizedUIKit

            QuickDeliverySDK & CommonWidgetizedUIKit --> BlinkitCommonsKit & BlinkitAnalytics

            BlinkitCommonsKit --> NetworkLogger
            BlinkitAnalytics --> AnalyticsNotifier
        end
```

## Getting Started with Android

### Prerequisites

- [Constraint Layout, Linear Layout, Frame Layout](https://developer.android.com/guide/topics/ui/declaring-layout)
- [Kotlin Basics](https://developer.android.com/kotlin/first)
- [Activity & Lifecycle](https://developer.android.com/guide/components/activities/intro-activities)
- [Fragment & Transactions](https://developer.android.com/guide/fragments)
- [Intent & Intent Filters](https://developer.android.com/guide/components/intents-filters)
- [Coroutines Basics](https://www.udemy.com/course/kotlin-coroutines-in-android/)
- [MVVM Basics](https://developer.android.com/topic/architecture#recommended-app-arch)
- [Retrofit](https://square.github.io/retrofit/)
- [Live Data](https://developer.android.com/topic/libraries/architecture/livedata)
- [Shared Preferences](https://developer.android.com/training/data-storage/shared-preferences)
- [View Binding](https://chetangupta.net/viewbinding/)

### Good to Know

- [Custom Views](https://developer.android.com/guide/topics/ui/custom-components)
- [Dynamic Layouts](https://medium.com/mindorks/creating-dynamic-layouts-in-android-d4008b72f2d)
- [Room DB](https://developer.android.com/training/data-storage/room)
- [Dagger Hilt](https://developer.android.com/training/dependency-injection)
- [Location Flows](https://developer.android.com/training/location)

### Additional Resources

| [Resource 1](https://letsblinkit.atlassian.net/wiki/spaces/PF/pages/1959067755/Study+Material+Android) | [Resource 2](https://www.udemy.com/course/android-architecture-componentsmvvm-with-dagger-retrofit/) | [Resource 3](https://blog.mindorks.com/) | [Resource 4](https://www.raywenderlich.com/library?domain_ids%5B%5D=2) |

Lastly, feel free to ask around. Help will always be given at BlinkIt to those who ask for it. 🧙
