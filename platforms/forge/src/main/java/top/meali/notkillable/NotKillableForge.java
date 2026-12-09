package top.meali.notkillable;


import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Forge adapter for Minecraft 1.14.4 through 1.21.1. */
@Mod(NotKillableForge.MOD_ID)
public final class NotKillableForge {
    static final String MOD_ID = "notkillable";

    public NotKillableForge() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onRegisterCommands(RegisterCommandsEvent event) {
        NotKillableCommand.register(event.getDispatcher());
        KillCommandOverride.register(event.getDispatcher());
    }


    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer player = (ServerPlayer) event.getEntity();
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




