package top.meali.notkillable;


import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** NeoForge adapter for Minecraft 1.21.1 and newer. */
@Mod(NotKillableNeoForge.MOD_ID)
public final class NotKillableNeoForge {
    static final String MOD_ID = "notkillable";

    public NotKillableNeoForge() {
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        NotKillableCommand.register(event.getDispatcher());
        KillCommandOverride.register(event.getDispatcher());
    }


}




