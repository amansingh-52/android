
from release_utils import get_previous_release_tag
from release_utils import QUICK_DELIVERY_SDK

if __name__ == '__main__':
    previous_release=get_previous_release_tag(QUICK_DELIVERY_SDK)
    release=int(previous_release[1:])+1
    print("v"+str(release))