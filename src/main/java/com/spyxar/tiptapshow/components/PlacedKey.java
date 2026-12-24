package com.spyxar.tiptapshow.components;

import com.mojang.blaze3d.platform.InputConstants;
import com.spyxar.tiptapshow.config.KeyLayout;
import com.spyxar.tiptapshow.config.TipTapShowConfig;
import net.minecraft.client.KeyMapping;

import java.util.Objects;

public record PlacedKey(String id, DisplayedKey key, boolean custom, int x, int y, KeySize size, int height)
{
    public static final int SEPARATOR_SIZE = 1;
    public static final int HEIGHT_NORMAL = 25;
    public static final int HEIGHT_SMALL = 20;

    public static PlacedKey of(KeyMapping key, int x, int y, KeySize size, int height)
    {
        return new PlacedKey(key.getName(), DisplayedKey.of(key), false, x, y, size, height);
    }

    public static PlacedKey of(InputConstants.Key key)
    {
        return new PlacedKey(key.getName(), DisplayedKey.of(key), true, 0, 0, KeySize.SMALL, HEIGHT_NORMAL);
    }

    public int width()
    {
        return size.getWidth();
    }

    public int right()
    {
        return x + width();
    }

    public int bottom()
    {
        return y + height;
    }

    public boolean isDisabled()
    {
        return !custom && TipTapShowConfig.CONFIG.instance().disabledKeys.contains(id);
    }

    public PlacedKey at(int x, int y)
    {
        return new PlacedKey(id, key, custom, x, y, size, height);
    }

    public PlacedKey withSize(KeySize size)
    {
        return new PlacedKey(id, key, custom, x, y, size, height);
    }

    public PlacedKey withLayout(KeyLayout layout)
    {
        return at(layout.x(), layout.y()).withSize(Objects.requireNonNullElse(layout.size(), size));
    }

    public boolean intersects(int x, int y, int width, int height)
    {
        return x < right() + SEPARATOR_SIZE && x + width + SEPARATOR_SIZE > this.x && y < bottom() + SEPARATOR_SIZE && y + height + SEPARATOR_SIZE > this.y;
    }

    public RenderableButton createButton(int overlayX, int overlayY)
    {
        return new RenderableButton(overlayX + scale(x), overlayY + scale(y), scaledEnd(right()) - scale(x), scaledEnd(bottom()) - scale(y), key, isDisabled());
    }

    public static int scale(int position)
    {
        return (int) Math.round(position * TipTapShowConfig.CONFIG.instance().displayFactor);
    }

    // The separator doesn't scale, it's always a single pixel
    public static int scaledEnd(int end)
    {
        return scale(end + SEPARATOR_SIZE) - SEPARATOR_SIZE;
    }
}