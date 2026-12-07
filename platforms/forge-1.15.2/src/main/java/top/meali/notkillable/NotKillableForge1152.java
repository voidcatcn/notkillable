package top.meali.notkillable;


import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.event.server.FMLServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Forge 1.15.2 adapter. */
@Mod(NotKillableForge1152.MOD_ID)
public final class NotKillableForge1152 {
    static final String MOD_ID = "notkillable";

    public NotKillableForge1152() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onServerStarting(FMLServerStartingEvent event) {
        NotKillableCommand.register(event.getCommandDispatcher());
        KillCommandOverride.register(event.getCommandDispatcher());
    }


}
