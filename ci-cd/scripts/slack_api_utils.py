import json
from os import environ

from slack_sdk import WebClient
from slack_sdk.errors import SlackApiError


def get_user_id_from_email(email):
    slack_client = WebClient(token=environ['SLACK_BOT_TOKEN'])

    try:
        user = slack_client.users_lookupByEmail(email=email)['user']
        if user is not None:
            return user['id']

    except SlackApiError as e:
        print(email)
        print(json.dumps(e.response['error'], indent=4))
    except Exception as e:
        print(email)
        print(json.dumps(e, indent=4))

    return None


if __name__ == '__main__':
    EMAIL = environ['EMAIL']

    if EMAIL is None:
        print('Email is a required field')
        exit(1)

    print(get_user_id_from_email(EMAIL))
