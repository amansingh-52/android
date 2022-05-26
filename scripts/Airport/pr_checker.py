import sys
import requests
import json
import re
from pathlib import Path

from network_utils import getPrInfo
from network_utils import parseAirportBody
from network_utils import stopOnError

prNumber = sys.argv[1]
repoName = sys.argv[2]
token = sys.argv[3]

def extractPrInfo(prData):
    author = prData['author']['name']
    email = prData['author']['email']

    if author is None or len(email) == 0:
        stopOnError("User info is not present or public on GitHub")

    body = prData['body']
    changelogs, configs, appInfo = parseAirportBody(body)
    print(appInfo['name'])

if __name__ == '__main__':
    extractPrInfo(getPrInfo(repoName, prNumber, token))