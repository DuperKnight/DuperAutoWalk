package com.dupernite.duperautowalk.mixin;

import com.dupernite.duperautowalk.client.AutoWalkController;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LocalPlayer.class, priority = 1500)
public abstract class LocalPlayerAutoWalkMixin {
    @Inject(
            method = "aiStep",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/player/ClientInput;tick()V",
                    shift = At.Shift.AFTER
            )
    )
    private void duperautowalk$applyAutoWalkInput(CallbackInfo ci) {
        AutoWalkController.applyAutoWalkInput((LocalPlayer) (Object) this);
    }
}
