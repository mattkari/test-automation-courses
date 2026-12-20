"""Checks your marker and your .gitlab-ci.yml. It reads the text only, it does not run GitLab."""

from pathlib import Path

PRACTICE = Path(__file__).parent.parent


def test_slow_marker_is_registered(pytestconfig):
    names = [line.split(":")[0] for line in pytestconfig.getini("markers")]
    assert "slow" in names


def test_slow_test_is_marked():
    text = (PRACTICE / "lesson12" / "test_answers.py").read_text(encoding="utf-8")
    assert "@pytest.mark.slow\ndef test_all_questions" in text


def test_pipeline_runs_pytest_and_keeps_the_report():
    text = (PRACTICE / ".gitlab-ci.yml").read_text(encoding="utf-8")
    assert "uv run --locked pytest" in text
    assert '-m "not slow"' in text
    assert "--junit-xml=report.xml" in text
    assert "when: always" in text
    assert "junit: report.xml" in text
