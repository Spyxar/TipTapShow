package com.spyxar.tiptapshow;

import com.mojang.blaze3d.platform.InputConstants;
import com.spyxar.tiptapshow.config.PositionGui;
import com.spyxar.tiptapshow.config.TipTapShowConfig;
import com.spyxar.tiptapshow.config.YaclScreenFactory;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//? if >=1.21.8 {
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
//?} else {
/*import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
*///?}
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TipTapShowMod implements ModInitializer
{
    //ToDo features:
    // Allow the adding of custom keys - for this to work we will likely need to write our own YACL controller and wrap that in a ListOption
    public static final String MOD_ID = "tiptapshow";

    public static TipTapShowMod instance = null;

    public static final Logger LOGGER = LogManager.getLogger("TipTapShow");

    private static final KeystrokeOverlay OVERLAY = new KeystrokeOverlay();

    //? if >=1.21.10 {
    public static final KeyMapping.Category MAIN_CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
    //?} else {
    /*public static final String MAIN_CATEGORY = "category.tiptapshow.main";
    *///?}

    @Override
    public void onInitialize()
    {
        instance = this;
        TipTapShowConfig.CONFIG.load();

        //? if >=1.21.8 {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(MOD_ID, "keystroke_overlay"), (context/*? if <26.4 {*//*, tickCounter*//*?}*/) -> OVERLAY.onHudRender(context));
        //?} else {
        /*HudRenderCallback.EVENT.register((context, tickCounter) -> OVERLAY.onHudRender(context));
        *///?}

        KeyMapping openConfigKeyMapping = registerUnboundKey("key.tiptapshow.openconfig");
        KeyMapping positionKeyMapping = registerUnboundKey("key.tiptapshow.openposition");
        KeyMapping toggleKeyMapping = registerUnboundKey("key.tiptapshow.toggleoverlay");
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (toggleKeyMapping.consumeClick())
            {
                TipTapShowConfig.CONFIG.instance().isEnabled = !TipTapShowConfig.CONFIG.instance().isEnabled;
                TipTapShowConfig.CONFIG.save();
            }
            if (openConfigKeyMapping.consumeClick())
            {
                if (FabricLoader.getInstance().isModLoaded("yet_another_config_lib_v3"))
                {
                    client.gui.setScreen(YaclScreenFactory.getModConfigScreenFactory(null));
                }
                else
                {
                    SystemToast.add(client./*? if >=26.2 {*/gui.toastManager()/*?} else {*/ /*getToastManager()*//*?}*/, SystemToast.SystemToastId.PERIODIC_NOTIFICATION, Component.translatable("toast.tiptapshow.openconfigfailed"), Component.translatable("toast.tiptapshow.yaclmissing"));
                    LOGGER.warn("Open config keybind was pressed, but YACL was not found.");
                }
            }
            if (positionKeyMapping.consumeClick())
            {
                client.gui.setScreen(new PositionGui(null));
            }
        });
    }

    private static KeyMapping registerUnboundKey(String name)
    {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(name, InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), MAIN_CATEGORY));
    }
}