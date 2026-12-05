package com.soun.visuals.render;

import com.soun.visuals.module.ModuleManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;
import org.joml.Vector3f;

public final class HitParticles {
    private static final DustParticleEffect RED = new DustParticleEffect(new Vector3f(1f, 0.1f, 0.2f), 1.2f);

    private HitParticles() {}

    public static ActionResult onAttack(PlayerEntity player, World world, Hand hand, Entity target, EntityHitResult hit) {
        if (world.isClient && ModuleManager.isOn("HitParticles")) {
            var r = world.random;
            for (int i = 0; i < 14; i++) {
                world.addParticle(RED,
                        target.getX() + (r.nextDouble() - 0.5) * target.getWidth(),
                        target.getY() + r.nextDouble() * target.getHeight(),
                        target.getZ() + (r.nextDouble() - 0.5) * target.getWidth(),
                        (r.nextDouble() - 0.5) * 0.25, r.nextDouble() * 0.2, (r.nextDouble() - 0.5) * 0.25);
            }
            world.addParticle(ParticleTypes.CRIT, target.getX(), target.getBodyY(0.6), target.getZ(), 0, 0.1, 0);
        }
        return ActionResult.PASS;
    }
}
