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
        boolean isPressed = key.isDown();
        int fillColor = isPressed ? TipTapShowConfig.CONFIG.instance().pressedBackgroundColor.getRGB() : TipTapShowConfig.CONFIG.instance().backgroundColor.getRGB();
        int textColor;
        if (TipTapShowConfig.CONFIG.instance().rainbowMode)
        {
            maybeClearRainbowCache();
            textColor = getRainbowColor(this.x);
        }
        else if (isPressed)
        {
            textColor = TipTapShowConfig.CONFIG.instance().pressedKeyColor.getRGB();
        }
        else
        {
            textColor = TipTapShowConfig.CONFIG.instance().keyColor.getRGB();
        }

        //ToDo: Temporarily disabled until rounded backgrounds are fixed for every version (Ref: YaclScreenFactory:87)
//        if (TipTapShowConfig.CONFIG.instance().roundedBackground)
//        {
//            int red = fillColor & 0xff;
//            int green = (fillColor >> 8) & 0xff;
//            int blue = (fillColor >> 16) & 0xff;
//            int alpha = (fillColor >> 24) & 0xff;
//            //? if =1.21.4 {
//            /*// Swapping blue and red seems to produce the correct color somehow
//            Renderer2d.renderRoundedQuad(context.getMatrices(), new Color(blue / 255.0f, green / 255.0f, red / 255.0f, alpha / 255.0f), x, y, x+width, y+height, 5, 5);
//            *///?} else {
//            ExtendedDrawContext.drawRoundedRect(context, x, y, width, height, new Vector4f(5), new me.x150.renderer.util.Color(red / 255.0f, green / 255.0f, blue / 255.0f, alpha / 255.0f));
//            //?}
//        }
//        else
//        {
//            context.fill(x, y, x + width, y + height, fillColor);
//        }
        context.fill(x, y, x + width, y + height, fillColor);

        if (displayComponent.equals("{jumpKey}"))
        {
            renderJump(context, this, textColor);
            return;
        }

        Font font = Minecraft.getInstance().font;

        //ToDo:
        // When in GUI scale 1, the RMB + CPS doesn't render correctly, not sure what causes it or how to fix
        // When only rendering the first line (CpsType NEVER/ON_CLICK) it's fine
        //ToDo:
        // Component does not scale (properly) when using a displayFactor other than 1 (#7)
        if (displayComponent.contains("\n"))
        {
            String[] splitComponent = displayComponent.split("\n", 2);
            String firstLine = splitComponent[0];
            String secondLine = splitComponent[1];
            float firstLineX = width / 2F + x - font.width(firstLine) / 2F;
            float secondLineX = width / 2F + x - font.width(secondLine) / 2F;
            float lineY = height / 2F + y - font.lineHeight * 2 / 2F;

            renderComponent(context, firstLine, firstLineX, lineY, textColor);
            renderComponent(context, secondLine, secondLineX, lineY + font.lineHeight, textColor);
            return;
        }

        int letterWidth = font.width(displayComponent);
        float lineX = width / 2F + x - letterWidth / 2F;
        float lineY = height / 2F + y - font.lineHeight / 2F;

        renderComponent(context, displayComponent, lineX, lineY, textColor);
    }

    private static void renderJump(GuiGraphicsExtractor context, RenderableButton button, int textColor)
    {
        int letterWidth = (int) (button.width * 0.6);
        float lineX = button.width / 2F + button.x;
        float lineY = button.height / 2F + button.y;
        context.fill(Math.round(lineX - letterWidth / 2F), (int) lineY - 1, Math.round(lineX + letterWidth / 2F), (int) lineY, textColor);
    }

    private static void renderComponent(GuiGraphicsExtractor context, String text, float lineX, float lineY, int textColor)
    {
        context.text(Minecraft.getInstance().font, text, (int) lineX, (int) lineY, textColor, TipTapShowConfig.CONFIG.instance().keyShadow);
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
        if (cachedRainbowColors.containsKey(this.displayComponent))
        {
            return cachedRainbowColors.get(this.displayComponent);
        }

        float hue = (float) (lastUsedRainbowMillis % 1000L / 1000.0) + (float) (this.width + offset / this.width * (TipTapShowConfig.CONFIG.instance().rainbowOffset / 10.0));
        int newColor = Color.HSBtoRGB(hue, 1.0f, 1.0f);
        cachedRainbowColors.put(this.displayComponent, newColor);
        return newColor;
    }

    public void maybeClearRainbowCache()
    {
        //ToDo: this 7 should be dynamic, based on amount of keys displayed
        int framesToSkip = (5 + 1 - TipTapShowConfig.CONFIG.instance().rainbowSpeed) * 7;
        if (framesToSkip <= rainbowFramesSkipped)
        {
            cachedRainbowColors.clear();
            lastUsedRainbowMillis += 1000 / Math.max(Minecraft.getInstance().getFps(), 60);
            rainbowFramesSkipped = 0;
        }
        rainbowFramesSkipped++;
    }
}