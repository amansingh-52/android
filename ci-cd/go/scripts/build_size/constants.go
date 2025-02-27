package main

type OperationType string

const (
	sendMessage    OperationType = "SEND_MESSAGE"
	updateVariable OperationType = "UPDATE_VARIABLE"
	evaluate       OperationType = "EVALUATE"
)

const (
	downloadSubPath = "/archives/"
	pattern         = `.*\.apk$`
)

const (
	warningThreshold  = 0.05 // 5%
	alertThreshold    = 0.10 // 10%
	criticalThreshold = 0.20 // 20%
)

type alertLevel string

const (
	critical alertLevel = "CRITICAL"
	alert    alertLevel = "ALERT"
	warning  alertLevel = "WARNING"
	none     alertLevel = "NONE"
)

const (
	// Log messages
	logNoDefaultReleaseFound = "No %s file found, skipping operation."
	logNoPreviousSize        = "No previous size recorded for variant: %s\n"
	logExceededThreshold     = "IsExceeded: %t\n"
)

const (
	// GitHub environment variables
	envGithubToken         = "GITHUB_TOKEN"
	envRepository          = "REPOSITORY"
	envTrack               = "TRACK"
	envOperation           = "OPERATION"
	envReleasePlanThreadID = "RELEASE_PLAN_THREAD_ID"
	envRootDir             = "ROOT_DIR"
)

const (
	// Slack message title
	slackMessageTitle       = "*\U0001F4CA APK SIZE REPORT*"
	messageSubtitleTemplate = "\U0001F4CC VARIANT DETAILS:"
	messageTemplate         = "* %s:*\n\n *Current:* %.2f MB  \n *Previous:* %.2f MB  \n *Diff:* %.2f KB\n"
)

const (
	unsetSize = -1
)
