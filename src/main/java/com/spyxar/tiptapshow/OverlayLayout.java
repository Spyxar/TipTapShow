package com.spyxar.tiptapshow;

import com.mojang.blaze3d.platform.InputConstants;
import com.spyxar.tiptapshow.components.KeySize;
import com.spyxar.tiptapshow.components.PlacedKey;
import com.spyxar.tiptapshow.config.KeyLayout;
import com.spyxar.tiptapshow.config.TipTapShowConfig;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.List;

public class OverlayLayout
{
    private static final int DEFAULT_WIDTH = KeySize.LARGE.getWidth();
    private static final int COLUMN_WIDTH = KeySize.SMALL.getWidth() + PlacedKey.SEPARATOR_SIZE;
    private static final int ROW_HEIGHT = PlacedKey.HEIGHT_NORMAL + PlacedKey.SEPARATOR_SIZE;

    private final List<PlacedKey> keys = new ArrayList<>();

    private final int x;
    private final int y;

    public OverlayLayout(int x, int y)
    {
        placeKeys();

        // Moves the overlay back on screen when it doesn't fit, for example after the window got smaller
        var window = Minecraft.getInstance().getWindow();
        this.x = Math.max(-PlacedKey.scale(getMinX()), Math.min(x, window.getGuiScaledWidth() - PlacedKey.scaledEnd(getMaxX())));
        this.y = Math.max(-PlacedKey.scale(getMinY()), Math.min(y, window.getGuiScaledHeight() - PlacedKey.scaledEnd(getMaxY())));
    }

    private void placeKeys()
    {
        TipTapShowConfig config = TipTapShowConfig.CONFIG.instance();
        var options = Minecraft.getInstance().options;

        List<List<PlacedKey>> groups = new ArrayList<>();
        if (config.showMovement)
        {
            groups.add(List.of(
                    PlacedKey.of(options.keyUp, COLUMN_WIDTH, 0, KeySize.SMALL, PlacedKey.HEIGHT_NORMAL),
                    PlacedKey.of(options.keyLeft, 0, ROW_HEIGHT, KeySize.SMALL, PlacedKey.HEIGHT_NORMAL),
                    PlacedKey.of(options.keyDown, COLUMN_WIDTH, ROW_HEIGHT, KeySize.SMALL, PlacedKey.HEIGHT_NORMAL),
                    PlacedKey.of(options.keyRight, COLUMN_WIDTH * 2, ROW_HEIGHT, KeySize.SMALL, PlacedKey.HEIGHT_NORMAL)));
        }
        if (config.showClick)
        {
            groups.add(List.of(
                    PlacedKey.of(options.keyAttack, 0, 0, KeySize.MEDIUM, PlacedKey.HEIGHT_NORMAL),
                    PlacedKey.of(options.keyUse, KeySize.MEDIUM.getWidth() + PlacedKey.SEPARATOR_SIZE, 0, KeySize.MEDIUM, PlacedKey.HEIGHT_NORMAL)));
        }
        if (config.showJump)
        {
            groups.add(List.of(PlacedKey.of(options.keyJump, 0, 0, KeySize.LARGE, PlacedKey.HEIGHT_SMALL)));
        }
        List<PlacedKey> customKeys = new ArrayList<>();
        for (InputConstants.Key key : CustomKeys.getConfigured())
        {
            customKeys.add(PlacedKey.of(key));
        }

        groups.forEach(this::placePositionedKeys);
        placePositionedKeys(customKeys);
        groups.forEach(this::placeGroup);
        placeCustomKeys(customKeys);
    }

    private void placePositionedKeys(List<PlacedKey> candidates)
    {
        for (PlacedKey key : candidates)
        {
            KeyLayout layout = getSavedLayout(key);
            if (layout != null)
            {
                keys.add(key.withLayout(layout));
            }
        }
    }

    private void placeGroup(List<PlacedKey> group)
    {
        List<PlacedKey> unplaced = group.stream().filter(key -> getSavedLayout(key) == null).toList();
        if (unplaced.isEmpty())
        {
            return;
        }
        int height = group.stream().mapToInt(PlacedKey::bottom).max().orElse(0);
        int groupY = 0;
        while (!isFree(0, groupY, DEFAULT_WIDTH, height))
        {
            groupY += ROW_HEIGHT;
        }
        for (PlacedKey key : unplaced)
        {
            keys.add(key.at(key.x(), key.y() + groupY));
        }
    }

    private void placeCustomKeys(List<PlacedKey> customKeys)
    {
        int keyX = 0;
        int keyY = keys.stream()
                .filter(key -> !key.custom() && key.x() < DEFAULT_WIDTH && key.right() > 0)
                .mapToInt(key -> key.bottom() + PlacedKey.SEPARATOR_SIZE)
                .max().orElse(0);
        for (PlacedKey key : customKeys)
        {
            if (getSavedLayout(key) != null)
            {
                continue;
            }
            while (!isFree(keyX, keyY, key.width(), key.height()))
            {
                keyX += COLUMN_WIDTH;
                if (keyX >= DEFAULT_WIDTH)
                {
                    keyX = 0;
                    keyY += ROW_HEIGHT;
                }
            }
            keys.add(key.at(keyX, keyY));
        }
    }

    private boolean isFree(int x, int y, int width, int height)
    {
        return keys.stream().noneMatch(key -> key.intersects(x, y, width, height));
    }

    private static KeyLayout getSavedLayout(PlacedKey key)
    {
        return TipTapShowConfig.CONFIG.instance().keyLayouts.get(key.id());
    }

    public List<PlacedKey> getKeys()
    {
        return keys;
    }

    public int getX()
    {
        return x;
    }

    public int getY()
    {
        return y;
    }

    public int getMinX()
    {
        return keys.stream().mapToInt(PlacedKey::x).min().orElse(0);
    }

    public int getMinY()
    {
        return keys.stream().mapToInt(PlacedKey::y).min().orElse(0);
    }

    private int getMaxX()
    {
        return keys.stream().mapToInt(PlacedKey::right).max().orElse(0);
    }

    private int getMaxY()
    {
        return keys.stream().mapToInt(PlacedKey::bottom).max().orElse(0);
    }

    public int getLeft()
    {
        return x + PlacedKey.scale(getMinX());
    }

    public int getTop()
    {
        return y + PlacedKey.scale(getMinY());
    }

    public int getRight()
    {
        return x + PlacedKey.scaledEnd(getMaxX());
    }

    public int getBottom()
    {
        return y + PlacedKey.scaledEnd(getMaxY());
    }
}