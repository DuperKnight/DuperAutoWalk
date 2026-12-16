package com.dupernite.duperautowalk.client;

import com.dupernite.duperautowalk.config.AutoWalkConfig;
import com.dupernite.duperautowalk.event.keyInputHandler;
import com.dupernite.duperautowalk.mixin.ClientInputAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;

public final class AutoWalkController {
    private static boolean enabled = false;

    private AutoWalkController() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void reset() {
        enabled = false;
    }

    public static void toggle(Minecraft client) {
        enabled = !enabled;
        sendStateFeedback(client, enabled);
    }

    public static void disable(Minecraft client, boolean sendFeedback) {
        if (!enabled) {
            return;
        }
        enabled = false;
        if (sendFeedback) {
            sendStateFeedback(client, false);
        }
    }

    public static boolean shouldApplyMovement(Minecraft client) {
        if (!enabled || client.player == null) {
            return false;
        }
        //? if >=26.2 {
        var screen = client.gui.screen();
        //?} else {
        /*var screen = client.screen;
        *///?}
        if (screen == null) {
            return true;
        }
        return AutoWalkConfig.isWalkInGuiEnabled() && !screen.isPauseScreen();
    }

    public static void onClientTickEnd(Minecraft client) {
        if (client.player == null) {
            reset();
            return;
        }

        if (keyInputHandler.configKey != null && keyInputHandler.configKey.consumeClick()) {
            //? if >=26.2 {
            client.gui.setScreen(AutoWalkConfig.createScreen(client.gui.screen()));
            //?} else {
            /*client.setScreen(AutoWalkConfig.createScreen(client.screen));
            *///?}
        }

        if (keyInputHandler.autoWalkKey != null && keyInputHandler.autoWalkKey.consumeClick()) {
            toggle(client);
        }

        if (client.options.keyDown.consumeClick()) {
            disable(client, true);
        }
    }

    public static void applyAutoWalkInput(LocalPlayer player) {
        if (!enabled) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.player != player || !(player.input instanceof KeyboardInput)) {
            return;
        }

        Input current = player.input.keyPresses;
        if (current.backward()) {
            disable(client, true);
            return;
        }

        if (!shouldApplyMovement(client)) {
            return;
        }

        player.input.keyPresses = new Input(
                true,
                false,
                current.left(),
                current.right(),
                current.jump(),
                current.shift(),
                current.sprint()
        );

        float sideways = current.left() == current.right() ? 0.0F : (current.left() ? 1.0F : -1.0F);
        ((ClientInputAccessor) player.input).duperautowalk$setMoveVector(new Vec2(sideways, 1.0F).normalized());
    }

    private static void sendStateFeedback(Minecraft client, boolean state) {
        if (client.player == null || !AutoWalkConfig.isChatFeedbackEnabled()) {
            return;
        }

        Component message = Component.translatable(
                state ? "chat.duperautowalk.autowalk.enabled" : "chat.duperautowalk.autowalk.disabled"
        ).withStyle(state ? ChatFormatting.GREEN : ChatFormatting.RED);
        client.player.sendSystemMessage(message);
    }
}
