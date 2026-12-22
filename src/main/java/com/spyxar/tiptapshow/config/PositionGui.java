package com.spyxar.tiptapshow.config;

import com.mojang.blaze3d.platform.InputConstants;
import com.spyxar.tiptapshow.KeystrokeOverlay;
import com.spyxar.tiptapshow.TipTapShowMod;
import com.spyxar.tiptapshow.components.Row;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.10
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;

public class PositionGui extends Screen
{
    private static final Identifier CORNERS_TEXTURE = Identifier.fromNamespaceAndPath(TipTapShowMod.MOD_ID, "textures/positionguitexture.png");

    private int overlayX;
    private int overlayY;
    private int overlayWidth;
    private int overlayHeight;

    private boolean dragging;
    private int dragX;
    private int dragY;

    private final Screen parent;
    private final Runnable onPositionSaved;

    public PositionGui(Screen previous)
    {
        this(previous, () -> {});
    }

    public PositionGui(Screen previous, Runnable onPositionSaved)
    {
        super(Component.translatable("key.tiptapshow.openposition"));
        this.parent = previous;
        this.onPositionSaved = onPositionSaved;
    }

    @Override
    protected void init()
    {
        overlayX = TipTapShowConfig.CONFIG.instance().horizontalSlider / getGuiScale();
        overlayY = TipTapShowConfig.CONFIG.instance().verticalSlider / getGuiScale();

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, (button) -> onClose())
                .pos(this.width / 2 - 100, this.height - 27)
                .size(200, 20)
                .build());
    }

    @Override
    public void onClose()
    {
        TipTapShowConfig.CONFIG.instance().horizontalSlider = overlayX * getGuiScale();
        TipTapShowConfig.CONFIG.instance().verticalSlider = overlayY * getGuiScale();
        TipTapShowConfig.CONFIG.save();
        onPositionSaved.run();

        minecraft.gui.setScreen(parent);
    }

    private int getGuiScale()
    {
        return (int) minecraft.getWindow().getGuiScale();
    }

    //? if >=26.4 {
    @Override
    public void extractRenderState(GuiGraphicsExtractor context)
    {
        super.extractBackground(context);
        renderOverlay(context);
        super.extractRenderState(context);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context)
    {
    }
    //?} else {
    /*@Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta)
    {
        super.extractBackground(context, mouseX, mouseY, delta);
        renderOverlay(context);
        super.extractRenderState(context, mouseX, mouseY, delta);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta)
    {
    }
    *///?}

    private void renderOverlay(GuiGraphicsExtractor context)
    {
        List<Row> rows = KeystrokeOverlay.createRows(overlayX, overlayY);
        if (rows.isEmpty())
        {
            return;
        }

        overlayWidth = rows.getFirst().getWidth();
        overlayHeight = 0;
        KeystrokeOverlay.drawRows(context, rows);
        for (Row row : rows)
        {
            overlayHeight += row.getHeight();
        }

        context.fill(overlayX, overlayY, overlayX + overlayWidth, rows.getLast().getBottom(), 0x373dff47);
        renderCorner(context, overlayX - 4, overlayY - 4, 0, 0);
        renderCorner(context, overlayX + overlayWidth - 12, overlayY - 4, 10, 0);
        renderCorner(context, overlayX - 4, overlayY + overlayHeight - 9, 0, 10);
        renderCorner(context, overlayX + overlayWidth - 12, overlayY + overlayHeight - 9, 10, 10);
    }

    private static void renderCorner(GuiGraphicsExtractor context, int x, int y, int u, int v)
    {
        //? if >=26.4 {
        var pipeline = net.minecraft.client.gui.GuiPipeline.TEXTURED;
        //?} else if >=1.21.8 {
        /*var pipeline = net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED;
        *///?} else {
        /*java.util.function.Function<Identifier, net.minecraft.client.renderer.RenderType> pipeline = net.minecraft.client.renderer.RenderType::guiTextured;
        *///?}
        context.blit(pipeline, CORNERS_TEXTURE, x, y, u, v, 16, 16, 6, 6, 16, 16);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY)
    {
        if (dragging)
        {
            overlayX = Math.max(0, Math.min((int) (mouseX - dragX), this.width - overlayWidth));
            overlayY = Math.max(0, Math.min((int) (mouseY - dragY), this.height - overlayHeight));
        }
    }

    //? if >=1.21.10 {
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled)
    {
        return startDragging(event.x(), event.y(), event.button()) || super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event)
    {
        return stopDragging(event.button());
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(double mouseX, double mouseY, int button)
    {
        return startDragging(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button)
    {
        return stopDragging(button);
    }
    *///?}

    private boolean startDragging(double mouseX, double mouseY, int button)
    {
        if (button != InputConstants.MOUSE_BUTTON_LEFT || !isHoveringOverOverlay(mouseX, mouseY))
        {
            return false;
        }
        dragging = true;
        dragX = (int) (mouseX - overlayX);
        dragY = (int) (mouseY - overlayY);
        return true;
    }

    private boolean stopDragging(int button)
    {
        if (button == InputConstants.MOUSE_BUTTON_LEFT)
        {
            dragging = false;
        }
        return true;
    }

    private boolean isHoveringOverOverlay(double mouseX, double mouseY)
    {
        return mouseX > overlayX && mouseX < overlayX + overlayWidth && mouseY > overlayY && mouseY < overlayY + overlayHeight;
    }
}