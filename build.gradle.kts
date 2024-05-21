import java.util.Properties

@Suppress("DSL_SCOPE_VIOLATION") plugins {
	alias(libs.plugins.android.application).apply(false)
	alias(libs.plugins.android.library).apply(false)
	alias(libs.plugins.android.test).apply(false)
	alias(libs.plugins.android.lint).apply(false)

	alias(libs.plugins.jetbrains.kotlin.android).apply(false)
	alias(libs.plugins.jetbrains.kotlin.jvm).apply(false)
	alias(libs.plugins.jetbrains.kotlin.parcelize).apply(false)

	alias(libs.plugins.jetbrains.kotlin.kapt).apply(false)
	alias(libs.plugins.devtools.ksp).apply(false)

	alias(libs.plugins.google.services).apply(false)
	alias(libs.plugins.firebase.crashlytics).apply(false)
	alias(libs.plugins.firebase.perf).apply(false)

	alias(libs.plugins.dagger.hilt).apply(false)

	alias(libs.plugins.androidx.baseline.profile).apply(false)

	alias(libs.plugins.android.junit).apply(false)
}

apply(projects.dependencyManagement.dependencyProject.file("build-helper.gradle"))

val localProps = Properties()
val localPropsFile = rootProject.file("local.properties")
if (localPropsFile.exists()) {
	localPropsFile.inputStream().use { localProps.load(it) }

	if (localProps["isMinificationEnabled"] == null) {
		localProps.setProperty("isMinificationEnabled", "true")
		localPropsFile.writer().use { localProps.store(it, null) }
	}
} else {
	localProps.setProperty("isMinificationEnabled", "true")
	localPropsFile.writer().use { localProps.store(it, "Local Properties") }
}
