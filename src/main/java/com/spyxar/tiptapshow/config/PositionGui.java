package com.spyxar.tiptapshow.config;

import com.mojang.blaze3d.platform.InputConstants;
import com.spyxar.tiptapshow.OverlayLayout;
import com.spyxar.tiptapshow.TipTapShowMod;
import com.spyxar.tiptapshow.components.KeySize;
import com.spyxar.tiptapshow.components.PlacedKey;
import com.spyxar.tiptapshow.components.RenderableButton;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.10
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;

public class PositionGui extends Screen
{
    private static final Identifier CORNERS_TEXTURE = Identifier.fromNamespaceAndPath(TipTapShowMod.MOD_ID, "textures/positionguitexture.png");

    private static final int SNAP_DISTANCE = 4;
    private static final int DRAG_THRESHOLD = 3;
    private static final int HANDLE_WIDTH = 30;
    private static final int HANDLE_HEIGHT = 6;
    private static final int FRAME_MARGIN = 4;

    private OverlayLayout layout;
    private int overlayX;
    private int overlayY;

    private String clickedKey;
    private boolean draggingKey;
    private boolean draggingOverlay;
    private double clickX;
    private double clickY;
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

        updateLayout();

        this.addRenderableWidget(Button.builder(Component.translatable("text.tiptapshow.resetlayout"), (button) -> resetLayout())
                .pos(this.width / 2 - 102, this.height - 27)
                .size(100, 20)
                .build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, (button) -> onClose())
                .pos(this.width / 2 + 2, this.height - 27)
                .size(100, 20)
                .build());
    }

    @Override
    public void onClose()
    {
        finishEdit();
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
        renderHint(context, "text.tiptapshow.hint.keys", 52);
        renderHint(context, "text.tiptapshow.hint.overlay", 41);

        updateLayout();
        if (layout.getKeys().isEmpty())
        {
            return;
        }

        int left = layout.getLeft();
        int top = layout.getTop();
        int right = layout.getRight();
        int bottom = layout.getBottom();
        context.fill(left, top, right, bottom, 0x373dff47);
        renderCorner(context, left - 4, top - 4, 0, 0);
        renderCorner(context, right - 12, top - 4, 10, 0);
        renderCorner(context, left - 4, bottom - 12, 0, 10);
        renderCorner(context, right - 12, bottom - 12, 10, 10);
        context.fill(getHandleX(), getHandleY(), getHandleX() + HANDLE_WIDTH, getHandleY() + HANDLE_HEIGHT, 0xFF3DFF47);

        RenderableButton.updateRainbow();
        for (PlacedKey key : layout.getKeys())
        {
            key.createButton(overlayX, overlayY).draw(context);
        }
    }

    private void renderHint(GuiGraphicsExtractor context, String translationKey, int bottomOffset)
    {
        String hint = Component.translatable(translationKey).getString();
        context.text(this.font, hint, (this.width - this.font.width(hint)) / 2, this.height - bottomOffset, 0xFFFFFFFF, true);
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
        if (draggingOverlay)
        {
            overlayX = (int) (mouseX - dragX);
            overlayY = (int) (mouseY - dragY);
            updateLayout();
        }
        else if (clickedKey != null)
        {
            draggingKey |= Math.abs(mouseX - clickX) >= DRAG_THRESHOLD || Math.abs(mouseY - clickY) >= DRAG_THRESHOLD;
            if (draggingKey)
            {
                moveKey(getKey(clickedKey), mouseX - dragX, mouseY - dragY);
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount)
    {
        PlacedKey key = getKeyAt(mouseX, mouseY);
        if (key == null || clickedKey != null || draggingOverlay || verticalAmount == 0)
        {
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }
        resizeKey(key, verticalAmount > 0 ? key.size().larger() : key.size().smaller());
        return true;
    }

    //? if >=1.21.10 {
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled)
    {
        return super.mouseClicked(event, doubled) || onClicked(event.x(), event.y(), event.button());
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event)
    {
        return onReleased(event.button()) || super.mouseReleased(event);
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(double mouseX, double mouseY, int button)
    {
        return super.mouseClicked(mouseX, mouseY, button) || onClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button)
    {
        return onReleased(button) || super.mouseReleased(mouseX, mouseY, button);
    }
    *///?}

    private boolean onClicked(double mouseX, double mouseY, int button)
    {
        PlacedKey key = getKeyAt(mouseX, mouseY);
        if (button == InputConstants.MOUSE_BUTTON_RIGHT && key != null && !key.custom() && clickedKey == null)
        {
            toggleKey(key);
            return true;
        }
        if (button != InputConstants.MOUSE_BUTTON_LEFT)
        {
            return false;
        }
        if (key != null)
        {
            clickedKey = key.id();
            clickX = mouseX;
            clickY = mouseY;
            dragX = (int) (mouseX - overlayX - PlacedKey.scale(key.x()));
            dragY = (int) (mouseY - overlayY - PlacedKey.scale(key.y()));
            return true;
        }
        if (isHoveringOverFrame(mouseX, mouseY))
        {
            draggingOverlay = true;
            dragX = (int) (mouseX - overlayX);
            dragY = (int) (mouseY - overlayY);
            return true;
        }
        return false;
    }

    private boolean onReleased(int button)
    {
        if (button != InputConstants.MOUSE_BUTTON_LEFT || (clickedKey == null && !draggingOverlay))
        {
            return false;
        }
        if (clickedKey != null && !draggingKey)
        {
            PlacedKey key = getKey(clickedKey);
            resizeKey(key, key.size().next());
        }
        finishEdit();
        return true;
    }

    private void moveKey(PlacedKey key, double targetX, double targetY)
    {
        double factor = TipTapShowConfig.CONFIG.instance().displayFactor;
        int keyX = snap(key, (int) Math.round((targetX - overlayX) / factor), key.width(), PlacedKey::x, PlacedKey::right);
        int keyY = snap(key, (int) Math.round((targetY - overlayY) / factor), key.height(), PlacedKey::y, PlacedKey::bottom);
        saveKey(key.at(clamp(keyX, key.width(), overlayX, this.width), clamp(keyY, key.height(), overlayY, this.height)));
    }

    private int snap(PlacedKey draggedKey, int position, int size, ToIntFunction<PlacedKey> getStart, ToIntFunction<PlacedKey> getEnd)
    {
        int snapped = position;
        double closest = SNAP_DISTANCE / TipTapShowConfig.CONFIG.instance().displayFactor;
        for (PlacedKey key : layout.getKeys())
        {
            if (key.id().equals(draggedKey.id()))
            {
                continue;
            }
            int start = getStart.applyAsInt(key);
            int end = getEnd.applyAsInt(key);
            for (int target : new int[]{start, end - size, end + PlacedKey.SEPARATOR_SIZE, start - size - PlacedKey.SEPARATOR_SIZE})
            {
                int distance = Math.abs(target - position);
                if (distance < closest)
                {
                    closest = distance;
                    snapped = target;
                }
            }
        }
        return snapped;
    }

    private static int clamp(int position, int size, int overlayPosition, int screenSize)
    {
        double factor = TipTapShowConfig.CONFIG.instance().displayFactor;
        int min = (int) Math.ceil(-overlayPosition / factor);
        int max = (int) Math.floor((screenSize - overlayPosition + PlacedKey.SEPARATOR_SIZE) / factor) - PlacedKey.SEPARATOR_SIZE - size;
        return Math.max(min, Math.min(position, max));
    }

    private void resizeKey(PlacedKey key, KeySize size)
    {
        saveKey(key.withSize(size));
        finishEdit();
    }

    private void toggleKey(PlacedKey key)
    {
        TipTapShowConfig config = TipTapShowConfig.CONFIG.instance();
        List<String> disabledKeys = new ArrayList<>(config.disabledKeys);
        if (!disabledKeys.remove(key.id()))
        {
            disabledKeys.add(key.id());
        }
        config.disabledKeys = disabledKeys;
    }

    private void resetLayout()
    {
        TipTapShowConfig.CONFIG.instance().keyLayouts = Map.of();
        TipTapShowConfig.CONFIG.instance().disabledKeys = List.of();
        updateLayout();
        finishEdit();
    }

    private void saveKey(PlacedKey changedKey)
    {
        Map<String, KeyLayout> keyLayouts = new HashMap<>(TipTapShowConfig.CONFIG.instance().keyLayouts);
        // The other keys are saved as well, they would move out of the way otherwise
        for (PlacedKey key : layout.getKeys())
        {
            keyLayouts.put(key.id(), new KeyLayout(key.x(), key.y(), key.size()));
        }
        keyLayouts.put(changedKey.id(), new KeyLayout(changedKey.x(), changedKey.y(), changedKey.size()));
        TipTapShowConfig.CONFIG.instance().keyLayouts = keyLayouts;
        updateLayout();
    }

    private void finishEdit()
    {
        clickedKey = null;
        draggingKey = false;
        draggingOverlay = false;

        TipTapShowConfig config = TipTapShowConfig.CONFIG.instance();
        int minX = layout.getMinX();
        int minY = layout.getMinY();
        if (minX != 0 || minY != 0)
        {
            saveKey(layout.getKeys().getFirst());
            Map<String, KeyLayout> keyLayouts = new HashMap<>();
            config.keyLayouts.forEach((id, keyLayout) -> keyLayouts.put(id, new KeyLayout(keyLayout.x() - minX, keyLayout.y() - minY, keyLayout.size())));
            config.keyLayouts = keyLayouts;
            overlayX += PlacedKey.scale(minX);
            overlayY += PlacedKey.scale(minY);
            updateLayout();
        }
        if (overlayX != config.horizontalSlider / getGuiScale() || overlayY != config.verticalSlider / getGuiScale())
        {
            config.horizontalSlider = overlayX * getGuiScale();
            config.verticalSlider = overlayY * getGuiScale();
        }
    }

    private void updateLayout()
    {
        layout = new OverlayLayout(overlayX, overlayY);
        overlayX = layout.getX();
        overlayY = layout.getY();
    }

    private PlacedKey getKey(String id)
    {
        return layout.getKeys().stream().filter(key -> key.id().equals(id)).findFirst().orElseThrow();
    }

    private PlacedKey getKeyAt(double mouseX, double mouseY)
    {
        for (PlacedKey key : layout.getKeys().reversed())
        {
            if (key.createButton(overlayX, overlayY).contains(mouseX, mouseY))
            {
                return key;
            }
        }
        return null;
    }

    private int getHandleX()
    {
        return (layout.getLeft() + layout.getRight() - HANDLE_WIDTH) / 2;
    }

    private int getHandleY()
    {
        int aboveFrame = layout.getTop() - FRAME_MARGIN - HANDLE_HEIGHT;
        return aboveFrame >= 0 ? aboveFrame : layout.getBottom() + FRAME_MARGIN;
    }

    private boolean isHoveringOverFrame(double mouseX, double mouseY)
    {
        if (layout.getKeys().isEmpty())
        {
            return false;
        }
        boolean onHandle = mouseX >= getHandleX() && mouseX < getHandleX() + HANDLE_WIDTH && mouseY >= getHandleY() && mouseY < getHandleY() + HANDLE_HEIGHT;
        return onHandle || (mouseX >= layout.getLeft() && mouseX < layout.getRight() && mouseY >= layout.getTop() && mouseY < layout.getBottom());
    }
}