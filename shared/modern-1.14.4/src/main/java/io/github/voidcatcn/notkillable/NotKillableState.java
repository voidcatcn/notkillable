package io.github.voidcatcn.notkillable;

import net.minecraft.entity.player.ServerPlayerEntity;

/** 1.14.4 persistent protection marker. */
public final class NotKillableState {
    public static final String TAG = "notkillable";

    private NotKillableState() {
    }

    public static boolean isProtected(ServerPlayerEntity player) {
        return player.getTags().contains(TAG);
    }

    public static boolean setProtected(ServerPlayerEntity player, boolean enabled) {
        return enabled ? player.addTag(TAG) : player.removeTag(TAG);
    }
}
