package top.meali.notkillable;


import net.minecraftforge.common.MinecraftForge;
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

    @SubscribeEvent
    public void onServerStarting(FMLServerStartingEvent event) {
        NotKillableCommand.register(event.getCommandDispatcher());
        KillCommandOverride.register(event.getCommandDispatcher());
    }


}




