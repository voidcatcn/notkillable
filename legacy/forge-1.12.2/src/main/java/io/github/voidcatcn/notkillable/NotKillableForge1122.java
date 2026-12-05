package io.github.voidcatcn.notkillable;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;

/** Forge 1.12.2 adapter. */
@Mod(modid = NotKillableForge1122.MOD_ID, name = "NotKillable", version = "1.0.0", acceptedMinecraftVersions = "[1.12.2]")
public final class NotKillableForge1122 {
    static final String MOD_ID = "notkillable";
    static final String TAG = "notkillable";

    public NotKillableForge1122() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Mod.EventHandler
    public void onServerStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new NotKillableCommand());
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntityLiving() instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.getEntityLiving();
        DamageSource source = event.getSource();
        NBTTagCompound data = player.getEntityData();
        if (data.getBoolean(TAG) && isKillCommand(source)) {
            event.setCanceled(true);
            player.setHealth(player.getMaxHealth());
        }
    }

    static boolean isKillCommand(DamageSource source) {
        return "outOfWorld".equals(source.getDamageType());
    }
}

