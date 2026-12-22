package com.spyxar.tiptapshow.components;

import com.spyxar.tiptapshow.ClickCounter;
import com.spyxar.tiptapshow.config.TipTapShowConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class RenderableButton
{
    private static final int CORNER_RADIUS = 5;

    private final int x;
    private final int y;
    private final int width;
    private final int height;

    private final KeyMapping key;
    private final String displayComponent;

    private static final Map<String, Integer> cachedRainbowColors = new HashMap<>();

    private static long lastUsedRainbowMillis = 0;
    private static int rainbowFramesSkipped = 0;

    public RenderableButton(int x, int y, int width, int height, KeyMapping key)
    {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.key = key;
        this.displayComponent = getDisplayComponent(key);
    }

    public void draw(GuiGraphicsExtractor context)
    {
        TipTapShowConfig config = TipTapShowConfig.CONFIG.instance();
        int fillColor = key.isDown() ? config.pressedBackgroundColor.getRGB() : config.backgroundColor.getRGB();
        int textColor;
        if (config.rainbowMode)
        {
            textColor = getRainbowColor(this.x);
        }
        else if (key.isDown())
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

        if (displayComponent.equals("{jumpKey}"))
        {
            drawJump(context, textColor);
        }
        else
        {
            drawLines(context, displayComponent.split("\n"), textColor);
        }
    }

    private void drawRoundedBackground(GuiGraphicsExtractor context, int color)
    {
        // The parts may not overlap, that would be visible as the color can be translucent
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
        float scale = (float) TipTapShowConfig.CONFIG.instance().displayFactor;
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

    private static String getDisplayComponent(KeyMapping key)
    {
        Minecraft client = Minecraft.getInstance();
        if (key.equals(client.options.keyAttack))
        {
            return getDisplayComponentForUseOrAttackKey(key, ClickCounter.getLeftCps());
        }
        else if (key.equals(client.options.keyUse))
        {
            return getDisplayComponentForUseOrAttackKey(key, ClickCounter.getRightCps());
        }
        else if (key.equals(client.options.keyJump))
        {
            return "{jumpKey}";
        }
        return getKeyName(key);
    }

    private static String getDisplayComponentForUseOrAttackKey(KeyMapping key, int clicks)
    {
        String name = getKeyName(key);
        if (!shouldRenderCps(clicks))
        {
            return name;
        }
        return name + "\n" + clicks + " " + Component.translatable("text.tiptapshow.cps").getString();
    }

    private static String getKeyName(KeyMapping key)
    {
        return switch (key.saveString())
        {
            case "key.mouse.left" -> Component.translatable("text.tiptapshow.lmb").getString();
            case "key.mouse.right" -> Component.translatable("text.tiptapshow.rmb").getString();
            default -> key.getTranslatedKeyMessage().getString().toUpperCase();
        };
    }

    private static boolean shouldRenderCps(int clicks)
    {
        return TipTapShowConfig.CONFIG.instance().cpsType == TipTapShowConfig.CpsType.ALWAYS || (TipTapShowConfig.CONFIG.instance().cpsType == TipTapShowConfig.CpsType.ON_CLICK && clicks != 0);
    }

    public int getRainbowColor(double offset)
    {
        return cachedRainbowColors.computeIfAbsent(displayComponent, text -> {
            float hue = (float) (lastUsedRainbowMillis % 1000L / 1000.0) + (float) (this.width + offset / this.width * (TipTapShowConfig.CONFIG.instance().rainbowOffset / 10.0));
            return Color.HSBtoRGB(hue, 1.0f, 1.0f);
        });
    }

    public static void updateRainbow()
    {
        rainbowFramesSkipped++;
        if (rainbowFramesSkipped > 5 - TipTapShowConfig.CONFIG.instance().rainbowSpeed)
        {
            cachedRainbowColors.clear();
            lastUsedRainbowMillis += 1000 / Math.max(Minecraft.getInstance().getFps(), 60);
            rainbowFramesSkipped = 0;
        }
    }
}