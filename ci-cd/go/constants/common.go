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
)

type EnvironmentVariables string

const (
	APK_SIZE EnvironmentVariables = "PROD_APK_SIZE"
)

type RequestType string

const (
	GET    RequestType = "GET"
	POST   RequestType = "POST"
	PATCH  RequestType = "PATCH"
	DELETE RequestType = "DELETE"
)
