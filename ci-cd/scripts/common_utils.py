import json


def read_json_from_assets(json_path):
    try:
        with open(json_path, 'r') as json_file:
            return json.load(json_file)
    except FileNotFoundError:
        print(f'JSON file not found in {json_path}')
        exit(1)
    except json.JSONDecodeError:
        print(f'Error decoding JSON file: {json_path}')
        exit(1)
