package dev.sukhdeep.allinone;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;

public class AllInOneMod implements ClientModInitializer {
    public static final String ID = "sukhdeeps_all_in_1";

    @Override
    public void onInitializeClient() {
        ShulkerPreview.init();
        ClientLifecycleEvents.CLIENT_STARTED.register(FpsBoost::apply);
    }
}
