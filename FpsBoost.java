package dev.sukhdeep.allinone;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.ParticlesMode;

/** Applies the cheapest-to-render settings once at startup. You can still change them in Video Settings afterwards. */
public final class FpsBoost {
    private FpsBoost() {}

    public static void apply(MinecraftClient client) {
        if (!Config.FPS_BOOST || client.options == null) return;
        GameOptions o = client.options;

        o.getParticles().setValue(ParticlesMode.MINIMAL);
        o.getEntityShadows().setValue(false);
        o.getEntityDistanceScaling().setValue(0.5);
        o.getBiomeBlendRadius().setValue(0);
        o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        o.getEnableVsync().setValue(false);
        o.getMaxFps().setValue(260);

        o.write();
    }
}
