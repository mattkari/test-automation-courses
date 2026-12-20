import pytest

from cases import make_case


def test_defaults():
    assert make_case("What is uv?") == {"question": "What is uv?", "top_k": 3, "tags": []}


def test_named_arguments():
    case = make_case("What is uv?", tags=["tools"], top_k=5)
    assert case == {"question": "What is uv?", "top_k": 5, "tags": ["tools"]}


def test_options_must_be_named():
    with pytest.raises(TypeError):
        make_case("What is uv?", 5)


def test_cases_do_not_share_tags():
    first = make_case("one")
    first["tags"].append("slow")
    assert make_case("two")["tags"] == []
