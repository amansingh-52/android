import firebase_admin
from firebase_admin import credentials
from firebase_admin import firestore
from pyfcm import FCMNotification
from pathlib import Path
import sys
import json

sys.path.append("{0}/".format(Path(__file__).resolve().parent.parent))
from network_utils import stopOnError

class FirebaseUtils:

    def __init__(self, firestoreCreds, fcmKey):
        credentialDict = json.loads(firestoreCreds)
        credentialDict['private_key'] = credentialDict['private_key'].replace('\\n', '\n')
        creds = credentials.Certificate(credentialDict)
        firebase_admin.initialize_app(creds)

        self.firestoreClient = firestore.client()
        self.pushService = FCMNotification(api_key=fcmKey)
        self.fcmKey = fcmKey

    def sendToFirestore(self, collection, document, appDict):
        try:
            self.firestoreClient.collection(collection).document(document).set(appDict)
        except Exception as err:
            stopOnError(repr(err))
    
    def getDoc(self, collection, document):
        return self.firestoreClient.collection(collection).document(document).get()
    
    def sendFcmNotification(self, tokens, data):
        self.pushService.notify_multiple_devices(
            registration_ids=tokens,
            data_message=data
        )
