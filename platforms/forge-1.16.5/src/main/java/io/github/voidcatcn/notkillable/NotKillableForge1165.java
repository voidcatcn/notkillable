package io.github.voidcatcn.notkillable;


import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Forge 1.16.5 adapter. */
@Mod(NotKillableForge1165.MOD_ID)
public final class NotKillableForge1165 {
    static final String MOD_ID = "notkillable";

    public NotKillableForge1165() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        NotKillableCommand.register(event.getDispatcher());
        KillCommandOverride.register(event.getDispatcher());
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntityLiving() instanceof ServerPlayerEntity)) {
            return;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) event.getEntityLiving();
        DamageSource source = event.getSource();
        if (NotKillableState.isProtected(player)
                && NotKillableKillSource.isKillCommand(source)
                && !SelfKillContext.isAllowed(player)) {
            event.setCanceled(true);
            player.setHealth(player.getMaxHealth());
        }
    }
}



