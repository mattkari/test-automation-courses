import pytest
import requests

from client import get_user, search


def test_get_user(base_url):
    assert get_user(base_url, 1) == {"id": 1, "name": "Ada"}


def test_unknown_user_raises(base_url):
    with pytest.raises(requests.HTTPError, match="404"):
        get_user(base_url, 99)


def test_search_encodes_the_text(base_url):
    assert search(base_url, "salt & pepper") == ["salt & pepper"]


def test_every_call_has_a_timeout(base_url, monkeypatch):
    timeouts = []
    original = requests.Session.request

    def spy(self, *args, **kwargs):
        timeouts.append(kwargs.get("timeout"))
        return original(self, *args, **kwargs)

    monkeypatch.setattr(requests.Session, "request", spy)
    get_user(base_url, 1)
    search(base_url, "x")
    assert len(timeouts) == 2
    assert None not in timeouts
