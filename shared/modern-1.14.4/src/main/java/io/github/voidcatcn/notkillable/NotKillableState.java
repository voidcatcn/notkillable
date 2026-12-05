package io.github.voidcatcn.notkillable;

import net.minecraft.entity.player.ServerPlayerEntity;

/** 1.14.4 persistent protection and self-kill markers. */
public final class NotKillableState {
    public static final String TAG = "notkillable";
    public static final String SELF_TAG = "selfkillable";

    private NotKillableState() {
    }

    public static boolean isProtected(ServerPlayerEntity player) {
        return player.getTags().contains(TAG);
    }

    public static boolean setProtected(ServerPlayerEntity player, boolean enabled) {
        return enabled ? player.addTag(TAG) : player.removeTag(TAG);
    }

    public static boolean isSelfKillable(ServerPlayerEntity player) {
        return player.getTags().contains(SELF_TAG);
    }

    public static boolean setSelfKillable(ServerPlayerEntity player, boolean enabled) {
        return enabled ? player.addTag(SELF_TAG) : player.removeTag(SELF_TAG);
    }
}
