package io.github.voidcatcn.notkillable;

import net.minecraft.util.DamageSource;

/** 1.14.4 damage-source adapter. */
public final class NotKillableKillSource {
    private NotKillableKillSource() {
    }

    public static boolean isKillCommand(DamageSource source) {
        String id = source.getMsgId();
        return "genericKill".equals(id) || "outOfWorld".equals(id);
    }
}
