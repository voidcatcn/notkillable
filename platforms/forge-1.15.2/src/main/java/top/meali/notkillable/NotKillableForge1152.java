package top.meali.notkillable;


import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.fml.event.server.FMLServerStartingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Forge 1.15.2 adapter. */
@Mod(NotKillableForge1152.MOD_ID)
public final class NotKillableForge1152 {
    static final String MOD_ID = "notkillable";

    public NotKillableForge1152() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onServerStarting(FMLServerStartingEvent event) {
        NotKillableCommand.register(event.getCommandDispatcher());
        KillCommandOverride.register(event.getCommandDispatcher());
    }


    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingDamage(LivingDamageEvent event) {
        if (!(event.getEntityLiving() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
        DamageSource source = event.getSource();
        if (NotKillableState.isProtected(player)
                && NotKillableKillSource.shouldCancel(
                source,
                SelfKillContext.isCommandKill(player),
                SelfKillContext.isSelfKillAllowed(player))) {
            event.setCanceled(true);
        }
    }


}
