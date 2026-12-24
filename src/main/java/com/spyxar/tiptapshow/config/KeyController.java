package com.spyxar.tiptapshow.config;

import com.mojang.blaze3d.platform.InputConstants;
import com.spyxar.tiptapshow.CustomKeys;
import dev.isxander.yacl3.api.Controller;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.utils.Dimension;
import dev.isxander.yacl3.gui.AbstractWidget;
import dev.isxander.yacl3.gui.YACLScreen;
import dev.isxander.yacl3.gui.controllers.ControllerWidget;
//? if >=1.21.10 {
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;

public record KeyController(Option<String> option) implements Controller<String>
{
    @Override
    public Component formatValue()
    {
        return CustomKeys.parse(option.pendingValue()).getDisplayName();
    }

    @Override
    public AbstractWidget provideWidget(YACLScreen screen, Dimension<Integer> widgetDimension)
    {
        return new KeyControllerWidget(this, screen, widgetDimension);
    }

    private static class KeyControllerWidget extends ControllerWidget<KeyController>
    {
        private boolean listening;

        private KeyControllerWidget(KeyController control, YACLScreen screen, Dimension<Integer> dimension)
        {
            super(control, screen, dimension);
        }

        //? if >=1.21.10 {
        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubled)
        {
            return onClicked(event.x(), event.y(), event.button());
        }

        @Override
        public boolean keyPressed(KeyEvent event)
        {
            return listening && setKey(InputConstants.getKey(event));
        }
        //?} else {
        /*@Override
        public boolean mouseClicked(double mouseX, double mouseY, int button)
        {
            return onClicked(mouseX, mouseY, button);
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers)
        {
            return listening && setKey(InputConstants.getKey(keyCode, scanCode));
        }
        *///?}

        private boolean onClicked(double mouseX, double mouseY, int button)
        {
            if (!isMouseOver(mouseX, mouseY) || !isAvailable())
            {
                listening = false;
                return false;
            }
            if (listening)
            {
                return setKey(InputConstants.Type.MOUSE.getOrCreate(button));
            }
            listening = true;
            playDownSound();
            return true;
        }

        private boolean setKey(InputConstants.Key key)
        {
            control.option().requestSet(key.getName());
            listening = false;
            return true;
        }

        @Override
        protected Component getValueText()
        {
            return listening ? Component.translatable("text.tiptapshow.presskey") : super.getValueText();
        }

        @Override
        protected int getHoveredControlWidth()
        {
            return getUnhoveredControlWidth();
        }

        @Override
        public void setFocused(boolean focused)
        {
            super.setFocused(focused);
            listening &= focused;
        }

        @Override
        public void unfocus()
        {
            super.unfocus();
            listening = false;
        }
    }
}