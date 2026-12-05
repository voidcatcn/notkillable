package io.github.voidcatcn.notkillable;

import net.minecraft.server.level.ServerPlayer;

/** Persistent opt-out marker stored in vanilla command tags. */
public final class NotKillableState {
    public static final String TAG = "notkillable";

    private NotKillableState() {
    }

    public static boolean isProtected(ServerPlayer player) {
        return player.getTags().contains(TAG);
    }

    public static boolean setProtected(ServerPlayer player, boolean enabled) {
        return enabled ? player.addTag(TAG) : player.removeTag(TAG);
    }
}
