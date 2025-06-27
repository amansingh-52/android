package build_size

type OperationType string

const (
	sendMessage    OperationType = "SEND_MESSAGE"
	updateVariable OperationType = "UPDATE_VARIABLE"
	evaluate       OperationType = "EVALUATE"
)

const (
	downloadSubPath  = "/archives/"
	pattern          = `.*\.apk$`
	slackRedirection = "https://z.slack.com/archives/%s/%s"
)

const (
	logNoPreviousSize    = "No previous size recorded for variant: %s\n"
	logSlackAlertMessage = "Size difference: %f KB\n"
)

const (
	slackMessageTitle       = "*\U0001F4CA APK SIZE REPORT*"
	messageSubtitleTemplate = "\U0001F4CC VARIANT DETAILS:"
	messageTemplate         = "* %s:*\n\n *Current:* %.2f MB  \n *Previous:* %.2f MB  \n *Diff:* %.2f KB\n"
	messageTemplateAlert    = "* %s:*\n\n *Current:* %.2f MB  \n *Previous:* %.2f MB  \n *Diff:* %.2f KB ‼️\n"

	slackAlertTitle      = "🔴 Significant change in apk size in latest branch cut"
	slackIncreaseMessage = "APK size increased by %.2f KB"
	slackDecreaseMessage = "APK size decreased by %.2f KB"

	goToThread = "Go to Thread"
)

const (
	unsetSize = -1
)

const (
	sizeThresholdPercentage = 0.05
)
