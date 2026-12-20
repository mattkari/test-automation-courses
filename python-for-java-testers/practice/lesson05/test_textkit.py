import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).parent


def run(*args):
    done = subprocess.run([sys.executable, *args], cwd=HERE, capture_output=True, text=True)
    assert done.returncode == 0, done.stderr
    return done.stdout


def test_short_import_works():
    out = run("-c", "from textkit import normalise; print(normalise(' Hello   YOU '))")
    assert "hello you" in out


def test_import_prints_nothing():
    assert run("-c", "import textkit.clean") == ""


def test_script_still_prints_the_demo():
    assert run("textkit/clean.py") == "this is the demo\n"
