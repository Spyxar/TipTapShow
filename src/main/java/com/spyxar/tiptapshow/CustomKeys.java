package com.spyxar.tiptapshow;

import com.mojang.blaze3d.platform.InputConstants;
import com.spyxar.tiptapshow.config.TipTapShowConfig;
import net.minecraft.client.Minecraft;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CustomKeys
{
    private static final Set<Integer> pressedMouseButtons = new HashSet<>();

    public static List<InputConstants.Key> getConfigured()
    {
        return TipTapShowConfig.CONFIG.instance().customKeys.stream()
                .map(CustomKeys::parse)
                .filter(key -> !key.equals(InputConstants.UNKNOWN))
                .distinct()
                .toList();
    }

    public static InputConstants.Key parse(String name)
    {
        try
        {
            return InputConstants.getKey(name);
        }
        catch (IllegalArgumentException e)
        {
            return InputConstants.UNKNOWN;
        }
    }

    public static void setMouseButtonPressed(int button, boolean pressed)
    {
        if (pressed)
        {
            pressedMouseButtons.add(button);
        }
        else
        {
            pressedMouseButtons.remove(button);
        }
    }

    public static boolean isPressed(InputConstants.Key key)
    {
        if (Minecraft.getInstance().gui.screen() != null)
        {
            return false;
        }
        if (key.getType() == InputConstants.Type.MOUSE)
        {
            return pressedMouseButtons.contains(key.getValue());
        }
        if (key.getType() != InputConstants.Type.KEYBOARD)
        {
            // Keys only known by their scancode can't be polled
            return false;
        }
        //? if >=26.3 {
        return InputConstants.isKeyDown(key.getValue());
        //?} else if >=1.21.10 {
        /*return InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), key.getValue());
        *///?} else {
        /*return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), key.getValue());
        *///?}
    }
}