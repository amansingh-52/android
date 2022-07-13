import sys
import json

TYPE_RELEASE = 'release'
TYPE_FIREBASE = 'firebase'
TYPE_LIST = 'list'
def main():
    type = sys.argv[1]
    if (type == TYPE_RELEASE or type == TYPE_FIREBASE):
        getReleaseJson(type)
    else:
        getStandardJson()    

# For JSON related to Release and Beta workflow
def getReleaseJson(type: str):
    version_name = sys.argv[2]
    changelogs = sys.argv[3]
    hide_dev_info = sys.argv[4]

    if (hide_dev_info == 'true'):
        hide_dev_info = True
    else:
        hide_dev_info = False

    changelogs = getRefinedChangelogs(changelogs, hide_dev_info)
    message = None
    if (type == TYPE_FIREBASE):
	    message = "New release available on firebase " + getReleaseType(version_name)
    else:
	    message = "Published a new " + getReleaseType(version_name)

    content_dict = {
        "blocks": [
            {
                "type": "header",
                "text": {
                    "type": "plain_text",
                    "text": message
                }
		    },
            getDivider()
        ]
    }

    for log in changelogs:
        content_dict["blocks"].append(log)

    content_dict["blocks"].append(getDivider())
    content_dict["blocks"].append(newSection("*Platform:* Android"))
    content_dict["blocks"].append(newSection("*App type:* Fitso"))
    if (type == TYPE_FIREBASE):
        firebase_url = sys.argv[5]
        content_dict["blocks"].append(newSection("*Url:* "+firebase_url))

    print(json.dumps(content_dict))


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
    print(json.dumps(content_dict))

def getDivider():
    return { "type": "divider" }

def getTitleDict(title, subtitle = "", list = ""):
    title_dict = {
        "blocks": [
            {
                "type": "header",
                "text": {
                    "type": "plain_text",
                    "text": title
                }
		    }
        ]
    }

    if (len(subtitle) != 0):
        title_dict['blocks'].append(newSection(subtitle))
    if (len(list) != 0):
        title_dict['blocks'].append(getDivider())
        title_dict['blocks'].append(listToBulletPoints(list))
    return title_dict

# To check if prod or beta release
def getReleaseType(versionName):
    if (versionName.count('.') == 2):
        return "release - " + versionName
    else:
        return "beta - " + versionName    

# To format changelogs and remove irrelevant data (PR author, number)
def getRefinedChangelogs(changelogs, hideDev):
    relevantLogs = list()
    formattedText = listToBulletPoints(changelogs.strip(), hideDev)
    relevantLogs.append(formattedText)
    return relevantLogs    

def listToBulletPoints(dataList, hideDev = False):
    formattedDataList = list()
    for data in dataList.split("\n"):
        data = data.strip()
        if (data.startswith("- ")):
            if (hideDev):
                prInfo = data[2:data.rfind("@")]
                formattedDataList.append(
                {
                    "type": "rich_text_section",
                    "elements": [
                        {
                            "type": "text",
                            "text": prInfo
                        }
                    ]
                }
            )
            else:
                pos = data.rfind("#")
                prLink = data[data.rfind("https://"):len(data) - 1]
                prNum = prLink[prLink.rfind("/") + 1:]
                prInfo = data[2:pos - 2]

                formattedDataList.append(
                {
                    "type": "rich_text_section",
                    "elements": [
                        {
                            "type": "text",
                            "text": prInfo
                        },
                        {
                            "type": "link",
                            "text": "(#{0})".format(prNum),
                            "url": prLink
                        }
                    ]
                }
            )

    return getBullets(formattedDataList)

def getBullets(dataList):
    bullets = {
      "type": "rich_text",
      "elements": [
        {
          "type": "rich_text_list",
          "elements": dataList,
          "style": "bullet",
          "indent": 1
        }
      ]
    }
    return bullets

def newSection(text, isBold = False, isItalics = False):
    if (isBold):
        text = "*{0}*".format(text)

    if (isItalics):
        text = "_{0}_".format(text)

    section = {
        "type": "section",
        "text": {
            "type": "mrkdwn",
            "text": "{0}".format(text)
        }
	}
    return section

def getSizeDifference(size_bytes):
    if (abs(size_bytes) > 1024):
        return str(round(size_bytes/1024, 2)) + " KB"
    else:
        return str(size_bytes) + " bytes"

if __name__ == '__main__':
    main()