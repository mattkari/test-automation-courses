from status import status_label


def test_ok():
    assert status_label(200) == "ok"
    assert status_label(299) == "ok"


def test_redirect():
    assert status_label(301) == "redirect"


def test_errors():
    assert status_label(404) == "client error"
    assert status_label(503) == "server error"


def test_unknown():
    assert status_label(42) == "unknown"
    assert status_label(600) == "unknown"
