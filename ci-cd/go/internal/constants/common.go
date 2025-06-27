package constants

type ReleaseTrack string

const (
	BETA ReleaseTrack = "beta"
	PROD ReleaseTrack = "prod"
	LIT  ReleaseTrack = "lit"
)

type BuildVariant string

const (
	DevDebug      BuildVariant = "dev-debug"
	DevRelease    BuildVariant = "dev-release"
	NormalRelease BuildVariant = "normal-release"
	BetaRelease   BuildVariant = "beta-release"
)

type ChannelId string

const (
	AndroidTechChannelID    ChannelId = "C03RY0YAFLN"
	AndroidReleaseChannelID ChannelId = "C03U8A4MQ5B"
	AndroidTestingChannelID ChannelId = "C04P3TGPYL8"
	AndroidLITChannelID     ChannelId = "C04CQCJMVT4"
	DroidDevsChannelID      ChannelId = "C04AY2FPP7D"
)

type SubTeamID string

const (
	AndroidOnCall SubTeamID = "S03SQGBR11R" // bl-android-oncall
)

type EnvironmentVariables string

const (
	ApkSize EnvironmentVariables = "PROD_APK_SIZE"
)

type RequestType string

const (
	GET    RequestType = "GET"
	POST   RequestType = "POST"
	PATCH  RequestType = "PATCH"
	DELETE RequestType = "DELETE"
)

const (
	EnvGithubToken         = "GITHUB_TOKEN"
	EnvRepository          = "REPOSITORY"
	EnvTrack               = "TRACK"
	EnvOperation           = "OPERATION"
	EnvReleasePlanThreadID = "RELEASE_PLAN_THREAD_ID"
	EnvRootDir             = "ROOT_DIR"
)
