import requests

TIMEOUT = 5


def get_user(base_url, user_id):
    """GET /users/<id>. Return the JSON body as a dict. Raise for 4xx and 5xx."""
    raise NotImplementedError("write me")


def search(base_url, text):
    """GET /search?q=<text>. Return the list under the key "hits"."""
    raise NotImplementedError("write me")
