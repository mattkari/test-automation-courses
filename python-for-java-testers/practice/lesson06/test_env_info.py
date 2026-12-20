import sys

import pytest

from env_info import describe, in_virtualenv


def test_runs_in_a_virtualenv():
    assert in_virtualenv() is True


def test_sees_the_system_python(monkeypatch):
    monkeypatch.setattr(sys, "prefix", sys.base_prefix)
    assert in_virtualenv() is False


def test_describe():
    assert describe("pytest") == f"pytest {pytest.__version__}"
