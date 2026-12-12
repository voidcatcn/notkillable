package top.meali.notkillable;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;

/** Forge 1.12.2 adapter. */
@Mod(modid = NotKillableForge1122.MOD_ID, name = "NotKillable", version = "1.1.3", acceptedMinecraftVersions = "[1.12.2]")
public final class NotKillableForge1122 {
    static final String MOD_ID = "notkillable";
    static final String TAG = "notkillable";
    static final String SELF_TAG = "selfkillable";

    public NotKillableForge1122() {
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
    public void onLivingDamage(LivingDamageEvent event) {
        if (!(event.getEntityLiving() instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.getEntityLiving();
        if (isProtected(player)
                && SelfKillContext.isCommandKill(player)
                && isKillCommand(event.getSource())
                && !SelfKillContext.isSelfKillAllowed(player)) {
            event.setCanceled(true);
        }
    }

    static boolean isKillCommand(DamageSource source) {
        return "outOfWorld".equals(source.getDamageType()) || "genericKill".equals(source.getDamageType());
    }

}
