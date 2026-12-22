//~ component_text
//~ minecraft_minecraftclient
package com.spyxar.tiptapshow.config;

import com.spyxar.tiptapshow.TipTapShowMod;
import com.spyxar.tiptapshow.components.Row;
import net.minecraft.network.chat.Component;
import net.minecraft.client.Minecraft;
//? if >=26.4 {
import net.minecraft.client.gui.narration.NarrationTrigger;
import net.minecraft.client.gui.GuiPipeline;
//?}
//? if >=26.1 {
import net.minecraft.client.renderer./*? if >=26.4 {*/pipeline.RenderPipelines/*?} else {*/ /*RenderPipelines*//*?}*/;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.narration.NarratableEntry;
//?} else {
/*//? if >1.21.5 {
import net.minecraft.client.gl.RenderPipelines;
//?}
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.*;
//? if >1.21.4
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.Window;
import net.minecraft.screen.ScreenComponents;
import net.minecraft.util.Identifier;
*///?}

import java.util.ArrayList;
import java.util.function.Consumer;

public class PositionGui extends Screen
{
    public static final int ROW_SEPARATOR_SIZE = 1;
    public static final int ROW_WIDTH = 77;
    public static final int ROW_HEIGHT_NORMAL = 25;
    public static final int ROW_HEIGHT_SMALL = 20;

    private PositionWidget widget;

    private boolean dragging;
    private int dragX;
    private int dragY;

    private final Screen parent;

    //ToDo: Use Component.translatable
    //? if >=26.1 {
    public PositionGui(Screen previous)
    {
        super(Component.literal("Positioning"));
        parent = previous;
    }
    //?} else {
    /*public PositionGui(Screen previous)
    {
        super(Component.literal("Positioning"));
        parent = previous;
    }
    *///?}

    @Override
    protected void init()
    {
//        TipTapShowConfig config = TipTapShowMod.config;

        //? if >=26.1 {
        if (minecraft == null)
        {
            TipTapShowMod.LOGGER.error("Client was null, failed to open positioning screen.");
            return;
        }

        widget = new PositionWidget(TipTapShowConfig.CONFIG.instance().horizontalSlider / minecraft.getWindow().getGuiScale(), TipTapShowConfig.CONFIG.instance().verticalSlider / minecraft.getWindow().getGuiScale(), 200, 50);

        this.addWidget(widget);

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, (button) -> onClose())
                .pos(this.width / 2 - 100, this.height - 27)
                .size(200, 20)
                .build());
        //?} else {
        /*if (client == null)
        {
            TipTapShowMod.LOGGER.error("Client was null, failed to open positioning screen.");
            return;
        }

        //? if <1.21.8 {
        /^widget = new PositionWidget((int) (TipTapShowConfig.CONFIG.instance().horizontalSlider / client.getWindow().getScaleFactor()), (int) (TipTapShowConfig.CONFIG.instance().verticalSlider / client.getWindow().getScaleFactor()), 200, 50);
        ^///?} else {
        widget = new PositionWidget(TipTapShowConfig.CONFIG.instance().horizontalSlider / client.getWindow().getScaleFactor(), TipTapShowConfig.CONFIG.instance().verticalSlider / client.getWindow().getScaleFactor(), 200, 50);
        //?}
        this.addSelectableChild(widget);

        this.addDrawableChild(ButtonWidget.builder(ScreenComponents.DONE, (button) -> close())
                .position(this.width / 2 - 100, this.height - 27)
                .size(200, 20)
                .build());
        *///?}
    }

    @Override
    //? if >=26.1 {
    public void onClose()
    {
        if (minecraft == null)
        {
            TipTapShowMod.LOGGER.error("Client was null, failed to save position and close screen.");
            return;
        }
        minecraft/*? if >=26.2 {*/.gui.setScreen(parent)/*?} else {*/ /*.setScreen(parent) *//*?}*/;

        TipTapShowConfig.CONFIG.instance().horizontalSlider = widget.getX() * minecraft.getWindow().getGuiScale();
        TipTapShowConfig.CONFIG.instance().verticalSlider = widget.getY() * minecraft.getWindow().getGuiScale();
        TipTapShowConfig.CONFIG.save();
    }
    //?} else {
    /*public void close()
    {
        if (client == null)
        {
            TipTapShowMod.LOGGER.error("Client was null, failed to save position and close screen.");
            return;
        }
        client.setScreen(parent);

        //? if <1.21.8 {
        /^TipTapShowConfig.CONFIG.instance().horizontalSlider = (int) (widget.getX() * client.getWindow().getScaleFactor());
        TipTapShowConfig.CONFIG.instance().verticalSlider = (int) (widget.getY() * client.getWindow().getScaleFactor());
        ^///?} else {
        TipTapShowConfig.CONFIG.instance().horizontalSlider = widget.getX() * client.getWindow().getScaleFactor();
        TipTapShowConfig.CONFIG.instance().verticalSlider = widget.getY() * client.getWindow().getScaleFactor();
        //?}
        TipTapShowConfig.CONFIG.save();
    }
    *///?}

    @Override
    //? if >=26.4 {
    public void extractRenderState(GuiGraphicsExtractor graphics)
    {
        super.extractBackground(graphics);
        widget.extractRenderState(graphics);
        super.extractRenderState(graphics);
    }
    //?} else if >=26.1 {
    /*public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta)
    {
        super.extractBackground(context, mouseX, mouseY, delta);
        widget.extractRenderState(context, mouseX, mouseY, delta);
        super.extractRenderState(context, mouseX, mouseY, delta);
    }
    *///?} else {
    /*public void render(DrawContext context, int mouseX, int mouseY, float delta)
    {
        super.renderBackground(context, mouseX, mouseY, delta);

        widget.render(context, mouseX, mouseY, delta);

        super.render(context, mouseX, mouseY, delta);
    }
    *///?}

    @Override
    //? if >=26.4 {
    public void extractBackground(GuiGraphicsExtractor graphics)
    {

    }
    //?} else if >=26.1 {
    /*public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta)
    {
    }
    *///?} else {
    /*public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta)
    {
    }
    *///?}

    @Override
    public void mouseMoved(double mouseX, double mouseY)
    {
        if (dragging)
        {
            //? if >=26.1 {
            var window = Minecraft.getInstance().getWindow();

            int maxX = window.getGuiScaledWidth() - widget.getWidth();
            int newX = Math.max(0, Math.min((int) (mouseX - dragX), maxX));

            int maxY = window.getGuiScaledHeight() - widget.getHeight();
            int newY = Math.max(0, Math.min((int) (mouseY - dragY), maxY));
            //?} else {
            /*Window window = Minecraft.getInstance().getWindow();

            int maxX = window.getScaledWidth() - widget.getWidth();
            int newX = Math.max(0, Math.min((int) (mouseX - dragX), maxX));

            int maxY = window.getScaledHeight() - widget.getHeight();
            int newY = Math.max(0, Math.min((int) (mouseY - dragY), maxY));
            *///?}

            widget.setX(newX);
            widget.setY(newY);
        }
    }

    //? if >=26.1 {
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled)
    {
        if (event.button() == /*? if >=26.3 {*/ InputConstants.MOUSE_BUTTON_LEFT /*?} else {*/ /*0 *//*?}*/)
        {
            if (isHoveringOverWidget(event.x(), event.y()))
            {
                dragging = true;
                dragX = (int) (event.x() - widget.getX());
                dragY = (int) (event.y() - widget.getY());
                return true;
            }
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event)
    {
        if (event.button() == /*? if >=26.3 {*/ InputConstants.MOUSE_BUTTON_LEFT /*?} else {*/ /*0 *//*?}*/ && dragging)
        {
            dragging = false;
        }
        return true;
    }
    //?} else if >=1.21.10 {
    /*@Override
    public boolean mouseClicked(Click click, boolean doubled)
    {
        if (click.button() == 0)
        {
            if (isHoveringOverWidget(click.x(), click.y()))
            {
                dragging = true;
                dragX = (int) (click.x() - widget.getX());
                dragY = (int) (click.y() - widget.getY());
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(Click click)
    {
        if (click.button() == 0 && dragging)
        {
            dragging = false;
        }
        return true;
    }
    *///?} else {
    /*@Override
    public boolean mouseClicked(double mouseX, double mouseY, int button)
    {
        if (button == 0)
        {
            if (isHoveringOverWidget(mouseX, mouseY))
            {
                dragging = true;
                dragX = (int) (mouseX - widget.getX());
                dragY = (int) (mouseY - widget.getY());
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button)
    {
        if (button == 0 && dragging)
        {
            dragging = false;
        }
        return true;
    }
    *///?}

    public boolean isHoveringOverWidget(double mouseX, double mouseY)
    {
        return mouseX > widget.getX() && mouseX < widget.getX() + widget.getWidth() && mouseY > widget.getY() && mouseY < widget.getY() + widget.getHeight();
    }

    //? if >=26.1 {
    class PositionWidget implements Renderable, GuiEventListener, LayoutElement, NarratableEntry
    {
        protected int width;
        protected int height;
        private int x;
        private int y;

        private boolean focused;
        protected boolean hovered;

        public PositionWidget(int x, int y, int width, int height)
        {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        @Override
        //? if >=26.4 {
        public void extractRenderState(GuiGraphicsExtractor graphics)
        //?} else {
        /*public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta)
        *///?}
        {
            //? if >=26.4 {
            // Too lazy to write conditions for context
            GuiGraphicsExtractor context = graphics;
            this.hovered = graphics.mouseX() >= this.getX() && graphics.mouseY() >= this.getY() && graphics.mouseX() < this.getX() + this.width && graphics.mouseY() < this.getY() + this.height;
            //?} else {
            /*this.hovered = mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;
            *///?}

            TipTapShowConfig config = TipTapShowConfig.CONFIG.instance();
            Minecraft client = Minecraft.getInstance();
            if (client == null)
            {
                TipTapShowMod.LOGGER.error("Client was null, making all renders fail.");
                return;
            }

            ArrayList<Row> unfinishedRows = new ArrayList<>();
            int updatedRowWidth = (int) (ROW_WIDTH * config.displayFactor);
            int updatedRowHeightNormal = (int) (ROW_HEIGHT_NORMAL * config.displayFactor);
            int updatedRowHeightSmall = (int) (ROW_HEIGHT_SMALL * config.displayFactor);
            while ((updatedRowWidth - 2) % 3 != 0 || (updatedRowWidth - 1) % 2 != 0)
            {
                updatedRowWidth++;
            }
            if (config.showMovement)
            {
                unfinishedRows.add(new Row(x, 0, updatedRowWidth, updatedRowHeightNormal, null, client.options.keyUp, null));
                unfinishedRows.add(new Row(x, 0, updatedRowWidth, updatedRowHeightNormal, client.options.keyLeft, client.options.keyDown, client.options.keyRight));
            }
            if (config.showClick)
            {
                unfinishedRows.add(new Row(x, 0, updatedRowWidth, updatedRowHeightNormal, client.options.keyAttack, client.options.keyUse));
            }
            if (config.showJump)
            {
                unfinishedRows.add(new Row(x, 0, updatedRowWidth, updatedRowHeightSmall, client.options.keyJump));
            }

            ArrayList<Row> rows = new ArrayList<>();
            for (int i = 0; i < unfinishedRows.size(); i++)
            {
                Row row = unfinishedRows.get(i);
                int height = this.y + ROW_SEPARATOR_SIZE * i;
                for (int j = 0; j < i; j++)
                {
                    height += rows.get(j).getHeight();
                }
                row.setY(height);
                rows.add(row);
            }
            for (Row row : rows)
            {
                row.render(context);
            }

            int rowHeight = 0;
            for (Row row : rows)
            {
                rowHeight += row.getHeight();
            }
            setHeight(rowHeight);
            setWidth(updatedRowWidth);

            context.fill(this.x, this.y, this.x + updatedRowWidth, rows.getLast().getY() + rows.getLast().getHeight(), 0x373dff47);
            Identifier texture = Identifier.parse(TipTapShowMod.MOD_ID + ":textures/positionguitexture.png");
            context.blit(/*? if >=26.4 {*/GuiPipeline.TEXTURED/*?} else {*/ /*RenderPipelines.GUI_TEXTURED*//*?}*/, texture, this.x - 4, this.y - 4,
                    0, 0,
                    16, 16, 6, 6, 16, 16);
            context.blit(/*? if >=26.4 {*/GuiPipeline.TEXTURED/*?} else {*/ /*RenderPipelines.GUI_TEXTURED*//*?}*/, texture, this.x + this.width - 12, this.y - 4,
                    10, 0,
                    16, 16, 6, 6, 16, 16);
            context.blit(/*? if >=26.4 {*/GuiPipeline.TEXTURED/*?} else {*/ /*RenderPipelines.GUI_TEXTURED*//*?}*/, texture, this.x - 4, this.y + this.height - 9,
                    0, 10,
                    16, 16, 6, 6, 16, 16);
            context.blit(/*? if >=26.4 {*/GuiPipeline.TEXTURED/*?} else {*/ /*RenderPipelines.GUI_TEXTURED*//*?}*/, texture, this.x + this.width - 12, this.y + this.height - 9,
                    10, 10,
                    16, 16, 6, 6, 16, 16);
        }

        @Override
        public boolean isMouseOver(double mouseX, double mouseY)
        {
            return mouseX >= (double) this.getX() && mouseY >= (double) this.getY() && mouseX < (double) (this.getX() + this.width) && mouseY < (double) (this.getY() + this.height);
        }

        @Override
        public void setFocused(boolean focused)
        {
            this.focused = focused;
        }

        @Override
        public boolean isFocused()
        {
            return this.focused;
        }

        public boolean isHovered()
        {
            return this.hovered;
        }

        @Override
        public net.minecraft.client.gui.navigation.ScreenRectangle getRectangle()
        {
            return net.minecraft.client.gui.layouts.LayoutElement.super.getRectangle();
        }

        @Override
        //? if >=26.4 {
        public NarrationPriority narrationPriority(NarrationTrigger narrationTrigger)
            //?} else {
            /*public NarrationPriority narrationPriority()
             *///?}
        {
            if (this.isFocused())
            {
                return NarrationPriority.FOCUSED;
            }
            else
            {
                return this.hovered ? NarrationPriority.HOVERED : NarrationPriority.NONE;
            }
        }

        @Override
        public void setX(int x)
        {
            this.x = x;
        }

        @Override
        public void setY(int y)
        {
            this.y = y;
        }

        @Override
        public int getX()
        {
            return this.x;
        }

        @Override
        public int getY()
        {
            return this.y;
        }

        public void setWidth(int width)
        {
            this.width = width;
        }

        @Override
        public int getWidth()
        {
            return this.width;
        }

        public void setHeight(int height)
        {
            this.height = height;
        }

        @Override
        public int getHeight()
        {
            return this.height;
        }

        @Override
        public void visitWidgets(Consumer<net.minecraft.client.gui.components.AbstractWidget> consumer)
        {
        }

        @Override
        public void updateNarration(net.minecraft.client.gui.narration.NarrationElementOutput builder)
        {
        }
    }
    //?} else {
    /*class PositionWidget implements Drawable, Element, Widget, Selectable
    {
        protected int width;
        protected int height;
        private int x;
        private int y;

        private boolean focused;
        protected boolean hovered;

        public PositionWidget(int x, int y, int width, int height)
        {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta)
        {
            this.hovered = mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;

            TipTapShowConfig config = TipTapShowConfig.CONFIG.instance();
            Minecraft client = Minecraft.getInstance();
            if (client == null)
            {
                TipTapShowMod.LOGGER.error("Client was null, making all renders fail.");
                return;
            }

            ArrayList<Row> unfinishedRows = new ArrayList<>();
            int updatedRowWidth = (int) (ROW_WIDTH * config.displayFactor);
            int updatedRowHeightNormal = (int) (ROW_HEIGHT_NORMAL * config.displayFactor);
            int updatedRowHeightSmall = (int) (ROW_HEIGHT_SMALL * config.displayFactor);
            while ((updatedRowWidth - 2) % 3 != 0 || (updatedRowWidth - 1) % 2 != 0)
            {
                updatedRowWidth++;
            }
            if (config.showMovement)
            {
                unfinishedRows.add(new Row(x, 0, updatedRowWidth, updatedRowHeightNormal, null, client.options.forwardKey, null));
                unfinishedRows.add(new Row(x, 0, updatedRowWidth, updatedRowHeightNormal, client.options.leftKey, client.options.backKey, client.options.rightKey));
            }
            if (config.showClick)
            {
                unfinishedRows.add(new Row(x, 0, updatedRowWidth, updatedRowHeightNormal, client.options.attackKey, client.options.useKey));
            }
            if (config.showJump)
            {
                unfinishedRows.add(new Row(x, 0, updatedRowWidth, updatedRowHeightSmall, client.options.jumpKey));
            }

            ArrayList<Row> rows = new ArrayList<>();
            //Height calculations
            for (int i = 0; i < unfinishedRows.size(); i++)
            {
                Row row = unfinishedRows.get(i);
                int height = this.y + ROW_SEPARATOR_SIZE * i;
                for (int j = 0; j < i; j++)
                {
                    height += rows.get(j).getHeight();
                }
                row.setY(height);
                rows.add(row);
            }
            for (Row row : rows)
            {
                row.render(context);
            }

            int rowHeight = 0;
            for (Row row : rows)
            {
                rowHeight += row.getHeight();
            }
            setHeight(rowHeight);
            setWidth(updatedRowWidth);

            context.fill(this.x, this.y, this.x + updatedRowWidth, rows.getLast().getY() + rows.getLast().getHeight(), 0x373dff47);
            Identifier texture = Identifier.of(TipTapShowMod.MOD_ID, "textures/positionguitexture.png");
            //? if >=1.21.8 {
            context.drawComponenture(RenderPipelines.GUI_TEXTURED, texture, this.x - 4, this.y - 4,
                    0, 0,
                    16, 16, 6, 6, 16, 16);
            context.drawComponenture(RenderPipelines.GUI_TEXTURED, texture, this.x + this.width - 12, this.y - 4,
                    10, 0,
                    16, 16, 6, 6, 16, 16);
            context.drawComponenture(RenderPipelines.GUI_TEXTURED, texture, this.x - 4, this.y + this.height - 9,
                    0, 10,
                    16, 16, 6, 6, 16, 16);
            context.drawComponenture(RenderPipelines.GUI_TEXTURED, texture, this.x + this.width - 12, this.y + this.height - 9,
                    10, 10,
                    16, 16, 6, 6, 16, 16);
            //?} else if >1.21.4 {
            /^context.drawComponenture(RenderLayer::getGuiComponentured, texture, this.x - 4, this.y - 4,
                    0, 0,
                    16, 16, 6, 6, 16, 16);
            context.drawComponenture(RenderLayer::getGuiComponentured, texture, this.x + this.width - 12, this.y - 4,
                    10, 0,
                    16, 16, 6, 6, 16, 16);
            context.drawComponenture(RenderLayer::getGuiComponentured, texture, this.x - 4, this.y + this.height - 9,
                    0, 10,
                    16, 16, 6, 6, 16, 16);
            context.drawComponenture(RenderLayer::getGuiComponentured, texture, this.x + this.width - 12, this.y + this.height - 9,
                    10, 10,
                    16, 16, 6, 6, 16, 16);
            ^///?}
        }

        @Override
        public boolean isMouseOver(double mouseX, double mouseY)
        {
            return mouseX >= (double) this.getX() && mouseY >= (double) this.getY() && mouseX < (double) (this.getX() + this.width) && mouseY < (double) (this.getY() + this.height);
        }

        @Override
        public void setFocused(boolean focused)
        {
            this.focused = focused;
        }

        @Override
        public boolean isFocused()
        {
            return this.focused;
        }

        public boolean isHovered()
        {
            return this.hovered;
        }

        @Override
        public ScreenRect getNavigationFocus()
        {
            return Element.super.getNavigationFocus();
        }

        @Override
        public SelectionType getType()
        {
            if (this.isFocused())
            {
                return SelectionType.FOCUSED;
            }
            else
            {
                return this.hovered ? SelectionType.HOVERED : SelectionType.NONE;
            }
        }

        @Override
        public void setX(int x)
        {
            this.x = x;
        }

        @Override
        public void setY(int y)
        {
            this.y = y;
        }

        @Override
        public int getX()
        {
            return this.x;
        }

        @Override
        public int getY()
        {
            return this.y;
        }

        public void setWidth(int width)
        {
            this.width = width;
        }

        @Override
        public int getWidth()
        {
            return this.width;
        }

        public void setHeight(int height)
        {
            this.height = height;
        }

        @Override
        public int getHeight()
        {
            return this.height;
        }

        @Override
        public void forEachChild(Consumer<ClickableWidget> consumer)
        {
        }

        @Override
        public void appendNarrations(NarrationMessageBuilder builder)
        {
        }
    }
    *///?}
}