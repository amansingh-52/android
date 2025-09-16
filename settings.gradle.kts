@file:Suppress("UnstableApiUsage")

import com.blinkit.plugins.settings.extensions.includeDroidLibs
import com.blinkit.plugins.settings.extensions.includeLibs

pluginManagement {
	repositories {
		maven {
			url = uri("https://maven.pkg.github.com/grofers/*")
			credentials {
				username = "Blinkit"
				password = System.getenv("READ_ARTIFACTS_TOKEN")
			}
		}
		mavenLocal()
	}
}

plugins {
	id("com.blinkit.plugins.settings").version("1.5.1")
}

blinkitVersionCatalog {
	register("libs", files("quick-delivery-sdk/droid-libs/version-management/libs.versions.toml")) {
		val pluginlibs = files(".gradle/pluginlibs.versions.toml").singleFile
		version("kotlin", pluginlibs.extractVersionFromToml("kotlin"))
		version("ksp", pluginlibs.extractVersionFromToml("ksp"))
	}
}

rootProject.name = "blinkit-android"



fun Settings.includeDroidLibs(path: String, prefix: String? = null, vararg libs: String) {
	includeDroidLibs("quick-delivery-sdk/droid-libs", path, prefix, *libs)
}

includeDroidLibs(".", null, "blinkit-bom")
includeDroidLibs("detekt", "detekt", "rules")
includeDroidLibs("lint", "lint", "rules")
includeDroidLibs(".", null, "version-management")

includeDroidLibs("analytics", "analytics", "core", "consumer")
includeDroidLibs("app-update", "app-update", "core", "playstore", "nonplaystore")
includeDroidLibs("base", "base", "core", "utility")
includeDroidLibs("blink/elements", "blink:elements", "core", "ui", "compose")
includeDroidLibs("device-administrator", "device-administrator", "api")
includeDroidLibs(".", null, "device-details")
includeDroidLibs("features", "features", "core", "advanced", "enabled-list", "remote-config")
includeDroidLibs("file-manager", "file-manager", "downloader", "utility")
includeDroidLibs("file-manager/pdf", "file-manager:pdf", "core")
includeDroidLibs(".", null, "monitoring")
includeDroidLibs(".", null, "network")
includeDroidLibs(".", null, "performance")
includeDroidLibs(".", null, "preferences")



include(":features:consumer")
project(":features:consumer").projectDir = File(settingsDir, "quick-delivery-sdk/consumer-features")

include(":analytics:notfier")
project(":analytics:notfier").projectDir = File(settingsDir, "quick-delivery-sdk/analytics-notifier")

fun Settings.includeQDLibs(path: String, prefix: String? = null, vararg libs: String) {
	includeLibs("quick-delivery-sdk", path, prefix, *libs)
}

includeQDLibs("blink/snippet-lib", "blink:snippet-lib", "core", "compose")
includeQDLibs("commons", "commons", "core", "ui", "compose")
includeQDLibs("common-widgetized", "common-widgetized", "core", "ui", "compose")
includeQDLibs(".", null, "quick-delivery", "consumer-app")


include(":network:logger")
project(":network:logger").projectDir = File(settingsDir, "network-logger")

includeLibs(".", ".", null, "blinkit", "baselineprofile")

fun File.extractVersionFromToml(version: String): String =
	readText().lines().first { it.startsWith("$version = ") }.substringAfter("\"").substringBefore("\"")
