package dev.lumenmc.leash;

import net.fabricmc.api.ModInitializer;

/** Server-side only: the whole mod is a mixin on AbstractVillager.canBeLeashed plus config/lumenleash.json. */
public final class LumenLeash implements ModInitializer {
    public static final String MODID = "lumenleash";

    @Override
    public void onInitialize() {
        Config.get();
    }
}
