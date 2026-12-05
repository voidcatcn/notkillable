package io.github.voidcatcn.notkillable;

import net.minecraft.server.level.ServerPlayer;

/** 26.3 persistent protection and self-kill markers. */
public final class NotKillableState {
    public static final String TAG = "notkillable";
    public static final String SELF_TAG = "selfkillable";

    private NotKillableState() {
    }

    public static boolean isProtected(ServerPlayer player) {
        return player.entityTags().contains(TAG);
    }

    public static boolean setProtected(ServerPlayer player, boolean enabled) {
        return enabled ? player.addTag(TAG) : player.removeTag(TAG);
    }

    public static boolean isSelfKillable(ServerPlayer player) {
        return player.entityTags().contains(SELF_TAG);
    }

    public static boolean setSelfKillable(ServerPlayer player, boolean enabled) {
        return enabled ? player.addTag(SELF_TAG) : player.removeTag(SELF_TAG);
    }
}
