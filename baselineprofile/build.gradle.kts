
@Suppress("DSL_SCOPE_VIOLATION") plugins {
	alias(libs.plugins.android.test)

	alias(libs.plugins.jetbrains.kotlin.android)

	alias(libs.plugins.androidx.baseline.profile)
}

android {
	namespace = "com.blinkit.baselineprofile"
	targetProjectPath = ":${projects.blinkit.name}"

	@Suppress("UnstableApiUsage") defaultConfig {
		testInstrumentationRunnerArguments["androidx.benchmark.suppressErrors"] = "LOW-BATTERY,EMULATOR"
		testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
		testInstrumentationRunnerArguments["useTestStorageService"] = "true"
		experimentalProperties["android.experimental.self-instrumenting"] = true
	}

	buildTypes {
		create("baselineProfile") {
			isDebuggable = false
			signingConfig = signingConfigs.findByName("debug")
			matchingFallbacks += "release"
		}
	}

	testOptions {
		animationsDisabled = true
		managedDevices {
			localDevices {
				create("pixel6Api33") {
					device = "Pixel 6"
					apiLevel = 33
					systemImageSource = "aosp"
				}
			}
		}
	}

	flavorDimensions += listOf("environment")
	productFlavors {
		create("lit") { dimension = "environment" }
		create("normal") { dimension = "environment" }
		create("beta") { dimension = "environment" }
		create("dev") { dimension = "environment" }
	}
}


baselineProfile {
	// This specifies the managed devices to use that you run the tests on.
	managedDevices += "pixel6Api33"

	// Don't use a connected device but rely on a GMD for consistency between local and CI builds.
	useConnectedDevices = false
}

dependencies {
	// Dependency Management
	implementation(platform(projects.dependencyManagement))

	// Testing
	implementation("androidx.test.ext:junit")
	implementation("androidx.test.espresso:espresso-core")
	implementation("androidx.test.uiautomator:uiautomator")
	implementation("androidx.benchmark:benchmark-macro-junit4")
}
