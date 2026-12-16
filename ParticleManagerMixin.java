package dev.sukhdeep.allinone.mixin;

import dev.sukhdeep.allinone.Config;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Drops explosion particles (crystals, anchors, TNT) before they are created. */
@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
    @Inject(
        method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
        at = @At("HEAD"),
        cancellable = true
    )
    private void sukh$skipExplosionParticles(ParticleEffect effect, double x, double y, double z,
                                             double vx, double vy, double vz,
                                             CallbackInfoReturnable<Particle> cir) {
        if (!Config.CUT_EXPLOSION_PARTICLES) return;
        ParticleType<?> t = effect.getType();
        if (t == ParticleTypes.EXPLOSION || t == ParticleTypes.EXPLOSION_EMITTER) {
            cir.setReturnValue(null);
        }
    }
}
