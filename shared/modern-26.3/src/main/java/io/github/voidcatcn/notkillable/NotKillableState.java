package io.github.voidcatcn.notkillable;

import net.minecraft.server.level.ServerPlayer;

/** 26.3 persistent protection marker. */
public final class NotKillableState {
    public static final String TAG = "notkillable";

    private NotKillableState() {
    }

    public static boolean isProtected(ServerPlayer player) {
        return player.entityTags().contains(TAG);
    }

    public static boolean setProtected(ServerPlayer player, boolean enabled) {
        return enabled ? player.addTag(TAG) : player.removeTag(TAG);
    }
}
