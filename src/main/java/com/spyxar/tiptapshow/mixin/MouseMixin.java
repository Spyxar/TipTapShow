package com.spyxar.tiptapshow.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import com.spyxar.tiptapshow.ClickCounter;
import com.spyxar.tiptapshow.CustomKeys;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
//? if >=1.21.10
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseMixin
{
    //? if >=1.21.10 {
    @Inject(method = "onButton", at = @At("HEAD"))
    public void tiptapshow$onMouseButton(long window, MouseButtonInfo input, int action, CallbackInfo ci)
    {
        int button = input.button();
    //?} else {
    /*@Inject(method = "onPress", at = @At("HEAD"))
    public void tiptapshow$onMouseButton(long window, int button, int action, int mods, CallbackInfo ci)
    {
    *///?}
        CustomKeys.setMouseButtonPressed(button, action == InputConstants.PRESS);
        if (action != InputConstants.PRESS)
        {
            return;
        }
        if (Minecraft.getInstance().gui.screen() != null)
        {
            return;
        }

        if (button == InputConstants.MOUSE_BUTTON_RIGHT)
        {
            ClickCounter.registerRightClick();
        }
        if (button == InputConstants.MOUSE_BUTTON_LEFT)
        {
            ClickCounter.registerLeftClick();
        }
    }
}