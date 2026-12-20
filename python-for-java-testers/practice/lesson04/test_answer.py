from answer import Answer


def test_fields():
    answer = Answer("Use uv.", ["setup.md"])
    assert answer.text == "Use uv."
    assert answer.sources == ["setup.md"]


def test_equal_by_value():
    assert Answer("Use uv.", ["setup.md"]) == Answer("Use uv.", ["setup.md"])


def test_sources_are_optional_and_not_shared():
    first = Answer("one")
    first.sources.append("a.md")
    assert Answer("two").sources == []


def test_has_source():
    assert Answer("Use uv.", ["setup.md"]).has_source("setup.md")
    assert not Answer("Use uv.").has_source("setup.md")
