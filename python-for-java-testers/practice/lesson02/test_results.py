from results import count_by_status, failed_names

RESULTS = [
    {"name": "login", "status": "passed"},
    {"name": "search", "status": "failed"},
    {"name": "basket", "status": "passed"},
    {"name": "checkout", "status": "failed"},
]


def test_failed_names():
    assert failed_names(RESULTS) == ["search", "checkout"]


def test_count_by_status():
    assert count_by_status(RESULTS) == {"passed": 2, "failed": 2}


def test_no_results():
    assert failed_names([]) == []
    assert count_by_status([]) == {}
