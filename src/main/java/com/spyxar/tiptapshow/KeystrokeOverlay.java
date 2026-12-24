package com.spyxar.tiptapshow;

import com.spyxar.tiptapshow.components.PlacedKey;
import com.spyxar.tiptapshow.components.RenderableButton;
import com.spyxar.tiptapshow.config.PositionGui;
import com.spyxar.tiptapshow.config.TipTapShowConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class KeystrokeOverlay
{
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
        OverlayLayout layout = new OverlayLayout(config.horizontalSlider / guiScale, config.verticalSlider / guiScale);
        RenderableButton.updateRainbow();
        for (PlacedKey key : layout.getKeys())
        {
            if (!key.isDisabled())
            {
                key.createButton(layout.getX(), layout.getY()).draw(context);
            }
        }
    }
}