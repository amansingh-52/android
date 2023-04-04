from os import environ

from pr_utils import is_pr_title_valid

if __name__ == '__main__':
    TITLE = environ['TITLE']

    if TITLE is None:
        print('Short Message is a required field')
        exit(1)

    if is_pr_title_valid(TITLE):
        print("{0} is a valid PR title".format(TITLE))
    else:
        print("{0} is not a valid PR title".format(TITLE))
        exit(1)
