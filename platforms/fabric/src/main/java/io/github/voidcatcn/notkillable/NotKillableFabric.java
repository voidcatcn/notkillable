package io.github.voidcatcn.notkillable;

import net.fabricmc.api.ModInitializer;

/** Fabric bootstrap. Mixins register the command and enforce protection. */
public final class NotKillableFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        // Intentional no-op: the mod is entirely server-side.
    }
}
