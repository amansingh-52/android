from os import environ

INVALID_MESSAGE_LIST = [
    'merge', 'merging', 'conflict', 'sync',
    'version bump', 'bump version',
    'branch cut',
    'ci cd', 'ci-cd'
]


def is_message_valid(short_message, custom_message_list=None):
    lower_short_message = short_message.lower()

    for invalid_message in INVALID_MESSAGE_LIST:
        if invalid_message in lower_short_message:
            return False

    if custom_message_list is not None:
        for invalid_message in custom_message_list:
            if invalid_message in lower_short_message:
                return False

    return True


if __name__ == '__main__':
    SHORT_MESSAGE = environ['SHORT_MESSAGE']

    if SHORT_MESSAGE is None:
        print('Short Message is a required field')
        exit(1)

    CUSTOM_MESSAGE_LIST = environ['CUSTOM_MESSAGE_LIST']

    if is_message_valid(SHORT_MESSAGE, CUSTOM_MESSAGE_LIST):
        print("{0} is valid message".format(SHORT_MESSAGE))
    else:
        print("{0} is not a valid message".format(SHORT_MESSAGE))
        exit(1)
