package utils

import (
	"encoding/json"
	"fmt"
	"github.com/slack-go/slack"
	"log"
	"os"
	"utils/internal/constants"
)

const SlackMarkdown = "mrkdwn"

const TagSubTeamTemplate = "<!subteam^%s>"

const (
	ButtonTypePlainText = "plain_text"

	ButtonStylePrimary = "primary"
)

func SendSlackMessage(title string, channel constants.ChannelId, blocks []slack.Block, threadTS string) (string, error) {
	api := slack.New(os.Getenv("SLACK_BOT_TOKEN"))

	introBlock := slack.NewSectionBlock(&slack.TextBlockObject{
		Type: slack.MarkdownType,
		Text: title,
	}, nil, nil)

	var finalBlocks []slack.Block

	finalBlocks = append(finalBlocks, introBlock)
	if len(blocks) > 0 {
		finalBlocks = append(finalBlocks, blocks...)
	}

	msgOptions := []slack.MsgOption{
		slack.MsgOptionBlocks(finalBlocks...),
		slack.MsgOptionPostMessageParameters(slack.PostMessageParameters{
			Markdown:        true,
			ThreadTimestamp: threadTS,
		}),
	}

	payload, err := json.MarshalIndent(finalBlocks, "", "  ")
	if err != nil {
		log.Printf("Failed to marshal message payload: %v\n", err)
	} else {
		log.Println("Slack message payload:\n", string(payload))
	}

	channelID, timestamp, _, err := api.SendMessage(string(channel), msgOptions...)
	if err != nil {
		return "", fmt.Errorf("failed to send message: %v", err)
	}

	log.Println(fmt.Sprintf("Message sent, ChannelID: %s timestamp: %s", channelID, timestamp))

	return timestamp, nil
}

func CreatePrimaryButtonActionBlock(buttonText, url string) slack.Block {
	button := slack.NewButtonBlockElement(
		"", // actionID (can be empty if using URL)
		"", // value (optional)
		slack.NewTextBlockObject(ButtonTypePlainText, buttonText, false, false),
	)
	button.URL = url
	button.Style = ButtonStylePrimary

	return slack.NewActionBlock("", button)
}

func ChunkTasks(tasks []*slack.OptionBlockObject, size int) [][]*slack.OptionBlockObject {
	var chunks [][]*slack.OptionBlockObject
	for size < len(tasks) {
		tasks, chunks = tasks[size:], append(chunks, tasks[0:size])
	}
	chunks = append(chunks, tasks)
	return chunks
}
