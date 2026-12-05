package io.github.voidcatcn.notkillable;

import net.minecraft.world.damagesource.DamageSource;

/** Identifies the two vanilla damage ids used by the /kill command across eras. */
public final class NotKillableKillSource {
    private NotKillableKillSource() {
    }

    public static boolean isKillCommand(DamageSource source) {
        String id = source.getMsgId();
        return "genericKill".equals(id) || "outOfWorld".equals(id);
    }
}
