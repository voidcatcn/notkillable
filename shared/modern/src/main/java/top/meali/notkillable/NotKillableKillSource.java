package top.meali.notkillable;

import net.minecraft.world.damagesource.DamageSource;

/** Detects kill damage sources; out-of-world is only command-kill evidence, not void evidence. */
public final class NotKillableKillSource {
    private NotKillableKillSource() {
    }

    public static boolean isKillCommand(DamageSource source) {
        return isGenericKill(source) || isOutOfWorld(source);
    }

    public static boolean isGenericKill(DamageSource source) {
        return "genericKill".equals(source.getMsgId());
    }

    public static boolean isOutOfWorld(DamageSource source) {
        return "outOfWorld".equals(source.getMsgId());
    }

    public static boolean shouldCancel(DamageSource source, boolean commandKill, boolean selfKillAllowed) {
        return !selfKillAllowed && (isGenericKill(source) || (commandKill && isKillCommand(source)));
    }
}
