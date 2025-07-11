@file:Suppress("UnstableApiUsage")

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
	repositories {
		gradlePluginPortal()
		google()
		maven {
			url = uri("https://maven.pkg.github.com/grofers/*")
			credentials {
				username = "Blinkit"
				password = System.getenv("READ_ARTIFACTS_TOKEN")
			}
		}
		mavenCentral()
		mavenLocal()
	}
}

dependencyResolutionManagement {
	repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
	versionCatalogs {
		create("libs") {
			from(files("quick-delivery-sdk/droid-libs/dependency-management/libs.versions.toml"))
		}
	}
	repositories {
		google()
		maven {
			url = uri("https://maven.pkg.github.com/Zomato/*")
			credentials {
				username = "Zomato"
				password = System.getenv("READ_ARTIFACTS_TOKEN")
			}
		}
		maven {
			url = uri("https://maven.pkg.github.com/grofers/*")
			credentials {
				username = "Blinkit"
				password = System.getenv("READ_ARTIFACTS_TOKEN")
			}
		}
		mavenCentral()
		maven { url = uri("https://jitpack.io") }
		flatDir {
			dirs("blinkit/libs")
			dirs("quick-delivery-sdk/commons/libs")
		}
		mavenLocal()
	}
}

rootProject.name = "Android"

fun Settings.includeLibs(path: String, prefix: String? = null, vararg libs: String) {
	libs.forEach { lib ->
		val name = if (prefix != null) "${prefix}:${lib}" else lib

		include(":${name}")
		project(":${name}").projectDir = File(settingsDir, "${path}/${lib}")
	}
}

includeLibs(".", null, "blinkit", "baselineprofile")

includeLibs(
	"quick-delivery-sdk", null, "quick-delivery", "consumer-app"
)
includeLibs("quick-delivery-sdk/commons", "commons", "ui", "core")
includeLibs("quick-delivery-sdk/common-widgetized", "common-widgetized", "ui", "core")


include(":analytics:notfier")
project(":analytics:notfier").projectDir = File(settingsDir, "quick-delivery-sdk/analytics-notifier")

include(":features:consumer")
project(":features:consumer").projectDir = File(settingsDir, "quick-delivery-sdk/consumer-features")

includeLibs(
	"quick-delivery-sdk/droid-libs", null,

	"dependency-management",

	"monitoring", "performance",

	"preferences", "device-details",

	"network"
)

includeLibs("quick-delivery-sdk/droid-libs/analytics", "analytics", "core", "consumer")
includeLibs("quick-delivery-sdk/droid-libs/app-update", "app-update", "core", "playstore", "nonplaystore")
includeLibs("quick-delivery-sdk/droid-libs/base", "base", "core", "utility")
includeLibs("quick-delivery-sdk/droid-libs/blink/elements", "blink:elements", "core", "ui")
includeLibs("quick-delivery-sdk/droid-libs/features", "features", "core", "advanced", "enabled-list", "remote-config")
includeLibs("quick-delivery-sdk/droid-libs/file-manager", "file-manager", "downloader", "utility")
includeLibs("quick-delivery-sdk/droid-libs/lint", "lint", "rules")
includeLibs("quick-delivery-sdk/droid-libs/device-administrator", "device-administrator", "api")
includeLibs("quick-delivery-sdk/droid-libs/file-manager/pdf", "pdf", "core")
