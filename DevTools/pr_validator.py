import subprocess
import sys

import requests

from network_utils import getImagesAndVideos

prNumber = sys.argv[1]
repoName = sys.argv[2]
token = sys.argv[3]
BASE_URL = "https://api.github.com/graphql"
DEFAULT_SHIPPING_TITLE = "Add a single-liner shipping title and shipping label"
DEFAULT_OVERVIEW_LINES = ["- Add what you did, why you did it and how you did it",
                          "- Add the team / PM who owns this",
                          "- Add asana or figma links if any"]
WRITE_TEST_CASES_STR = "- Write the cases you tested here"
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
      labels(first: 10) {
        edges {
          node {
            name
          }
        }
      }
    }
  }
}
"""


def fetchPullRequestJson():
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
            headers=headers
        )

        if prRequest.status_code == 200:
            responseJSON = prRequest.json()
            return responseJSON
        else:
            stopOnErrorAndComment("Query failed " + str(prRequest.status_code))
    except (requests.exceptions.RequestException, requests.exceptions.HTTPError) as err:
        stopOnErrorAndComment("Network Exception " + err.response.text)


def stopOnErrorAndComment(msg):
    errorMsg = "**Pull request validator failed** :cry: {0}".format(msg)
    print(errorMsg)
    commentOnPr(errorMsg)
    sys.exit(1)


def commentOnPr(comment):
    subprocess.Popen(["bash", "DevTools/single_comment.sh", token, prNumber, comment, "Pull request validator"])


class PullRequestData:

    def __init__(self, responseJSON):
        # Labels
        self.airportLabels = ["Airport", "Airport-Public"]

        # If adding any label here, remember to add it to github and to release-template.yml for
        # Zomato/Treeware repo to use to generate the msg we communicate
        self.shippingFeedLabels = ["Home Page", "Autosuggest", "Search", "O2 Menu", "O2 Cart", "Login",
                                   "Crystal", "Pro/Dining", "UGC", "Chat", "Payments/Wallet/Edition", "Location",
                                   "Bug-fix", "Crash/ANR/Non-fatal", "Platform-Only", "Platform"]

        # Author related
        self.authorEmail = None
        self.authorName = None

        # Shipping feed related
        self.foundShippingTitle = False
        self.shippingSectionData = None
        self.foundShippingLabel = False

        # Overview section related
        self.foundOverview = False

        # Testing section related
        self.isTestingSectionPresent = False
        self.areTestCasesFound = False

        # Screenshot section related
        self.isScreenshotSectionPresent = False
        self.isScreenshotRequired = True
        self.screenshotUrlFound = False

        # Performance section related
        self.shouldPerformPerformanceAnalysis = True
        self.performanceMetrics = dict()

        # Airport section related
        self.airportLabelApplied = False
        self.airportAppInfo = dict()
        self.airportAppChangelog = list()
        self.airportBuildConfig = dict()
        self.airportLibInfo = dict()

        # Start extraction
        prData = responseJSON['data']['repository']['pullRequest']
        self.exportLabels(prData['labels'])
        self.extractAuthorDetails(prData['author'])
        self.extractBodySections(prData['body'])

    def validate(self):
        errorMsgList = list()
        if not self.foundShippingTitle:
            errorMsgList.append("Shipping title is missing")
        if self.foundShippingTitle and len(self.shippingSectionData) > 1:
            errorMsgList.append("Shipping title must be a single line")
        if not self.foundShippingLabel:
            errorMsgList.append("Please add one of the following shipping label: {0}".format(self.shippingFeedLabels))
        if not self.foundOverview:
            errorMsgList.append("PR Overview is missing!")
        if not self.isTestingSectionPresent:
            errorMsgList.append("Testing section is missing!")
        if self.isTestingSectionPresent and not self.areTestCasesFound:
            errorMsgList.append("Test cases are missing!")
        if (not self.isScreenshotSectionPresent) or (self.isScreenshotRequired and not self.screenshotUrlFound):
            errorMsgList.append("Screenshot section is missing!!")
        if self.shouldPerformPerformanceAnalysis:
            if len(self.performanceMetrics) == 0:
                errorMsgList.append("Performance metrics are missing")
            for key, value in self.performanceMetrics.items():
                performanceMetrics = value.split(',', 1)
                if int(performanceMetrics[0]) > 18:
                    errorMsgList.append(
                        key + " has more creation time than expected, please revisit the view creation")
                if int(performanceMetrics[1]) > 18:
                    errorMsgList.append(key + " has more binding time than expected, please revisit the binding code")
        if self.airportLabelApplied:
            if self.authorName is None or len(self.authorEmail) == 0:
                errorMsgList.append("User info is not present or public on GitHub")
            if len(self.airportAppChangelog) == 0:
                errorMsgList.append("Airport changelog is incomplete.")
            for key, value in self.airportBuildConfig.items():
                if len(value) == 0:
                    errorMsgList.append("Airport build config key: {0} is incomplete.".format(key))
            if len(self.airportAppInfo) != 2:
                errorMsgList.append("Airport app info is incomplete.")
            for key, value in self.airportAppInfo.items():
                if len(value) == 0:
                    errorMsgList.append("Airport app info key: {0} is incomplete.".format(key))

        combinedErrMsg = ""
        for errMsg in errorMsgList:
            combinedErrMsg = "{0}\\n* {1}".format(combinedErrMsg, errMsg)
        if len(combinedErrMsg) != 0:
            stopOnErrorAndComment(combinedErrMsg)
        else:
            commentOnPr("**Pull request validator passed** :smile:")

    def exportLabels(self, labels):
        for edge in labels['edges']:
            label = edge['node']['name']
            if label in self.airportLabels:
                self.airportLabelApplied = True
            if label in self.shippingFeedLabels:
                self.foundShippingLabel = True

    def extractAuthorDetails(self, authorData):
        self.authorName = authorData['name']
        self.authorEmail = authorData['email']

    def extractBodySections(self, body):
        AIRPORT_APP_INFO_SUB_SECTION: str = 'App info'
        AIRPORT_OVERVIEW_SUB_SECTION: str = 'Overview'
        AIRPORT_BUILD_CONFIG_SUB_SECTION: str = 'Build configurations'
        AIRPORT_LIB_CONFIG_SUB_SECTION: str = 'Library configurations'

        allSections = body.split("##")
        for sectionAsLine in allSections:
            if len(sectionAsLine) == 0:
                continue
            sectionLines = sectionAsLine.strip().split("\n")
            # For each line in the overview section ignoring the 1st line
            # (Since the first line is itself the section declaration)
            sectionData = sectionLines[1:]
            firstLine = sectionLines[0]

            if 'Shipping title' in firstLine:
                self.extractShippingSection(sectionData)
            elif 'PR Overview' in firstLine:
                self.extractOverviewSection(sectionData)
            elif 'Screenshots' in firstLine:
                self.extractScreenshotSection(sectionData, body)
            elif 'Testing' in firstLine:
                self.extractTestingSection(sectionData)
            elif 'Performance checks' in firstLine:
                self.extractPerformanceCheckSection(sectionData)
            elif 'Snippet Performance Metrics' in firstLine:
                self.extractSnippetPerformanceSection(sectionData)
            elif AIRPORT_APP_INFO_SUB_SECTION in firstLine and self.airportLabelApplied:
                self.extractAirportAppInfo(sectionData)
            elif AIRPORT_OVERVIEW_SUB_SECTION in firstLine and self.airportLabelApplied:
                self.extractAirportOverviewSection(sectionData)
            elif AIRPORT_BUILD_CONFIG_SUB_SECTION in firstLine and self.airportLabelApplied:
                self.extractAirportBuildConfig(sectionData)
            elif AIRPORT_LIB_CONFIG_SUB_SECTION in firstLine and self.airportLabelApplied:
                self.extractAirportLibConfig(sectionData)

    def extractShippingSection(self, sectionData):
        for line in sectionData:
            if len(line.rstrip()) != 0 and line.rstrip() != DEFAULT_SHIPPING_TITLE:
                self.foundShippingTitle = True
                break
        self.shippingSectionData = sectionData

    def extractOverviewSection(self, sectionData):
        sectionData = [line.rstrip() for line in sectionData]
        for line in sectionData:
            if len(line.rstrip()) != 0 and line.rstrip() not in DEFAULT_OVERVIEW_LINES:
                self.foundOverview = True
                break

    def extractScreenshotSection(self, sectionData, body):
        self.isScreenshotSectionPresent = True
        for line in sectionData:
            if len(line.strip()) == 0:
                continue
            if line.strip() == "- [x] SS not required" or line.strip() == "- [X] SS not required":
                self.isScreenshotRequired = False
                break
        # We check for image and video urls throughout the pr body
        for line in body.split("\n"):
            if self.isScreenshotRequired and len(getImagesAndVideos(line.strip())) != 0:
                self.screenshotUrlFound = True
                break

    def extractTestingSection(self, sectionData):
        self.isTestingSectionPresent = True
        for line in sectionData:
            testCase = line.strip()
            if len(testCase) != 0 and testCase != WRITE_TEST_CASES_STR:
                self.areTestCasesFound = True
                break

    def extractPerformanceCheckSection(self, sectionData):
        for line in sectionData:
            if line.strip() == "- [x] Performance metrics not needed" or line.strip() == "- [X] Performance metrics not needed":
                self.shouldPerformPerformanceAnalysis = False
                break

    def extractSnippetPerformanceSection(self, sectionData):
        for line in sectionData:
            if line.strip().startswith('- '):
                config = line[2:].split(':', 1)
                if len(config[1]) != 0:
                    self.performanceMetrics[config[0]] = config[1].strip()

    def extractAirportAppInfo(self, sectionData: str):
        for line in sectionData:
            if line.strip().startswith('- '):
                info = line.strip()[2:].strip().split(":", 1)
                self.airportAppInfo[info[0]] = info[1]

    def extractAirportOverviewSection(self, sectionData):
        for line in sectionData:
            if line.strip().startswith('- '):
                changelogLine = line.strip()[2:].strip()
                if len(changelogLine) != 0:
                    self.airportAppChangelog.append(changelogLine)

    def extractAirportBuildConfig(self, sectionData):
        for line in sectionData:
            if line.strip().startswith('- '):
                info = line.strip()[2:].strip().split(":", 1)
                self.airportBuildConfig[info[0]] = info[1]

    def extractAirportLibConfig(self, sectionData):
        for line in sectionData:
            if line.strip().startswith('- '):
                info = line.strip()[2:].strip().split(":", 1)
                self.airportLibInfo[info[0]] = info[1]


if __name__ == '__main__':
    responseJson = fetchPullRequestJson()
    pullRequestData = PullRequestData(responseJson)
    pullRequestData.validate()

    if pullRequestData.airportLabelApplied:
        print("::set-output name=app_name::{0}".format(pullRequestData.airportAppInfo['name'].strip()))
        print("::set-output name=lib_info::{0}".format(pullRequestData.airportLibInfo))
