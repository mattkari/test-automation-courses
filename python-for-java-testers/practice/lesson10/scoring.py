def precision_at_k(retrieved, relevant, k):
    """Return the share of the first k retrieved ids that are relevant.

    Raise ValueError when k is smaller than 1.
    This function has one bug. Your tests should find it.
    """
    if k < 1:
        raise ValueError("k must be at least 1")
    hits = [doc for doc in retrieved[:k] if doc in relevant]
    return len(hits) / len(retrieved)
