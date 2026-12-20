class ChunkStore:
    """A small in-memory store for text chunks. Close it after use."""

    open_count = 0  # shared by all instances: how many stores are open now

    def __init__(self):
        self.chunks = []
        ChunkStore.open_count += 1

    def add(self, text):
        self.chunks.append(text)

    def find(self, word):
        return [chunk for chunk in self.chunks if word in chunk]

    def close(self):
        ChunkStore.open_count -= 1
