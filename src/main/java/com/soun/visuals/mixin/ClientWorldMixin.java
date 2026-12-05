package com.soun.visuals.mixin;

import com.soun.visuals.module.ModuleManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {
    /** Кастомное небо: тёмно-красный градиент с лёгкой пульсацией. Ноль нагрузки — просто другой цвет. */
    @Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
    private void soun$sky(Vec3d cameraPos, float tickDelta, CallbackInfoReturnable<Vec3d> cir) {
        if (!ModuleManager.isOn("Sky")) return;
        double t = (System.currentTimeMillis() % 8000L) / 8000.0 * Math.PI * 2;
        double pulse = 0.5 + 0.5 * Math.sin(t);
        cir.setReturnValue(new Vec3d(0.30 + 0.12 * pulse, 0.015, 0.045 + 0.02 * pulse));
    }
}
