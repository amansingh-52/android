import requests
import json
import sys
import datetime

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

    for line in body.splitlines():
        if checkForAirport == False and "Airport" in line.strip():
            checkForAirport = True
        elif checkForAirport:
            if line.strip().startswith("### "):
                currentSection = line.strip().replace('### ', '')
            elif line.strip().startswith('- '):
                data = line.strip()[2:]
                if currentSection == 'Overview':
                    changes.append(data)
                elif currentSection == 'App info':
                    info = data.split(':', 1)
                    if len(info[1]) != 0:
                        appInfo[info[0]] = info[1].strip()
                    else:
                        stopOnError("App info data is incomplete.")

    if len(changes) == 0 and len(configs) == 0 and len(appInfo) != 2:
        stopOnError("PR data is incomplete.")

    changelogs.append({
        "changes": changes,
        "created_timestamp": datetime.datetime.now()
    })
    return changelogs, configs, appInfo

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
            json = {'query': prInfoQuery, 'variables': inputVariables},
            headers = headers)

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