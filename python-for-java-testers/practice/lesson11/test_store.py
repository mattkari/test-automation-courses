from store import ChunkStore


def test_find(store):
    assert store.find("venv") == ["uv creates a venv"]


def test_add(store):
    store.add("pytest finds tests")
    assert len(store.chunks) == 3


def test_each_test_gets_a_fresh_store(store):
    assert store.chunks == ["uv creates a venv", "pip installs packages"]


def test_earlier_stores_were_closed(store):
    assert ChunkStore.open_count == 1
