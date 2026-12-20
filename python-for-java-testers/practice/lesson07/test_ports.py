import pytest

from ports import ConfigError, parse_port


def test_valid_port():
    assert parse_port("8080") == 8080


def test_not_a_number():
    with pytest.raises(ConfigError, match="abc") as excinfo:
        parse_port("abc")
    assert isinstance(excinfo.value.__cause__, ValueError)


def test_out_of_range():
    with pytest.raises(ConfigError, match="70000"):
        parse_port("70000")
    with pytest.raises(ConfigError):
        parse_port("0")
