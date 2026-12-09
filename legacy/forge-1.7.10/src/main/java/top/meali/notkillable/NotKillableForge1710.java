package top.meali.notkillable;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLServerStartingEvent;

/** Forge 1.7.10 adapter. */
@Mod(modid = NotKillableForge1710.MOD_ID, name = "NotKillable", version = "1.1.1")
public final class NotKillableForge1710 {
    static final String MOD_ID = "notkillable";
    static final String TAG = "notkillable";
    static final String SELF_TAG = "selfkillable";

    public NotKillableForge1710() {
        MinecraftForge.EVENT_BUS.register(this);
    }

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


    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingHurt(LivingHurtEvent event) {
        if (!(event.entityLiving instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.entityLiving;
        String damageType = event.source.getDamageType();
        if (isProtected(player)
                && SelfKillContext.isCommandKill(player)
                && ("outOfWorld".equals(damageType) || "genericKill".equals(damageType))
                && !SelfKillContext.isSelfKillAllowed(player)) {
            event.setCanceled(true);
        }
    }

}
