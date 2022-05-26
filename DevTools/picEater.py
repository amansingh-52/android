#!/usr/bin/python
# Script to delete all the photos in the account corresponding to userId and accesstoken.
# Usage :
# ./picEater.py -u [userId] -a [access_token]
__author__ = 'varun'
import sys, getopt, json, requests

SERVER = "https://api.zomato.com/v2/"
CALL_DELETE_PHOTO = "deletephoto.json"
CALL_USER_DETAILS = "userdetails.json"

userId = "32100163"
accessToken = "dda3ca89-0d90-438a-914d-7570f5f8ab46"

HEADERS = {
    "X-Access-Token": accessToken
    , "X-Zomato-API-Key": "7749b19667964b87a3efc739e254ada2"
    , "X-Zomato-App-Version": "118"
    , "X-Client-Id": "zomato_android_v2"
    , "Authorization": "Basic emRldjpvSnU0Rm9oY2hvb20zY2hhPWcmbw=="
    , "Cache-Control": "no-cache"
    , "User-Agent": "&source=android_market&version=5.0"
}

URL_DELETE = SERVER + CALL_DELETE_PHOTO + "?uuid=" + userId
URL_FETCH_PHOTOS = SERVER + CALL_USER_DETAILS + "/" + userId + "?browser_id=" + userId + "&type=photos&lang=en&android_language=en&android_country=US"


def getUserPhotos():
    try:
        photoRequest = requests.get(url=URL_FETCH_PHOTOS, headers=HEADERS)
        print(photoRequest.status_code, photoRequest.reason)
        print("User Photos :")

        fetchedPhotos = json.loads(photoRequest.text)["photos"]

        userPhotos = []

        for i in range(0, len(fetchedPhotos)):
            photoId = fetchedPhotos[i]["photo"]["id"]
            userName = fetchedPhotos[i]["photo"]["user"]["name"]
            userPhotos.append(photoId)
            print(photoId)

        return userPhotos, userName

    except requests.exceptions.RequestException as e:
        print("Request Exception")
        exit(1)

    except Exception as e:
        print("********* Something went wrong, User may not have any photos in his profile *********")
        exit(1)


def deleteUserPhoto(photoId):
    try:
        print("Deleting -> " + photoId)
        r = requests.post(url=URL_DELETE, data={"photo_id": photoId}, headers=HEADERS)
        print(r.text)
    except requests.exceptions.RequestException as e:
        print("Failed to delete " + photoId)


def usage():
    print("Usage:\n./picEater.py -u [userId] -a [access_token]")
    return


def main(argv):
    global userId, accessToken
    try:
        opts, args = getopt.getopt(argv, "hu:a:", ["help", "userid=", "accesstoken="])
    except getopt.GetoptError:
        usage()
        sys.exit(1)

    for opt, arg in opts:
        if opt in ("-h", "--help"):
            usage()
            sys.exit()
        if opt in ("-u", "--userid"):
            userId = arg
        if accessToken in ("-a", "--accesstoken"):
            accessToken = accessToken
    return


if __name__ == '__main__':
    main(sys.argv[1:])
    userPhotos, userName = getUserPhotos()
    print("\n\nDeleting " + userName + "\'s Photos\n")
    if userPhotos is not None and len(userPhotos) > 0:
        for photoId in userPhotos:
            deleteUserPhoto(photoId)
