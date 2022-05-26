import datetime
import re
import sys

import requests

BASE_URL = "https://api.github.com/graphql"

prInfoQuery = """
query($owner: String!, $repo: String!, $prNumber: Int!) {
  repository(name: $repo, owner: $owner) {
    pullRequest(number: $prNumber) {
      author {
        ... on User {
          email
          name
        }
      }
      body
      title
    }
  }
}
"""


def parseAirportBody(body):
    checkForAirport = False
    currentSection = ""
    changes = list()
    changelogs = list()
    configs = dict()
    appInfo = dict()
    libInfo = dict()

    for line in body.splitlines():
        if (checkForAirport == False and "Airport" in line.strip()):
            checkForAirport = True
        elif (checkForAirport):
            if (line.strip().startswith("### ")):
                currentSection = line.strip().replace('### ', '')
            elif (line.strip().startswith('- ')):
                data = line.strip()[2:]
                if (currentSection == 'Overview'):
                    changes.append(data)
                elif (currentSection == 'App info'):
                    info = data.split(':', 1)
                    if (len(info[1]) != 0):
                        appInfo[info[0]] = info[1].strip()
                    else:
                        stopOnError("App info data is incomplete.")
                elif (currentSection == 'Build configurations'):
                    config = data.split(':', 1)
                    if (len(config[1]) != 0):
                        configs[config[0]] = config[1].strip()
                    else:
                        stopOnError("Build config is incomplete.")
                elif (currentSection == 'Library configurations'):
                    libs = data.split(':', 1)
                    if (len(libs[1]) != 0):
                        libInfo[libs[0]] = libs[1].strip()
                    else:
                        stopOnError("Lib config is incomplete")

    if (len(changes) == 0 and len(configs) == 0 and len(appInfo) != 2):
        stopOnError("PR data is incomplete.")

    changelogs.append({
        "changes": changes,
        "created_timestamp": datetime.datetime.now()
    })
    return changelogs, configs, appInfo, libInfo


def getPrInfo(repoName, prNumber, token):
    try:
        repoInfo = repoName.split('/')
        inputVariables = {
            "owner": repoInfo[0],
            "repo": repoInfo[1],
            "prNumber": int(prNumber)
        }
        headers = {"Authorization": "token " + token}
        prRequest = requests.post(
            BASE_URL,
            json={'query': prInfoQuery, 'variables': inputVariables},
            headers=headers)

        if prRequest.status_code == 200:
            responseJSON = prRequest.json()
            return responseJSON['data']['repository']['pullRequest']
        else:
            stopOnError("Query failed " + prRequest.status_code)
    except (requests.exceptions.RequestException, requests.exceptions.HTTPError) as err:
        stopOnError("Network Exception " + err.response.text)


def stopOnError(msg):
    print("Error: {0}".format(msg))
    sys.exit()


def getImages(data: str):
    allLinks = __getAllLinks(data)
    filteredLinks = []
    filteredLinks.extend(__filterImageLinks(allLinks))
    return filteredLinks


def getImagesAndVideos(data: str):
    allLinks = __getAllLinks(data)
    filteredLinks = []
    filteredLinks.extend(__filterImageLinks(allLinks))
    filteredLinks.extend(__filterVideoLinks(allLinks))
    return filteredLinks


def __filterVideoLinks(allLinks):
    return [i for i in allLinks if i.endswith('.mov') or i.endswith('.mp4')]


def __filterImageLinks(allLinks):
    return [i for i in allLinks if i.endswith('.png') or i.endswith('.jpg') or i.endswith('.jpeg')]


def __getAllLinks(data):
    pattern = r'\b((?:https?://)?(?:(?:www\.)?(?:[\da-z\.-]+)\.(?:[a-z]{2,6})|(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)|(?:(?:[0-9a-fA-F]{1,4}:){7,7}[0-9a-fA-F]{1,4}|(?:[0-9a-fA-F]{1,4}:){1,7}:|(?:[0-9a-fA-F]{1,4}:){1,6}:[0-9a-fA-F]{1,4}|(?:[0-9a-fA-F]{1,4}:){1,5}(?::[0-9a-fA-F]{1,4}){1,2}|(?:[0-9a-fA-F]{1,4}:){1,4}(?::[0-9a-fA-F]{1,4}){1,3}|(?:[0-9a-fA-F]{1,4}:){1,3}(?::[0-9a-fA-F]{1,4}){1,4}|(?:[0-9a-fA-F]{1,4}:){1,2}(?::[0-9a-fA-F]{1,4}){1,5}|[0-9a-fA-F]{1,4}:(?:(?::[0-9a-fA-F]{1,4}){1,6})|:(?:(?::[0-9a-fA-F]{1,4}){1,7}|:)|fe80:(?::[0-9a-fA-F]{0,4}){0,4}%[0-9a-zA-Z]{1,}|::(?:ffff(?::0{1,4}){0,1}:){0,1}(?:(?:25[0-5]|(?:2[0-4]|1{0,1}[0-9]){0,1}[0-9])\.){3,3}(?:25[0-5]|(?:2[0-4]|1{0,1}[0-9]){0,1}[0-9])|(?:[0-9a-fA-F]{1,4}:){1,4}:(?:(?:25[0-5]|(?:2[0-4]|1{0,1}[0-9]){0,1}[0-9])\.){3,3}(?:25[0-5]|(?:2[0-4]|1{0,1}[0-9]){0,1}[0-9])))(?::[0-9]{1,4}|[1-5][0-9]{4}|6[0-4][0-9]{3}|65[0-4][0-9]{2}|655[0-2][0-9]|6553[0-5])?(?:/[\w\.-]*)*/?)\b'
    return re.findall(pattern, data)
