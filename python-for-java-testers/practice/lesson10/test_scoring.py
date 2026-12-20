import pytest

from scoring import precision_at_k


def test_all_relevant():
    assert precision_at_k(["a", "b"], {"a", "b"}, k=2) == 1.0


# Add your tests here.
