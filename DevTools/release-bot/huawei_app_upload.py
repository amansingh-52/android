import sys
import os
import requests
import json
import datetime
from pathlib import Path

sys.path.append("{0}/".format(Path(__file__).resolve().parent.parent))
from network_utils import stopOnError

clientId = sys.argv[1]
clientSecret = sys.argv[2]
appId = sys.argv[3]
apkPath = sys.argv[4]
versionName = sys.argv[5]
initialRolloutPercentage = sys.argv[6]
releaseEndDuration = sys.argv[7]
initialDelay = sys.argv[8]


BASE_URL = "https://connect-api.cloud.huawei.com"
fileName = 'zomato_hms_{0}.apk'.format(versionName)


# step 1 -> obtaining access token https://developer.huawei.com/consumer/en/doc/development/AppGallery-connect-References/agcapi-obtain_token-0000001158365043

def obtainToken():
    try:
        data = {
            "grant_type" : "client_credentials",
            "client_id" : clientId,
            "client_secret" : clientSecret
        }

        tokenRequest = requests.post(
            BASE_URL + '/api/oauth2/v1/token', 
            json=data)

        accessToken = tokenRequest.json()['access_token']
        obtainUploadUrl(accessToken, appId)
    except (requests.exceptions.RequestException, requests.exceptions.HTTPError, KeyError) as err:
        stopOnError(repr(err))


# step 2 -> obtaining the upload url https://developer.huawei.com/consumer/en/doc/development/AppGallery-connect-References/agcapi-upload-url-0000001158365047

def obtainUploadUrl(accessToken, appId):
    try:
        headers = {
            "Authorization": "Bearer " + accessToken,
            "client_id": clientId
        }
        urlRequest = requests.get(
            BASE_URL + "/api/publish/v2/upload-url?appId=" + appId + "&suffix=apk",
            headers = headers
        )
        if isApiCallSuccessful(urlRequest):
            uploadUrl = urlRequest.json()['uploadUrl']
            authCode = urlRequest.json()['authCode']
            uploadAAB(uploadUrl, authCode, accessToken, appId)
        else:
            stopOnError("Query failed: URL failure {0}".format(urlRequest.status_code))

    except (requests.exceptions.RequestException, requests.exceptions.HTTPError, KeyError) as err:
        stopOnError(repr(err))


# step 3 -> uploading the apk https://developer.huawei.com/consumer/en/doc/development/AppGallery-connect-References/agcapi-upload-file-0000001158245059

def uploadAAB(uploadUrl, authCode, accessToken, appId):
    try:
        headers = {
            "Authorization": "Bearer " + accessToken,
            "client_id": clientId
        }

        files = {
            'authCode': (None, authCode),
            'fileCount': (None, 1),
            'file': (fileName, open(apkPath, 'rb')),
        }

        with open(apkPath, 'rb') as f:
            uploadRequest = requests.post(
                uploadUrl,
                files=files,
                headers=headers)
            
            if uploadRequest.status_code == 200:
                requestJSON = uploadRequest.json()
                if (requestJSON["result"]["resultCode"] == "0" and requestJSON["result"]["UploadFileRsp"]["ifSuccess"] == 1):
                    updateAppInfo(accessToken, requestJSON, fileName)
        
    except (requests.exceptions.RequestException, requests.exceptions.HTTPError, KeyError) as err:
        stopOnError(repr(err))


# step 4 -> Updating app info https://developer.huawei.com/consumer/en/doc/development/AppGallery-connect-References/agcapi-app-file-info-0000001111685202#section1234123113169

def updateAppInfo(accessToken, requestJSON, fileName):
    try:
        headers = {
            "Authorization": "Bearer " + accessToken,
            "client_id": clientId
        }

        body = {
            'fileType': 5,
            'files': [{
                'fileName': fileName,
                'fileDestUrl': requestJSON['result']['UploadFileRsp']['fileInfoList'][0]['fileDestUlr'],
                'size': str(requestJSON['result']['UploadFileRsp']['fileInfoList'][0]['size']),
                'versionName': versionName,
                'displayName': 'Release v{0}'.format(versionName)
            }]
        }

        updateRequest = requests.put(
            BASE_URL + "/api/publish/v2/app-file-info",
            headers=headers,
            params={'appId': appId},
            json=body
        )

        if isApiCallSuccessful(updateRequest):
            releaseApp(accessToken)
        else:
            stopOnError("Query failed: Update info failure {0}".format(updateRequest.status_code))

    except (requests.exceptions.RequestException, requests.exceptions.HTTPError, KeyError) as err:
        stopOnError(repr(err))


# step 5 -> submit the app for release https://developer.huawei.com/consumer/en/doc/development/AppGallery-connect-References/agcapi-app-submit-0000001158245061

def releaseApp(accessToken):
    try:
        headers = {
            "Authorization": "Bearer " + accessToken,
            "client_id": clientId
        }

        today = datetime.datetime.now()
        currentTime = today + datetime.timedelta(days = int(initialDelay))
        startTime = currentTime.strftime("%Y-%m-%dT%H:%M:%S") + "+0530" # timezone
        endDay = currentTime + datetime.timedelta(days = int(releaseEndDuration))
        endTime = endDay.strftime("%Y-%m-%dT%H:%M:%S") + "+0530"

        releaseBody = {
            "phasedReleaseStartTime": startTime,
            "phasedReleaseEndTime": endTime,
            "phasedReleasePercent": initialRolloutPercentage,
            "phasedReleaseDescription": "v{0} phased release!".format(versionName)
        }

        # releaseType = 3 means phased release, change to 1 if complete rollout is required
        releaseRequest = requests.post(
            BASE_URL + "/api/publish/v2/app-submit?appId=" + appId + "&releaseType=3",
            headers = headers,
            data = releaseBody
        )
        if releaseRequest.status_code == 200 and isApiCallSuccessful(releaseRequest):
            print("Successfully released - {0}!".format(versionName))
        else:
            stopOnError("Release failure: {0}".format(releaseRequest.status_code))
    except (requests.exceptions.RequestException, requests.exceptions.HTTPError, KeyError) as err:
        stopOnError(repr(err))

def isApiCallSuccessful(response):
    try:
        if response.json()['ret']['code'] == 0:
            return True
        else:
            return False
    except (json.decoder.JSONDecodeError, KeyError) as err:
        stopOnError(repr(err))

if __name__ == '__main__':
    obtainToken()