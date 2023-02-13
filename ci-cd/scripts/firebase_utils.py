import json

import firebase_admin
from firebase_admin import credentials
from firebase_admin import firestore
from pyfcm import FCMNotification

from network_utils import stopOnError


class FirebaseUtils:

    def __init__(self, firestore_creds, fcm_key):
        credential_dict = json.loads(firestore_creds)
        credential_dict['private_key'] = credential_dict['private_key'].replace('\\n', '\n')
        firebase_admin.initialize_app(credentials.Certificate(credential_dict))

        self.firestore_client = firestore.client()
        self.push_service = FCMNotification(api_key=fcm_key)

    def send_to_firestore(self, collection, document, app_dict):
        try:
            self.firestore_client.collection(collection).document(document).set(app_dict)
        except Exception as err:
            stopOnError(repr(err))

    def get_doc(self, collection, document):
        return self.firestore_client.collection(collection).document(document).get()

    def send_fcm_notification(self, tokens, data):
        self.push_service.notify_multiple_devices(registration_ids=tokens, data_message=data)
