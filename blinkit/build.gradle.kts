import com.android.build.gradle.internal.dsl.DefaultConfig
import java.util.Properties

@Suppress("DSL_SCOPE_VIOLATION") plugins {
	alias(libs.plugins.android.application)

	alias(libs.plugins.jetbrains.kotlin.android)
	alias(libs.plugins.jetbrains.kotlin.parcelize)

	alias(libs.plugins.devtools.ksp)

	alias(libs.plugins.google.services)
	alias(libs.plugins.firebase.crashlytics)
	alias(libs.plugins.firebase.perf)

	alias(libs.plugins.androidx.baseline.profile)
}

val gitBranchAndroid = getBranch("git rev-parse --abbrev-ref HEAD")
val gitBranchQD = getBranch("git -C quick-delivery-sdk rev-parse --abbrev-ref HEAD")

object Constants {

	const val DEBUG_APPLICATION_ID_SUFFIX = ".staging"

	const val APPLICATION_ID = "com.grofers.customerapp"
	const val LIT_APPLICATION_ID = "$APPLICATION_ID.lit"

	// Ex: (280170360) -> MAJOR VERSION: 017 | MINOR(BETA/PROD) VERSION: 036/037 | PATCH VERSION: 0
	private const val VERSION_PREFIX = 28
	private const val VERSION_MAJOR = 17
	private const val VERSION_MINOR = 36
	private const val VERSION_PATCH = 0

	const val APP_VERSION_CODE = VERSION_PREFIX * 10000000 + VERSION_MAJOR * 10000 + VERSION_MINOR * 10 + VERSION_PATCH
	const val APP_VERSION_NAME = "${VERSION_MAJOR}.${VERSION_MINOR}.${VERSION_PATCH}"

	const val APP_API_VERSION_CODE = APP_VERSION_CODE % 100000000

	const val LOCAL_PROPS_FILE = "local.properties"
	const val LOCAL_PROPS_MINIFY_KEY = "isMinificationEnabled"

	const val STAGE_BLINKIT_LINK_HOST = "stage.blinkit.link"
	const val BLINKIT_LINK_HOST = "blinkit.link"
	const val BLINKIT_LINK_HOST_V2 = "link.blinkit.com"

	const val GIT_BRANCH_ANDROID = "GIT_BRANCH_ANDROID"
	const val GIT_BRANCH_QD = "GIT_BRANCH_QD"
	const val GIT_NO_BRANCH = "-NA-"

	const val TYPE_STRING = "String"
}

fun String.getProperty() = providers.gradleProperty(this).get()

var isMinificationEnabled = true
val localPropsFile = rootProject.file(Constants.LOCAL_PROPS_FILE)
if (localPropsFile.exists()) {
	val localProps = Properties().apply { localPropsFile.inputStream().use { load(it) } }
	isMinificationEnabled =
		localProps.getProperty(Constants.LOCAL_PROPS_MINIFY_KEY, isMinificationEnabled.toString()).toBoolean()
}

android {
	namespace = "com.blinkit"

	buildFeatures {
		viewBinding = true
		dataBinding = true
	}

	buildFeatures { buildConfig = true }

	defaultConfig {
		applicationId = Constants.APPLICATION_ID
		testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
		testInstrumentationRunnerArguments["suppressErrors"] = "DEBUGGABLE,EMULATOR,LOW_BATTERY,UNLOCKED"
		testInstrumentationRunnerArguments["useTestStorageService"] = "true"
		versionCode = Constants.APP_VERSION_CODE
		versionName = Constants.APP_VERSION_NAME

		buildConfigField("String", "AUTH_KEY", "AUTH_KEY".getProperty())
		buildConfigField("String", "WEB_API_KEY", "WEB_API_KEY".getProperty())
		buildConfigField("String", "APPS_FLYER_KEY", "APPS_FLYER_KEY".getProperty())

		buildConfigField("int", "VERSION_CODE_API", Constants.APP_API_VERSION_CODE.toString())

		resValue("string", "facebook_application_id", "FACEBOOK_APPLICATION_ID".getProperty())

		applicationVariants.all {
			outputs.all {
				if (this is com.android.build.gradle.internal.api.BaseVariantOutputImpl) {
					val fileName = "blinkit-${flavorName}-${buildType.name}-v${versionName}-${versionCode}.apk"
					outputFileName = fileName
				}
			}

			if (flavorName == "lit") {
				val propertyName =
					if (buildType.name == "debug") "AMAZON_PAY_LIT_DEBUG_KEY" else "AMAZON_PAY_LIT_RELEASE_KEY"
				resValue("string", "amazon_pay_api_key", propertyName.getProperty())
			}
		}
	}

	signingConfigs {
		(findByName("debug") ?: create("debug")).apply {
			keyAlias = "androiddebugkey"
			keyPassword = "android"
			storeFile = rootProject.file("keystore/debug.keystore")
			storePassword = "android"
		}

		(findByName("release") ?: create("release")).apply {
			keyAlias = "GrofersConsumerApplication"
			keyPassword = "KEY_PASSWORD".getProperty()
			storeFile = rootProject.file("keystore/consumer_keystore.jks")
			storePassword = "KEYSTORE_PASSWORD".getProperty()
		}
	}

	buildTypes {
		debug {
			isDefault = true

			signingConfig = signingConfigs.findByName("debug")

			isDebuggable = true
			isMinifyEnabled = false
			isShrinkResources = false

			applicationIdSuffix = Constants.DEBUG_APPLICATION_ID_SUFFIX

			resValue("string", "blinkit_link_host", Constants.STAGE_BLINKIT_LINK_HOST)
			resValue("string", "blinkit_link_host_v2", Constants.BLINKIT_LINK_HOST_V2)

			resValue("string", "maps_api_key", "MAPS_API_DEBUG_KEY".getProperty())

			resValue("string", "clevertap_id", "CLEVERTAP_DEBUG_ID".getProperty())
			resValue("string", "clevertap_token", "CLEVERTAP_DEBUG_TOKEN".getProperty())

			resValue("string", "amazon_pay_api_key", "AMAZON_PAY_DEBUG_KEY".getProperty())
		}

		release {
			signingConfig = signingConfigs.findByName("release")

			isDebuggable = false
			isMinifyEnabled = isMinificationEnabled
			isShrinkResources = isMinificationEnabled

			proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")

			resValue("string", "blinkit_link_host", Constants.BLINKIT_LINK_HOST)
			resValue("string", "blinkit_link_host_v2", Constants.BLINKIT_LINK_HOST_V2)

			resValue("string", "maps_api_key", "MAPS_API_RELEASE_KEY".getProperty())

			resValue("string", "clevertap_id", "CLEVERTAP_RELEASE_ID".getProperty())
			resValue("string", "clevertap_token", "CLEVERTAP_RELEASE_TOKEN".getProperty())

			resValue("string", "amazon_pay_api_key", "AMAZON_PAY_RELEASE_KEY".getProperty())
		}

		create("baselineProfile") {
			initWith(getByName("release"))

			signingConfig = signingConfigs.findByName("debug")
			matchingFallbacks += "release"

			proguardFiles("benchmark-rules.pro")
		}
	}

	flavorDimensions += listOf("environment")
	productFlavors {
		create("lit") {
			dimension = "environment"

			applicationId = Constants.LIT_APPLICATION_ID
			dependencies { implementation(projects.appUpdate.nonplaystore) }
			defaultConfig.setDefaultGitBranchFields()
		}
		create("normal") {
			dimension = "environment"

			dependencies { implementation(projects.appUpdate.playstore) }
			defaultConfig.setDefaultGitBranchFields()
		}
		create("beta") {

			dimension = "environment"
			dependencies { implementation(projects.appUpdate.playstore) }
			defaultConfig.setDefaultGitBranchFields()
		}
		create("dev") {
			isDefault = true

			dimension = "environment"

			dependencies {
				"devImplementation"("com.plutolib:pluto:2.1.3")
				"devImplementation"("com.plutolib.plugins:exceptions:2.1.3")
				"devImplementation"("com.plutolib.plugins:layout-inspector:2.1.3")

				"devImplementation"(group = "", name = "networklogger-release", ext = "aar")
			}

			proguardFiles("devrelease-proguard-rules.pro")
			defaultConfig.setDefaultGitBranchFields(gitBranchAndroid, gitBranchQD)
		}
	}

	baselineProfile {
		dexLayoutOptimization = true
	}
}

dependencies {
	// Dependency Management
	implementation(platform(projects.dependencyManagement))

	// Linting
	lintChecks(projects.lint.rules)

	// Baseline
	baselineProfile(projects.baselineprofile)

	// Internal Libraries
	implementation(projects.analytics.core)
	implementation(projects.analytics.consumer)
	implementation(projects.monitoring)
	implementation(projects.deviceDetails)
	implementation(projects.base.utility)
	implementation(projects.preferences)
	implementation(projects.base.core)
	implementation(projects.appUpdate.core)
	implementation(projects.network)
	implementation(projects.features.consumer)


	implementation(projects.blink.elements.core)
	implementation(projects.commons.core)
	implementation(projects.commonWidgetized.core)

	implementation(projects.blink.elements.ui)
	implementation(projects.commons.ui)
	implementation(projects.commonWidgetized.ui)

	implementation(projects.quickDelivery)
	implementation(projects.consumerApp)

	// AARs
	debugImplementation(group = "", name = "networklogger-release", ext = "aar")

	// Logging
	implementation("com.jakewharton.timber:timber")

	// Core
	implementation("androidx.core:core-ktx")
	implementation("androidx.appcompat:appcompat")
	implementation("androidx.fragment:fragment-ktx")

	// Google Play
	implementation("com.google.android.play:app-update")

	// Zomato
	implementation("com.zomato.kits:imageloader-release")
	implementation("com.zomato.kits:sushilib-release")
	implementation("com.zomato.kits:zcommons-release")
	implementation("com.zomato.kits:atomicuikit-release")
	implementation("com.zomato.kits:snippetlib-release")
	implementation("com.zomato.kits:network-kit-release")

	// Dev Tools
	debugImplementation("com.plutolib:pluto")
	debugImplementation("com.plutolib.plugins:exceptions")
	debugImplementation("com.plutolib.plugins:layout-inspector")
	releaseImplementation("com.plutolib:pluto-no-op")
	releaseImplementation("com.plutolib.plugins:exceptions-no-op")
	releaseImplementation("com.plutolib.plugins:layout-inspector-no-op")
}

configurations.getByName("devImplementation") {
	exclude(group = "com.plutolib", module = "pluto-no-op")
	exclude(group = "com.plutolib.plugins", module = "exceptions-no-op")
	exclude(group = "com.plutolib.plugins", module = "layout-inspector-no-op")
}

fun getBranch(command: String): String {
	return project.providers.exec {
		commandLine = command.split(" ")
	}.standardOutput.asText.get().trim()
}

fun DefaultConfig.setDefaultGitBranchFields(
	branchAndroid: String = Constants.GIT_NO_BRANCH, branchQD: String = Constants.GIT_NO_BRANCH
) {
	buildConfigField(Constants.TYPE_STRING, Constants.GIT_BRANCH_ANDROID, "\"$branchAndroid\"")
	buildConfigField(Constants.TYPE_STRING, Constants.GIT_BRANCH_QD, "\"$branchQD\"")
}
