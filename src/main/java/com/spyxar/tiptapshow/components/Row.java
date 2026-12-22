package com.spyxar.tiptapshow.components;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class Row
{
    private static final int SEPARATOR_SIZE = 1;

    private final RenderableButton[] buttons;

    private final int x;
    private final int y;
    private final int width;
    private final int height;

    public int getWidth()
    {
        return width;
    }

    public int getHeight()
    {
        return height;
    }

    public int getBottom()
    {
        return y + height;
    }

    public Row(int x, int y, int width, int height, KeyMapping... keyBindings)
    {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        buttons = createRenderableButtonsForKeyBindings(keyBindings);
    }

    public RenderableButton[] createRenderableButtonsForKeyBindings(KeyMapping[] keyBindings)
    {
        RenderableButton[] renderableButtons = new RenderableButton[keyBindings.length];
        int amountOfButtons = keyBindings.length;
        int amountOfSeparators = amountOfButtons - 1;
        int buttonWidth = (this.width - amountOfSeparators * SEPARATOR_SIZE) / amountOfButtons;
        for (int i = 0; i < keyBindings.length; i++)
        {
            KeyMapping keyBinding = keyBindings[i];
            if (keyBinding == null)
            {
                continue;
            }
            int buttonX = this.x + buttonWidth * i + i * SEPARATOR_SIZE;

            renderableButtons[i] = new RenderableButton(buttonX, this.y, buttonWidth, this.height, keyBinding);
        }
        return renderableButtons;
    }

    public void draw(GuiGraphicsExtractor context)
    {
        for (RenderableButton button : buttons)
        {
            if (button == null)
            {
                continue;
            }
            button.draw(context);
        }
    }
}