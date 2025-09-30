plugins {
	alias(pluginlibs.plugins.blinkit.baseline.profile.producer)
}

android {
	namespace = "com.blinkit.baselineprofile"

	targetProjectPath = ":${projects.blinkit.name}"

	@Suppress("UnstableApiUsage") defaultConfig {
		testInstrumentationRunnerArguments["androidx.benchmark.suppressErrors"] = "LOW-BATTERY,EMULATOR"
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

	@Suppress("UnstableApiUsage") testOptions {
		animationsDisabled = true
		@Suppress("UnstableApiUsage") managedDevices {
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
	// Benchmark
	implementation(libs.benchmark.junit)

	// Testing
	implementation(libs.junit.ext)
	implementation(libs.espresso.core)
	implementation(libs.ui.automator)
}
