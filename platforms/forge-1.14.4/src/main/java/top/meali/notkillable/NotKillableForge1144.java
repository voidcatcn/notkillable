package top.meali.notkillable;


import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.server.FMLServerStartingEvent;

/** Forge 1.14.4 adapter. */
@Mod(NotKillableForge1144.MOD_ID)
public final class NotKillableForge1144 {
    static final String MOD_ID = "notkillable";

    public NotKillableForge1144() {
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




