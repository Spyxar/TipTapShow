package com.spyxar.tiptapshow.components;

import com.mojang.blaze3d.platform.InputConstants;
import com.spyxar.tiptapshow.ClickCounter;
import com.spyxar.tiptapshow.CustomKeys;
import com.spyxar.tiptapshow.config.TipTapShowConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public record DisplayedKey(String text, boolean isPressed)
{
    public static final String JUMP_TEXT = "{jumpKey}";

    public static DisplayedKey of(KeyMapping key)
    {
        return new DisplayedKey(getText(key), key.isDown());
    }

    public static DisplayedKey of(InputConstants.Key key)
    {
        return new DisplayedKey(getName(key.getName(), key.getDisplayName()), CustomKeys.isPressed(key));
    }

    private static String getText(KeyMapping key)
    {
        Minecraft client = Minecraft.getInstance();
        String name = getName(key.saveString(), key.getTranslatedKeyMessage());
        if (key.equals(client.options.keyAttack))
        {
            return withCps(name, ClickCounter.getLeftCps());
        }
        else if (key.equals(client.options.keyUse))
        {
            return withCps(name, ClickCounter.getRightCps());
        }
        else if (key.equals(client.options.keyJump))
        {
            return JUMP_TEXT;
        }
        return name;
    }

    private static String withCps(String name, int clicks)
    {
        TipTapShowConfig.CpsType cpsType = TipTapShowConfig.CONFIG.instance().cpsType;
        if (cpsType == TipTapShowConfig.CpsType.ALWAYS || (cpsType == TipTapShowConfig.CpsType.ON_CLICK && clicks != 0))
        {
            return name + "\n" + clicks + " " + Component.translatable("text.tiptapshow.cps").getString();
        }
        return name;
    }

    private static String getName(String id, Component defaultName)
    {
        return switch (id)
        {
            case "key.mouse.left" -> Component.translatable("text.tiptapshow.lmb").getString();
            case "key.mouse.right" -> Component.translatable("text.tiptapshow.rmb").getString();
            default -> defaultName.getString().toUpperCase();
        };
    }
}