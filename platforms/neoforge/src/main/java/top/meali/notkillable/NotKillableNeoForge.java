package top.meali.notkillable;


import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** NeoForge adapter for Minecraft 1.21.1 and newer. */
@Mod(NotKillableNeoForge.MOD_ID)
public final class NotKillableNeoForge {
    static final String MOD_ID = "notkillable";

    public NotKillableNeoForge() {
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onRegisterCommands(RegisterCommandsEvent event) {
        NotKillableCommand.register(event.getDispatcher());
        KillCommandOverride.register(event.getDispatcher());
    }


    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingDamagePre(LivingDamageEvent.Pre event) {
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
            event.setNewDamage(0.0F);
        }
    }


}




