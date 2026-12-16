package com.dupernite.duperautowalk.event;

import com.dupernite.duperautowalk.DuperAutoWalk;
import com.dupernite.duperautowalk.client.AutoWalkController;
import com.mojang.blaze3d.platform.InputConstants;
//? if fabric {
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else {
/*import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
*///?}
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

//? if neoforge {
/*@EventBusSubscriber(modid = DuperAutoWalk.MOD_ID, value = Dist.CLIENT)
*///?}
public class keyInputHandler {
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(DuperAutoWalk.MOD_ID, "key_category")
    );
    public static final String KEY_AUTO_WALK = "key.duperautowalk.autowalk";
    public static final String KEY_OPEN_CONFIG = "key.duperautowalk.config";

    public static KeyMapping autoWalkKey;
    public static KeyMapping configKey;

    private static KeyMapping createAutoWalkKey() {
        return new KeyMapping(
                KEY_AUTO_WALK,
                InputConstants.KEY_Z,
                CATEGORY
        );
    }

    private static KeyMapping createConfigKey() {
        return new KeyMapping(
                KEY_OPEN_CONFIG,
                InputConstants.UNKNOWN.getValue(),
                CATEGORY
        );
    }

    //? if fabric {
    public static void register() {
        autoWalkKey = KeyMappingHelper.registerKeyMapping(createAutoWalkKey());
        configKey = KeyMappingHelper.registerKeyMapping(createConfigKey());
        ClientTickEvents.END_CLIENT_TICK.register(AutoWalkController::onClientTickEnd);
    }
    //?} else {
    /*@SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        autoWalkKey = createAutoWalkKey();
        configKey = createConfigKey();
        event.register(autoWalkKey);
        event.register(configKey);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        AutoWalkController.onClientTickEnd(Minecraft.getInstance());
    }
    *///?}
}
