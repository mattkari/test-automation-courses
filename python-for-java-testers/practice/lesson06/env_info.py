import sys
from importlib.metadata import version


def in_virtualenv():
    """Return True when this Python runs from a virtual environment."""
    raise NotImplementedError("write me")


def describe(package):
    """Return the package name and its installed version, such as "pytest 9.2.0"."""
    raise NotImplementedError("write me")


if __name__ == "__main__":
    print(sys.prefix)
    print("virtual environment:", in_virtualenv())
