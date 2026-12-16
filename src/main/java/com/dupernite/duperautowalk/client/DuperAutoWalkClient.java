package com.dupernite.duperautowalk.client;

import com.dupernite.duperautowalk.DuperAutoWalk;
//? if fabric {
import com.dupernite.duperautowalk.event.keyInputHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
//?} else {
/*import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
//? if >=26.4 {
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
//?} else {
/^import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
^///?}
*///?}
import net.minecraft.resources.Identifier;

//? if fabric {
public class DuperAutoWalkClient implements ClientModInitializer {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath(DuperAutoWalk.MOD_ID, "autowalk_hud");

    @Override
    public void onInitializeClient() {
        keyInputHandler.register();
        //? if >=26.4 {
        HudElementRegistry.attachElementAfter(VanillaHudElements.SUBTITLES, HUD_ID, AutoWalkOverlay::render);
        //?} else {
        /*HudElementRegistry.attachElementAfter(VanillaHudElements.SUBTITLES, HUD_ID, (graphics, deltaTracker) -> AutoWalkOverlay.render(graphics));
        *///?}
    }
}
//?} else {
/*@EventBusSubscriber(modid = DuperAutoWalk.MOD_ID, value = Dist.CLIENT)
public class DuperAutoWalkClient {
    private static final Identifier HUD_ID = Identifier.fromNamespaceAndPath(DuperAutoWalk.MOD_ID, "autowalk_hud");

    //? if >=26.4 {
    @SubscribeEvent
    public static void registerHudLayers(RegisterHudLayersEvent event) {
        event.registerAbove(VanillaHudLayers.SUBTITLE_OVERLAY, HUD_ID, AutoWalkOverlay::render);
    }
    //?} else {
    /^@SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.SUBTITLE_OVERLAY, HUD_ID, (graphics, deltaTracker) -> AutoWalkOverlay.render(graphics));
    }
    ^///?}
}
*///?}
