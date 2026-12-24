package com.spyxar.tiptapshow.components;

import com.spyxar.tiptapshow.config.TipTapShowConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.awt.*;

public class RenderableButton
{
    private static final int CORNER_RADIUS = 5;
    private static final int DISABLED_BACKGROUND_COLOR = 0xAA3C3C3C;
    private static final int DISABLED_KEY_COLOR = 0xFF8C8C8C;

    private final int x;
    private final int y;
    private final int width;
    private final int height;

    private final DisplayedKey key;
    private final boolean disabled;

    private static long lastUsedRainbowMillis = 0;
    private static int rainbowFramesSkipped = 0;

    public RenderableButton(int x, int y, int width, int height, DisplayedKey key, boolean disabled)
    {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.key = key;
        this.disabled = disabled;
    }

    public void draw(GuiGraphicsExtractor context)
    {
        TipTapShowConfig config = TipTapShowConfig.CONFIG.instance();
        int fillColor = key.isPressed() ? config.pressedBackgroundColor.getRGB() : config.backgroundColor.getRGB();
        int textColor;
        if (disabled)
        {
            fillColor = DISABLED_BACKGROUND_COLOR;
            textColor = DISABLED_KEY_COLOR;
        }
        else if (config.rainbowMode)
        {
            textColor = getRainbowColor(this.x);
        }
        else if (key.isPressed())
        {
            textColor = config.pressedKeyColor.getRGB();
        }
        else
        {
            textColor = config.keyColor.getRGB();
        }

        if (config.roundedBackground)
        {
            drawRoundedBackground(context, fillColor);
        }
        else
        {
            context.fill(x, y, x + width, y + height, fillColor);
        }

        if (key.text().equals(DisplayedKey.JUMP_TEXT))
        {
            drawJump(context, textColor);
        }
        else
        {
            drawLines(context, getLines(), textColor);
        }
    }

    public boolean contains(double mouseX, double mouseY)
    {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    private void drawRoundedBackground(GuiGraphicsExtractor context, int color)
    {
        // Parts can't overlap, that would be visible when the color is translucent
        context.fill(x, y + CORNER_RADIUS, x + width, y + height - CORNER_RADIUS, color);
        for (int i = 0; i < CORNER_RADIUS; i++)
        {
            double distance = CORNER_RADIUS - i - 0.5;
            int inset = CORNER_RADIUS - (int) Math.round(Math.sqrt(CORNER_RADIUS * CORNER_RADIUS - distance * distance));
            context.fill(x + inset, y + i, x + width - inset, y + i + 1, color);
            context.fill(x + inset, y + height - i - 1, x + width - inset, y + height - i, color);
        }
    }

    private void drawJump(GuiGraphicsExtractor context, int textColor)
    {
        int lineWidth = (int) (width * 0.6);
        float centerX = width / 2F + x;
        int bottom = (int) (height / 2F + y);
        context.fill(Math.round(centerX - lineWidth / 2F), bottom - 1, Math.round(centerX + lineWidth / 2F), bottom, textColor);
    }

    private void drawLines(GuiGraphicsExtractor context, String[] lines, int textColor)
    {
        Font font = Minecraft.getInstance().font;

        // Long key names are shrunk to stay within the button
        float scale = (float) Math.min(TipTapShowConfig.CONFIG.instance().displayFactor, (height - 2.0) / (font.lineHeight * lines.length));
        for (String line : lines)
        {
            scale = Math.min(scale, (width - 2F) / Math.max(1, font.width(line)));
        }

        float lineHeight = font.lineHeight * scale;
        float top = y + (height - lineHeight * lines.length) / 2F;
        for (int i = 0; i < lines.length; i++)
        {
            float left = x + (width - font.width(lines[i]) * scale) / 2F;
            // Text has to start on a whole pixel, it gets distorted on low GUI scales otherwise
            drawText(context, font, lines[i], (int) left, (int) (top + lineHeight * i), scale, textColor);
        }
    }

    private String[] getLines()
    {
        String[] lines = key.text().split("\n", 2);
        double nameWidth = Minecraft.getInstance().font.width(lines[0]) * TipTapShowConfig.CONFIG.instance().displayFactor;
        if (nameWidth > width - 2)
        {
            lines[0] = lines[0].replace(' ', '\n');
        }
        return String.join("\n", lines).split("\n");
    }

    private static void drawText(GuiGraphicsExtractor context, Font font, String text, int x, int y, float scale, int color)
    {
        //? if >=1.21.8 {
        context.pose().pushMatrix();
        context.pose().translate(x, y);
        context.pose().scale(scale, scale);
        //?} else {
        /*context.pose().pushPose();
        context.pose().translate(x, y, 0);
        context.pose().scale(scale, scale, 1);
        *///?}

        context.text(font, text, 0, 0, color, TipTapShowConfig.CONFIG.instance().keyShadow);

        context.pose()./*? if >=1.21.8 {*/popMatrix()/*?} else {*/ /*popPose()*//*?}*/;
    }

    private static int getRainbowColor(int x)
    {
        TipTapShowConfig config = TipTapShowConfig.CONFIG.instance();
        double time = lastUsedRainbowMillis % 1000L / 1000.0;
        double offset = x / (KeySize.LARGE.getWidth() * config.displayFactor) * (config.rainbowOffset / 10.0);
        return Color.HSBtoRGB((float) (time - offset), 1.0f, 1.0f);
    }

    public static void updateRainbow()
    {
        rainbowFramesSkipped++;
        if (rainbowFramesSkipped > 5 - TipTapShowConfig.CONFIG.instance().rainbowSpeed)
        {
            lastUsedRainbowMillis += 1000 / Math.max(Minecraft.getInstance().getFps(), 60);
            rainbowFramesSkipped = 0;
        }
    }
}