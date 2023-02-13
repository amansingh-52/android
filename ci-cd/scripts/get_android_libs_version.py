from re import findall

GIT_MODULES_FILE = '.gitmodules'

ANDROID_LIBS_VERSION_PATTERN = 'branch *= release/*(.*)'


def read_android_libs_gitmodules_file_data():
    with open(GIT_MODULES_FILE) as f:
        file_data = f.read()
    return file_data


def get_android_libs_version():
    return findall(ANDROID_LIBS_VERSION_PATTERN, read_android_libs_gitmodules_file_data())[0]


if __name__ == '__main__':
    print(get_android_libs_version())
