import json

from case_files import load_cases, save_report


def test_load_enabled_cases(tmp_path):
    file = tmp_path / "cases.json"
    file.write_text(
        '[{"id": 1}, {"id": 2, "enabled": false}, {"id": 3, "enabled": true}]',
        encoding="utf-8",
    )
    assert [case["id"] for case in load_cases(file)] == [1, 3]


def test_save_report(tmp_path):
    file = tmp_path / "report.json"
    save_report(file, {"question": "Où est le café ?", "passed": True, "score": None})

    text = file.read_text(encoding="utf-8")
    assert json.loads(text) == {"question": "Où est le café ?", "passed": True, "score": None}
    assert "café" in text, "use ensure_ascii=False to keep accents readable"
    assert len(text.splitlines()) > 1, "use indent=2"
