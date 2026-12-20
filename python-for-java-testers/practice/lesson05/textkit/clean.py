def normalise(text):
    """Lower case, with single spaces."""
    return " ".join(text.lower().split())


print(normalise("  This is   the DEMO "))
