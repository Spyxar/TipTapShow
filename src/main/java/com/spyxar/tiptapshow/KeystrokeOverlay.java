package com.spyxar.tiptapshow;

import com.spyxar.tiptapshow.components.RenderableButton;
import com.spyxar.tiptapshow.components.Row;
import com.spyxar.tiptapshow.config.PositionGui;
import com.spyxar.tiptapshow.config.TipTapShowConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.util.ArrayList;
import java.util.List;

public class KeystrokeOverlay
{
    public static final int ROW_SEPARATOR_SIZE = 1;
    public static final int ROW_WIDTH = 77;
    public static final int ROW_HEIGHT_NORMAL = 25;
    public static final int ROW_HEIGHT_SMALL = 20;

    public void onHudRender(GuiGraphicsExtractor context)
    {
        TipTapShowConfig config = TipTapShowConfig.CONFIG.instance();
        if (!config.isEnabled)
        {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        if (client == null)
        {
            TipTapShowMod.LOGGER.error("Client was null, making all renders fail.");
            return;
        }

        if (!config.renderInDebugHud && client.getDebugOverlay().showDebugScreen())
        {
            return;
        }
        if (client.gui.screen() instanceof PositionGui)
        {
            return;
        }
        if (!config.renderInGui && client.gui.screen() != null)
        {
            return;
        }
        if (!config.renderWhenPlayerListOpen && client.options.keyPlayerList.isDown() && !client.hasSingleplayerServer())
        {
            return;
        }
        if (client./*? if >=26.2 {*/gui.hud.isHidden()/*?} else {*/ /*options.hideGui*//*?}*/)
        {
            return;
        }

        int guiScale = (int) client.getWindow().getGuiScale();
        drawRows(context, createRows(config.horizontalSlider / guiScale, config.verticalSlider / guiScale));
    }

    public static void drawRows(GuiGraphicsExtractor context, List<Row> rows)
    {
        RenderableButton.updateRainbow();
        for (Row row : rows)
        {
            row.draw(context);
        }
    }

    public static List<Row> createRows(int x, int y)
    {
        TipTapShowConfig config = TipTapShowConfig.CONFIG.instance();
        var options = Minecraft.getInstance().options;

        int width = (int) (ROW_WIDTH * config.displayFactor);
        int heightNormal = (int) (ROW_HEIGHT_NORMAL * config.displayFactor);
        int heightSmall = (int) (ROW_HEIGHT_SMALL * config.displayFactor);
        while ((width - 2) % 3 != 0 || (width - 1) % 2 != 0)
        {
            width++;
        }

        List<Row> rows = new ArrayList<>();
        if (config.showMovement)
        {
            addRow(rows, x, y, width, heightNormal, null, options.keyUp, null);
            addRow(rows, x, y, width, heightNormal, options.keyLeft, options.keyDown, options.keyRight);
        }
        if (config.showClick)
        {
            addRow(rows, x, y, width, heightNormal, options.keyAttack, options.keyUse);
        }
        if (config.showJump)
        {
            addRow(rows, x, y, width, heightSmall, options.keyJump);
        }
        return rows;
    }

    private static void addRow(List<Row> rows, int x, int y, int width, int height, KeyMapping... keys)
    {
        int rowY = rows.isEmpty() ? y : rows.getLast().getBottom() + ROW_SEPARATOR_SIZE;
        rows.add(new Row(x, rowY, width, height, keys));
    }
}