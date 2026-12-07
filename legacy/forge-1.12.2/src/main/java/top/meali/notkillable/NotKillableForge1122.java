package top.meali.notkillable;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;

/** Forge 1.12.2 adapter. */
@Mod(modid = NotKillableForge1122.MOD_ID, name = "NotKillable", version = "1.1.1", acceptedMinecraftVersions = "[1.12.2]")
public final class NotKillableForge1122 {
    static final String MOD_ID = "notkillable";
    static final String TAG = "notkillable";
    static final String SELF_TAG = "selfkillable";

    @Mod.EventHandler
    public void onServerStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new NotKillableCommand());
        event.registerServerCommand(new SelfKillableCommand());
        event.registerServerCommand(new KillCommandOverride());
    }



    static boolean isProtected(EntityPlayerMP player) {
        return player.getEntityData().getBoolean(TAG);
    }

    static boolean isSelfKillable(EntityPlayerMP player) {
        return player.getEntityData().getBoolean(SELF_TAG);
    }

    static void setSelfKillable(EntityPlayerMP player, boolean enabled) {
        player.getEntityData().setBoolean(SELF_TAG, enabled);
    }


}
