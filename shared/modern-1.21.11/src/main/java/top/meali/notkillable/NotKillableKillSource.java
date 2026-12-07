package top.meali.notkillable;

import net.minecraft.world.damagesource.DamageSource;

/**
 * @deprecated Damage-source matching cannot distinguish /kill from void damage.
 *             Command interception is the supported protection path.
 */
@Deprecated
public final class NotKillableKillSource {
    private NotKillableKillSource() {
    }

    @Deprecated
    public static boolean isKillCommand(DamageSource source) {
        String id = source.getMsgId();
        return "genericKill".equals(id) || "outOfWorld".equals(id);
    }
}

