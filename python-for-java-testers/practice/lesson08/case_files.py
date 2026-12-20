import json
from pathlib import Path


def load_cases(path):
    """Read a JSON file with a list of cases. Return the enabled ones.

    A case without the key "enabled" counts as enabled.
    """
    raise NotImplementedError("write me")


def save_report(path, results):
    """Write the results as JSON, so that a person can read the file."""
    raise NotImplementedError("write me")
