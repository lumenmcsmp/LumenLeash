package dev.lumenmc.leash;

import net.fabricmc.api.ModInitializer;

/** Server-side only: a mixin on AbstractVillager.canBeLeashed, one so a despawning trader drops its lead, and config/lumenleash.json. */
public final class LumenLeash implements ModInitializer {
    public static final String MODID = "lumenleash";

    @Override
    public void onInitialize() {
        Config.get();
    }
}
