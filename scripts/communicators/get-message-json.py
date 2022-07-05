import sys
import json

def main():
    type = sys.argv[1]
    if (type == 'release'):
        getReleaseJson()
    elif (type == 'list'):
        getPrListJson()
    else:
        getStandardJson()    

# For JSON related to Release and Beta workflow
def getReleaseJson():
    version_name = sys.argv[2]
    changelogs = sys.argv[3].replace("#", "")
    size_difference = sys.argv[4]
    hide_dev_info = sys.argv[5]

    if (hide_dev_info == 'true'):
        changelogs = getRefinedChangelogs(changelogs)

    content_dict = {
        "type": "AdaptiveCard",
        "body": [
            {
                "type": "TextBlock",
                "size": "Large",
                "weight": "Bolder",
                "text": "Published a new " + getReleaseType(version_name),
                "wrap": "true",
                "fontType": "Default"
            },
            {
                "type": "TextBlock",
                "text": changelogs,
                "wrap": "true",
                "separator": "true"
            },
            {
                "type": "FactSet",
                "facts": [
                    {
                        "title": "Platform",
                        "value": "Android"
                    },
                    {
                        "title": "App type",
                        "value": "Consumer"
                    },
                    {
                        "title": "Size difference",
                        "value": getSizeDifference(int(size_difference))
                    }
                ],
                "separator": "true"
            }
        ],
        "actions": [
            {
                "type": "Action.OpenUrl",
                "title": "View on GitHub",
                "url": "https://github.com/grofers/Android/releases/tag/" + version_name,
                "style": "positive"
            }
        ],
        "$schema": "http://adaptivecards.io/schemas/adaptive-card.json",
        "version": "1.3"
    }
    addMetaData(content_dict)

# For JSON related to Next/Backend dependent PRs, Stale PRs workflows
def getPrListJson():
    body = sys.argv[2].split('\\n')
    title = body[0]
    subtitle = body[1]
    list = body[2]

    content_dict = getTitleDict(title, subtitle, list)
    addMetaData(content_dict)

# For JSON related to rest of the textual data like firebase url, roll updates
def getStandardJson():
    body = sys.argv[2].split('\\n')
    title = body[0]
    # If there's no title of the message
    if (len(body) == 1):
        content_dict = getTitleDict(title)
    else:
        content = body[1]
        content_dict = getTitleDict(title, content)
    addMetaData(content_dict)


def getTitleDict(title, subtitle = "", list = ""):
    title_dict = {
        "type": "AdaptiveCard",
        "body": [
            {
                "type": "TextBlock",
                "size": "Medium",
                "weight": "Bolder",
                "text": title,
                "wrap": "true",
                "separator": "true"
            }
        ],
        "$schema": "http://adaptivecards.io/schemas/adaptive-card.json",
        "version": "1.3"
    }
    if (len(subtitle) != 0):
        title_dict['body'].append(
            {
                "type": "TextBlock",
                "text": subtitle,
                "wrap": "true",
                "isSubtle": "true"
            }
        )
    if (len(list) != 0):
        title_dict['body'].append(
            {
                "type": "TextBlock",
                "text": list,
                "wrap": "true"
            }
        )
    return title_dict


# Adds meta data for teams API
def addMetaData(contentData):
    meta_dict = {
        "type": "message",
        "attachments": [
            {
                "contentType": "application/vnd.microsoft.card.adaptive",
                "contentUrl": "null",
                "content": contentData
            }
        ]
    }
    print(json.dumps(meta_dict))

# To check if prod or beta release
def getReleaseType(versionName):
    if (versionName.count('.') == 2):
        return "release - " + versionName
    else:
        return "beta - " + versionName    

# To format changelogs and remove irrelevant data (PR author, number)
def getRefinedChangelogs(changelogs):
    relevantLogs = ""
    changeLines = changelogs.splitlines()
    for change in changeLines:
        formattedText = change[:change.rfind('@')]
        relevantLogs += formattedText + "\n"
    return relevantLogs    

def getSizeDifference(size_bytes):
    if (abs(size_bytes) > 1024):
        return str(round(size_bytes/1024, 2)) + " KB"
    else:
        return str(size_bytes) + " bytes"

if __name__ == '__main__':
    main()