package main

import (
	"constants"
	"fmt"
	"github.com/slack-go/slack"
	"strings"
	"utils"
)

var comparableVariant = func() constants.BuildVariant {
	switch Track {
	case constants.BETA:
		return constants.BetaRelease
	default:
		return constants.NormalRelease
	}
}

func loadEnvFromGitHub() {
	GithubToken = utils.GetEnv(envGithubToken)
	Repository = utils.GetEnv(envRepository)
	Track = constants.ReleaseTrack(utils.GetEnv(envTrack))
	Operation = OperationType(utils.GetEnv(envOperation))
	ThreadID = utils.GetEnv(envReleasePlanThreadID)
	RootDir = utils.GetEnv(envRootDir)

}

func getBuildSize(model ReleaseWrapper, track constants.ReleaseTrack) *BuildSize {
	switch track {
	case constants.PROD:
		return utils.GetPointer(model.Prod)
	case constants.BETA:
		return utils.GetPointer(model.Beta)
	case constants.LIT:
		return utils.GetPointer(model.Lit)
	default:
		return nil
	}
}

func determineAlertLevel(percentageChange float64) alertLevel {
	switch {
	case percentageChange >= criticalThreshold*100:
		return critical
	case percentageChange >= alertThreshold*100:
		return alert
	case percentageChange >= warningThreshold*100:
		return warning
	default:
		return none
	}
}

func getPreviousSize(sizes *BuildSize, variant constants.BuildVariant) float64 {
	if sizes == nil {
		return 0
	}

	sizeStr := getSizeForVariant(sizes, variant)
	sizeInt, err := utils.ConvertStringToInt64(sizeStr)
	if err != nil {
		return unsetSize
	}
	return utils.ConvertBytesTo(sizeInt, utils.KB)
}

func getSizeForVariant(sizes *BuildSize, variant constants.BuildVariant) string {
	switch variant {
	case constants.DevDebug:
		return sizes.DevDebug
	case constants.DevRelease:
		return sizes.DevRelease
	case constants.NormalRelease:
		return sizes.NormalRelease
	case constants.BetaRelease:
		return sizes.BetaRelease
	default:
		return "0"
	}
}

func updateBuildSize(filesByVariant map[constants.BuildVariant]utils.FileInfo) BuildSize {
	newBuildSize := BuildSize{}
	variants := []constants.BuildVariant{constants.DevDebug, constants.DevRelease, constants.NormalRelease, constants.BetaRelease}

	for _, variant := range variants {
		file, exists := filesByVariant[variant]
		newSizeKB := 0.0
		if exists {
			newSizeKB = utils.ConvertBytesTo(file.Size, utils.KB)
		}
		setSizeForVariant(&newBuildSize, variant, fmt.Sprintf("%f", newSizeKB))
	}
	return newBuildSize
}

func setSizeForVariant(size *BuildSize, variant constants.BuildVariant, newSize string) {
	switch variant {
	case constants.DevDebug:
		size.DevDebug = newSize
	case constants.DevRelease:
		size.DevRelease = newSize
	case constants.NormalRelease:
		size.NormalRelease = newSize
	case constants.BetaRelease:
		size.BetaRelease = newSize
	}
}

func performOperation(filesByVariant map[constants.BuildVariant]utils.FileInfo, existingSize ReleaseWrapper) {
	normalFile, ok := filesByVariant[comparableVariant()]
	if !ok {
		fmt.Println(fmt.Sprintf(logNoDefaultReleaseFound, comparableVariant()))
		return
	}

	previousNormal := getPreviousSize(getBuildSize(existingSize, Track), comparableVariant())
	if previousNormal == unsetSize {
		fmt.Printf(logNoPreviousSize, comparableVariant())
		return
	}

	currentNormalKB := utils.ConvertBytesTo(normalFile.Size, utils.KB)
	normalPercentage := ((currentNormalKB - previousNormal) / previousNormal) * 100
	alertLevel := determineAlertLevel(normalPercentage)

	switch Operation {
	case sendMessage:
		sendMessageOperation(filesByVariant, existingSize, alertLevel)
	case updateVariable:
		updateVariableOperation(filesByVariant, existingSize)
	case evaluate:
		//TODO : Add support to block PlayStore release
		fmt.Printf(logExceededThreshold, alertLevel != none)
	}
}

func updateVariableOperation(filesByVariant map[constants.BuildVariant]utils.FileInfo, existingSize ReleaseWrapper) {
	newBuildSize := updateBuildSize(filesByVariant)
	switch Track {
	case constants.PROD:
		existingSize.Prod = newBuildSize
	case constants.BETA:
		existingSize.Beta = newBuildSize
	case constants.LIT:
		existingSize.Lit = newBuildSize
	}

	sizeUpdate, _ := utils.ConvertToString(existingSize)
	if err := utils.UpdateRepoVariable(GithubToken, Repository, constants.APK_SIZE, sizeUpdate); err != nil {
		panic(err)
	}
}

func sendMessageOperation(filesByVariant map[constants.BuildVariant]utils.FileInfo, existingSize ReleaseWrapper, alertLevel alertLevel) {
	blocks := []slack.Block{
		slack.NewDividerBlock(),
		slack.NewSectionBlock(slack.NewTextBlockObject(slack.MarkdownType, messageSubtitleTemplate, false, false), nil, nil),
	}
	variants := []constants.BuildVariant{
		comparableVariant(),
		constants.DevDebug,
		constants.DevRelease,
	}
	for _, variant := range variants {
		file, exists := filesByVariant[variant]
		currentSizeKB := 0.0
		currentSizeMB := 0.0
		if exists {
			currentSizeMB = utils.ConvertBytesTo(file.Size, utils.MB)
			currentSizeKB = utils.ConvertBytesTo(file.Size, utils.KB)
		}
		prevSizeMB := getPreviousSize(getBuildSize(existingSize, Track), variant)
		prevSizeKB := getPreviousSize(getBuildSize(existingSize, Track), variant)
		diff := currentSizeKB - prevSizeKB
		fieldText := fmt.Sprintf(messageTemplate, variant, currentSizeMB, prevSizeMB, diff)
		blocks = append(blocks, slack.NewSectionBlock(slack.NewTextBlockObject(slack.MarkdownType, fieldText, false, false), nil, nil))
	}
	blocks = append(blocks, slack.NewDividerBlock())
	if _, err := utils.SendSlackMessage(slackMessageTitle, constants.AndroidTechChannelID, blocks, getThreadID()); err != nil {
		panic(err)
	}
}

func getThreadID() string {
	parts := strings.Split(ThreadID, "#")
	if len(parts) > 1 {
		return parts[1]
	}
	return ""
}

func determineVariant(fileName string) constants.BuildVariant {
	switch {
	case strings.Contains(fileName, "dev-debug"):
		return constants.DevDebug
	case strings.Contains(fileName, "dev-release"):
		return constants.DevRelease
	case strings.Contains(fileName, "normal-release"):
		return constants.NormalRelease
	case strings.Contains(fileName, "beta-release"):
		return constants.BetaRelease
	default:
		return ""
	}
}
