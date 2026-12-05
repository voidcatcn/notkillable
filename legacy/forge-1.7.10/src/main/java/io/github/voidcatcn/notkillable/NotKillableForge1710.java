package io.github.voidcatcn.notkillable;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;

/** Forge 1.7.10 adapter. */
@Mod(modid = NotKillableForge1710.MOD_ID, name = "NotKillable", version = "1.0.0")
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

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (!(event.entityLiving instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.entityLiving;
        NBTTagCompound data = player.getEntityData();
        if (data.getBoolean(TAG) && "outOfWorld".equals(event.source.getDamageType())
                && !SelfKillContext.isAllowed(player)) {
            event.setCanceled(true);
            player.setHealth(player.getMaxHealth());
        }
    }
}




