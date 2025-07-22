import java.util.Properties

plugins {
	alias(pluginlibs.plugins.blinkit.root)
}

blinkitRoot {
	platformDependency = setOf(projects.dependencyManagement)
}

blinkitCodeAnalysis {
	customLintRulesDependency = setOf(projects.lint.rules)

	detektIgnoredBuildTypes = listOf(
		"debug",
		"baselineProfile",
		"benchmarkRelease",
		"nonMinifiedRelease",
		"nonMinifiedBaselineProfile",
		"benchmarkBaselineProfile"
	)
	detektIgnoredFlavors = listOf("dev", "lit", "beta")
	customDetektRulesDependency = setOf(projects.detekt.rules)
}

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
