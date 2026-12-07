package top.meali.notkillable;


import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Forge adapter for Minecraft 1.14.4 through 1.21.1. */
@Mod(NotKillableForge.MOD_ID)
public final class NotKillableForge {
    static final String MOD_ID = "notkillable";

    public NotKillableForge() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        NotKillableCommand.register(event.getDispatcher());
        KillCommandOverride.register(event.getDispatcher());
    }


}




