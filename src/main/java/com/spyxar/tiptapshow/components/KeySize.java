package com.spyxar.tiptapshow.components;

public enum KeySize
{
    SMALL(25),
    MEDIUM(38),
    LARGE(77);

    private final int width;

    KeySize(int width)
    {
        this.width = width;
    }

    public int getWidth()
    {
        return width;
    }

    public KeySize larger()
    {
        KeySize[] sizes = values();
        return sizes[Math.min(ordinal() + 1, sizes.length - 1)];
    }

    public KeySize smaller()
    {
        KeySize[] sizes = values();
        return sizes[Math.max(ordinal() - 1, 0)];
    }

    public KeySize next()
    {
        KeySize[] sizes = values();
        return sizes[(ordinal() + 1) % sizes.length];
    }
}