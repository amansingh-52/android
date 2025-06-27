package build_size

import (
	"encoding/json"
	"fmt"
	"path/filepath"
	"strings"
	"utils/internal/constants"
	"utils/internal/utils"

	"github.com/slack-go/slack"
)

type Configuration struct {
	GithubToken string
	Repository  string
	Track       constants.ReleaseTrack
	Operation   OperationType
	ThreadID    string
	RootDir     string
}

type Service struct {
	config *Configuration
}

type SlackService struct {
	config *Configuration
}

func ExecuteOperation(config *Configuration) error {

	buildSizeService := newBuildSizeService(config)

	apkSizeVariable, err := utils.GetRepoVariable(config.GithubToken, config.Repository, constants.ApkSize)
	if err != nil {
		fmt.Printf("Error getting APK size variable: %v\n", err)
		return err
	}

	var existingSize ReleaseWrapper
	if err := json.Unmarshal([]byte(apkSizeVariable.Value), &existingSize); err != nil {
		fmt.Printf("Error unmarshalling APK size: %v\n", err)
		return err
	}

	filesByVariant, err := getFilesByVariant(config.RootDir)
	if err != nil {
		fmt.Printf("Error processing files: %v\n", err)
		return err
	}

	return buildSizeService.performOperation(filesByVariant, existingSize)
}

func NewConfiguration() *Configuration {
	return &Configuration{
		GithubToken: utils.GetEnv(constants.EnvGithubToken),
		Repository:  utils.GetEnv(constants.EnvRepository),
		Track:       constants.ReleaseTrack(utils.GetEnv(constants.EnvTrack)),
		Operation:   OperationType(utils.GetEnv(constants.EnvOperation)),
		ThreadID:    utils.GetEnv(constants.EnvReleasePlanThreadID),
		RootDir:     utils.GetEnv(constants.EnvRootDir),
	}
}

func newBuildSizeService(config *Configuration) *Service {
	return &Service{config: config}
}

func newSlackService(config *Configuration) *SlackService {
	return &SlackService{config: config}
}

func (c *Configuration) getComparableVariant() constants.BuildVariant {
	switch c.Track {
	case constants.BETA:
		return constants.BetaRelease
	default:
		return constants.NormalRelease
	}
}

func (bs *Service) getBuildSizeForTrack(model ReleaseWrapper, track constants.ReleaseTrack) *BuildSize {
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

func (bs *Service) getPreviousSize(sizes *BuildSize, variant constants.BuildVariant) float64 {
	if sizes == nil {
		return 0
	}

	sizeStr := bs.getSizeForVariant(sizes, variant)
	sizeFloat, err := utils.ConvertStringToFloat64(sizeStr)
	if err != nil {
		return unsetSize
	}
	return sizeFloat
}

func (bs *Service) getSizeForVariant(sizes *BuildSize, variant constants.BuildVariant) string {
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

func (bs *Service) updateBuildSize(filesByVariant map[constants.BuildVariant]utils.FileInfo) BuildSize {
	newBuildSize := BuildSize{}
	variants := []constants.BuildVariant{
		constants.DevDebug,
		constants.DevRelease,
		constants.NormalRelease,
		constants.BetaRelease,
	}

	for _, variant := range variants {
		file, exists := filesByVariant[variant]
		newSizeKB := 0.0
		if exists {
			newSizeKB = utils.ConvertBytesTo(file.Size, utils.KB)
		}
		bs.setSizeForVariant(&newBuildSize, variant, fmt.Sprintf("%f", newSizeKB))
	}
	return newBuildSize
}

func (bs *Service) setSizeForVariant(size *BuildSize, variant constants.BuildVariant, newSize string) {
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

func (bs *Service) performOperation(filesByVariant map[constants.BuildVariant]utils.FileInfo, existingSize ReleaseWrapper) error {
	buildSize := bs.getBuildSizeForTrack(existingSize, bs.config.Track)
	previousNormal := bs.getPreviousSize(buildSize, bs.config.getComparableVariant())

	if previousNormal == unsetSize {
		fmt.Printf(logNoPreviousSize, bs.config.getComparableVariant())
		return nil
	}

	switch bs.config.Operation {
	case sendMessage:
		return bs.handleSendMessageOperation(filesByVariant, existingSize)
	case updateVariable:
		return bs.handleUpdateVariableOperation(filesByVariant, existingSize)
	case evaluate:
		return bs.handleEvaluateOperation(filesByVariant, existingSize)
	default:
		return fmt.Errorf("unknown operation: %v", bs.config.Operation)
	}
}

func (bs *Service) handleUpdateVariableOperation(filesByVariant map[constants.BuildVariant]utils.FileInfo, existingSize ReleaseWrapper) error {
	newBuildSize := bs.updateBuildSize(filesByVariant)

	switch bs.config.Track {
	case constants.PROD:
		existingSize.Prod = newBuildSize
	case constants.BETA:
		existingSize.Beta = newBuildSize
	case constants.LIT:
		existingSize.Lit = newBuildSize
	}

	sizeUpdate, err := utils.ConvertToString(existingSize)
	if err != nil {
		return fmt.Errorf("failed to convert size to string: %w", err)
	}

	if err := utils.UpdateRepoVariable(bs.config.GithubToken, bs.config.Repository, constants.ApkSize, sizeUpdate); err != nil {
		return fmt.Errorf("failed to update repo variable: %w", err)
	}

	return nil
}

func (bs *Service) handleSendMessageOperation(filesByVariant map[constants.BuildVariant]utils.FileInfo, existingSize ReleaseWrapper) error {
	slackService := newSlackService(bs.config)

	isThresholdExceeded := false
	buildSize := bs.getBuildSizeForTrack(existingSize, bs.config.Track)
	previousSize := bs.getPreviousSize(buildSize, bs.config.getComparableVariant())

	if file, exists := filesByVariant[bs.config.getComparableVariant()]; exists {
		currentSize := utils.ConvertBytesTo(file.Size, utils.KB)
		difference := currentSize - previousSize
		absDifference := difference
		if absDifference < 0 {
			absDifference = -absDifference
		}

		threshold := previousSize * sizeThresholdPercentage
		if absDifference > threshold {
			isThresholdExceeded = true
			if err := slackService.checkAndSendThresholdAlert(difference); err != nil {
				return fmt.Errorf("failed to send threshold alert: %w", err)
			}
		} else {
			fmt.Printf(logSlackAlertMessage, difference)
		}
	}

	if err := slackService.sendBuildSizeMessage(filesByVariant, existingSize, isThresholdExceeded); err != nil {
		return fmt.Errorf("failed to send build size message: %w", err)
	}

	return nil
}

func (bs *Service) handleEvaluateOperation(filesByVariant map[constants.BuildVariant]utils.FileInfo, existingSize ReleaseWrapper) error {
	buildSize := bs.getBuildSizeForTrack(existingSize, bs.config.Track)
	previousSize := bs.getPreviousSize(buildSize, bs.config.getComparableVariant())

	file, exists := filesByVariant[bs.config.getComparableVariant()]
	if !exists {
		fmt.Printf("No file found for variant %s, setting threshold_exceeded=false\n", bs.config.getComparableVariant())
		return utils.SetGitHubOutput("threshold_exceeded", "false")
	}

	currentSize := utils.ConvertBytesTo(file.Size, utils.KB)
	difference := currentSize - previousSize
	absDifference := difference
	if absDifference < 0 {
		absDifference = -absDifference
	}

	threshold := previousSize * sizeThresholdPercentage
	thresholdExceeded := absDifference > threshold

	fmt.Printf("Current size: %.2f KB, Previous size: %.2f KB, Difference: %.2f KB, Threshold (5%%): %.2f KB\n",
		currentSize, previousSize, difference, threshold)
	fmt.Printf("Threshold exceeded: %t\n", thresholdExceeded)

	return utils.SetGitHubOutput("threshold_exceeded", fmt.Sprintf("%t", thresholdExceeded))
}

func (ss *SlackService) sendBuildSizeMessage(filesByVariant map[constants.BuildVariant]utils.FileInfo, existingSize ReleaseWrapper, exceeded bool) error {
	blocks := ss.createBuildSizeBlocks(filesByVariant, existingSize, exceeded)

	_, err := utils.SendSlackMessage(slackMessageTitle, constants.AndroidTechChannelID, blocks, ss.getThreadID())
	if err != nil {
		return fmt.Errorf("failed to send slack message: %w", err)
	}

	return nil
}

func (ss *SlackService) createBuildSizeBlocks(filesByVariant map[constants.BuildVariant]utils.FileInfo, existingSize ReleaseWrapper, exceeded bool) []slack.Block {
	buildSizeService := newBuildSizeService(ss.config)

	var blocks []slack.Block

	blocks = append(blocks,
		slack.NewDividerBlock(),
		slack.NewSectionBlock(slack.NewTextBlockObject(slack.MarkdownType, messageSubtitleTemplate, false, false), nil, nil),
	)

	variants := []constants.BuildVariant{
		ss.config.getComparableVariant(),
		constants.DevDebug,
		constants.DevRelease,
	}

	for _, variant := range variants {
		block := ss.createVariantBlock(variant, filesByVariant, existingSize, buildSizeService, exceeded)
		blocks = append(blocks, block)
	}

	blocks = append(blocks, slack.NewDividerBlock())
	return blocks
}

func (ss *SlackService) createVariantBlock(variant constants.BuildVariant, filesByVariant map[constants.BuildVariant]utils.FileInfo, existingSize ReleaseWrapper, buildSizeService *Service, exceeded bool) slack.Block {
	file, exists := filesByVariant[variant]
	currentSizeKB := 0.0
	currentSizeMB := 0.0

	if exists {
		currentSizeKB = utils.ConvertBytesTo(file.Size, utils.KB)
		currentSizeMB = utils.ConvertBytesTo(file.Size, utils.MB)
	}

	buildSize := buildSizeService.getBuildSizeForTrack(existingSize, ss.config.Track)
	prevSizeKB := buildSizeService.getPreviousSize(buildSize, variant)
	prevSizeMB := utils.ConvertKBtoMB(prevSizeKB)
	diffKB := currentSizeKB - prevSizeKB

	template := messageTemplate

	if ss.config.getComparableVariant() == variant && exceeded {
		template = messageTemplateAlert
	}

	fieldText := fmt.Sprintf(template, variant, currentSizeMB, prevSizeMB, diffKB)
	return slack.NewSectionBlock(slack.NewTextBlockObject(slack.MarkdownType, fieldText, false, false), nil, nil)
}

func (ss *SlackService) checkAndSendThresholdAlert(difference float64) error {
	return ss.sendThresholdAlert(difference)
}

func (ss *SlackService) sendThresholdAlert(difference float64) error {
	var message string
	if difference > 0 {
		message = fmt.Sprintf(slackIncreaseMessage, difference)
	} else {
		message = fmt.Sprintf(slackDecreaseMessage, -difference)
	}

	blocks := []slack.Block{
		slack.NewSectionBlock(slack.NewTextBlockObject(slack.MarkdownType, message, false, false), nil, nil),
		slack.NewSectionBlock(slack.NewTextBlockObject(slack.MarkdownType, fmt.Sprintf(utils.TagSubTeamTemplate, constants.AndroidOnCall), false, false), nil, nil),
		ss.createGoToThreadActionBlock(),
	}

	_, err := utils.SendSlackMessage(slackAlertTitle, constants.DroidDevsChannelID, blocks, "")
	if err != nil {
		return fmt.Errorf("failed to send threshold alert: %w", err)
	}

	return nil
}

func (ss *SlackService) createGoToThreadActionBlock() slack.Block {
	threadURL := fmt.Sprintf(slackRedirection, constants.AndroidTechChannelID, ss.getThreadID())
	return utils.CreatePrimaryButtonActionBlock(goToThread, threadURL)
}

func (ss *SlackService) getThreadID() string {
	parts := strings.Split(ss.config.ThreadID, "#")
	if len(parts) > 1 {
		return parts[1]
	}
	return ""
}

func getFilesByVariant(rootDir string) (map[constants.BuildVariant]utils.FileInfo, error) {
	fullRootDir := filepath.Join(rootDir, downloadSubPath)

	files, err := utils.ListFilesMatchingPattern(fullRootDir, pattern)
	if err != nil {
		return nil, fmt.Errorf("error listing files: %w", err)
	}

	filesByVariant := make(map[constants.BuildVariant]utils.FileInfo)
	for _, file := range files {
		variant := utils.DetermineVariantFromFileName(file.Name)
		if variant != "" {
			filesByVariant[variant] = file
		}
	}

	if len(filesByVariant) == 0 {
		return nil, fmt.Errorf("no files found matching pattern in directory: %s", fullRootDir)
	}

	return filesByVariant, nil
}
