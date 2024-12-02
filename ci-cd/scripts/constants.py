#
# Gradle Utils
#
MAJOR_VERSION_PATTERN = 'private const val VERSION_MAJOR *= *(\\d+)'
MAJOR_VERSION_REPLACEMENT_PATTERN = 'private const val VERSION_MAJOR = {0}'
MAJOR_VERSION_PATTERN_OLD = 'def final versionMajor *= *(\\d+)'
MAJOR_VERSION_REPLACEMENT_PATTERN_OLD = 'def final versionMajor = {0}'

MINOR_VERSION_PATTERN = 'private const val VERSION_MINOR *= *(\\d+)'
MINOR_VERSION_REPLACEMENT_PATTERN = 'private const val VERSION_MINOR = {0}'
MINOR_VERSION_PATTERN_OLD = 'def final versionMinor *= *(\\d+)'
MINOR_VERSION_REPLACEMENT_PATTERN_OLD = 'def final versionMinor = {0}'

PATCH_VERSION_PATTERN = 'private const val VERSION_PATCH *= *(\\d+)'
PATCH_VERSION_REPLACEMENT_PATTERN = 'private const val VERSION_PATCH = {0}'
PATCH_VERSION_PATTERN_OLD = 'def final versionPatch *= *(\\d+)'
PATCH_VERSION_REPLACEMENT_PATTERN_OLD = 'def final versionPatch = {0}'

VERSION_EXAMPLE_PATTERN = '\/\/ Ex: \(*(\\d+)\) -> MAJOR VERSION: *(\\d+) \| MINOR\(BETA\/PROD\) VERSION: *(\\d+)\/*(\\d+) \| PATCH VERSION: *(\\d+)'
VERSION_EXAMPLE_REPLACEMENT_PATTERN = '// Ex: ({0}) -> MAJOR VERSION: {1} | MINOR(BETA/PROD) VERSION: {2}/{3} | PATCH VERSION: {4}'

VERSION_CODE_PREFIX = 28

#
# GitHub Pull Request
#
PR_TITLE_PATTERN = '([A-Z-]+) \| (.*) '

PR_TEAM_IDENTIFIER_PATTERN = '([A-Z-]+) \|'

PR_VALID_TEAM_IDENTIFIERS = ['CI-CD', 'PF', 'FEED', 'PLP', 'SLP', 'PDP', 'CART', 'POX', 'PAAS', 'OTHER']

#
# GitHub Utils
#
GITHUB_API_BASE_URL = 'https://api.github.com/repos/grofers/'
GITHUB_RELEASES_URL_PATTERN = GITHUB_API_BASE_URL + '{0}/releases'
GITHUB_LATEST_RELEASE_URL_PATTERN = GITHUB_API_BASE_URL + '{0}/releases/latest'
GITHUB_COMPARE_BRANCHES_URL_PATTERN = GITHUB_API_BASE_URL + '{0}/compare/{1}...{2}'
GITHUB_UPDATE_REPO_VARIABLE = GITHUB_API_BASE_URL + '{0}/actions/variables/{1}'

GITHUB_FILE_URL_PATTERN = 'https://api.github.com/repos/grofers/{0}/contents/{2}?ref={1}'

GITHUB_PULLS_URL_PATTERN = GITHUB_API_BASE_URL + '{0}/pulls'
GITHUB_MERGE_URL_PATTERN = GITHUB_API_BASE_URL + '{0}/pulls/{1}/merge'
GITHUB_PULL_LABELS_URL_PATTERN = GITHUB_API_BASE_URL + '{0}/issues/{1}/labels'

ACCEPT = 'Accept'
GITHUB_ACCEPT_TYPE_JSON = 'application/vnd.github.v3+json'
GITHUB_ACCEPT_TYPE_RAW = 'application/vnd.github.raw+json'
CONTENT_TYPE = 'Content-Type'
CONTENT_TYPE_JSON = 'application/json'
AUTHORIZATION = 'Authorization'

#
# Bump Version
#
UPDATE_TYPE_MAJOR = 'major'
UPDATE_TYPE_MINOR_PROD = 'minor-prod'
UPDATE_TYPE_MINOR_BETA = 'minor-beta'
UPDATE_TYPE_PATCH = 'patch'

#
# Branch Cut
#
BRANCH_CUT_PR_NAME_TEMPLATE = "CI-CD | Branch Cut from {0} to {1} for {2}"

BRANCH_CUT_REPOSITORY_PR_BODY_TEMPLATE = """# Summary
{0}

## PR: {1}"""

BRANCH_CUT_SUB_REPOSITORY_PR_BODY_TEMPLATE = """# Summary
{0}"""

#
# Version Validity
#
RELEASE_TRACK_BETA = "beta"
RELEASE_TRACK_PROD = "production"

#
# Release Utils
#
BETA_RELEASE_PATTERN = "beta"

JIRA_ID_PATTERN = "\w+-\d+"

PULL_REQUEST_PATTERN = "\((#\d+)\)"

#
# Message Validity
#
INVALID_CHANGELOG_MESSAGE_LIST = ['ci cd', 'ci-cd']

VALID_MESSAGE_TEAM_IDENTIFIERS = ['PF', 'FEED', 'PLP', 'SLP', 'PDP', 'CART', 'POX', 'PAAS', 'OTHER']

#
# GitHub Releases
#
GITHUB_JIRA_ID_URL_PATTERN = "[{0}](https://grofers.atlassian.net/browse/{0})"

GITHUB_FILE_PATH_GLOBS = ['**/build/outputs/apk/**/**/*.apk', '**/build/outputs/bundle/**/*.aab']

GITHUB_RELEASE_NOTES_TEMPLATE = """# Release Notes ({0})
{1}

## Quick Delivery SDK Version: [{2}](https://github.com/grofers/{3}/releases/tag/{2})"""

GITHUB_SUB_RELEASE_NOTES_TEMPLATE = """# Release Notes ({0})
{1}

## Android Version: [{2}](https://github.com/grofers/{3}/releases/tag/{2})"""

#
# Slack Messaging
#
SLACK_PULL_REQUEST_URL_PATTERN = "<https://github.com/grofers/{0}/pull/{1}|({2})>"

SLACK_JIRA_ID_URL_PATTERN = "<https://grofers.atlassian.net/browse/{0}|{0}>"

SLACK_TEAM_IDENTIFIER_MAPPING = [('PF', '*:computer: PLATFORM*'), ('FEED', '*:house: FEED & LAYOUT*'),
                                 ('PLP', '*:scroll: PRODUCT LISTING*'), ('SLP', '*:mag_right: SEARCH LISTING*'),
                                 ('PDP', '*:apple: PRODUCT DETAILS*'), ('CART', '*:shopping_trolley: CART & PAYMENT*'),
                                 ('POX', '*:world_map: POST ORDER*'), ('PAAS', '*:printer: PAAS*'),
                                 ('OTHER', '*:technologist: OTHERS*')]

SLACK_FILE_PATH_GLOBS = ['**/build/outputs/apk/**/**/*.apk']

ANDROID_TECH_CHANNEL_ID = 'C03RY0YAFLN'
ANDROID_RELEASE_CHANNEL_ID = 'C03U8A4MQ5B'
ANDROID_TESTING_CHANNEL_ID = 'C04P3TGPYL8'
ANDROID_LIT_CHANNEL_ID = 'C04CQCJMVT4'

RELEASE_PLAN_REPO_VAR_NAME = 'RELEASE_PLAN_THREAD_ID'
RELEASE_PLAN_JSON_PATH = '.github/release_plan.json'
VERSION_WITH_THREAD_TS = '{0}#{1}'

LABEL_FOR_BRANCH_CUT_MERGE = 'Required'

LIT_RELEASE_APK_LINK = "https://grofers-prod-consumer-assets.s3.ap-south-1.amazonaws.com/assets/apk/lit/{0}.apk"

PLAY_CONSOLE_PROD_LINK = "https://play.google.com/console/u/0/developers/7650048150730203407/app/4973154530907433755/tracks/production?tab=releases"
AIRPORT_PROD_LINK = "http://zoma.to/blinkit/release-{0}"

PLAY_CONSOLE_BETA_LINK = "https://play.google.com/console/u/0/developers/7650048150730203407/app/4973154530907433755/tracks/open-testing"
AIRPORT_BETA_LINK = "http://zoma.to/blinkit/beta-{0}"
#
# For Release PR
#
HOTFIX_OR_REVERT_PR_TITLE_PATTERN = '([A-Z-]+) \| (HOTFIX|REVERT) \| (.*) '

RELEASE_BRANCH_LIST = ["beta_release", "release", "master"]

PROTECTED_BRANCH_LIST = ["beta_dev", "beta_release", "release", "master"]

ALLOWED_RELEASE_TAGS = ['CI-CD']
