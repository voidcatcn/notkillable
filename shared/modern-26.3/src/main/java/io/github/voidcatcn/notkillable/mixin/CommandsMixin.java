package io.github.voidcatcn.notkillable.mixin;

import com.mojang.brigadier.CommandDispatcher;
import io.github.voidcatcn.notkillable.KillCommandOverride;
import io.github.voidcatcn.notkillable.NotKillableCommand;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Registers the command without depending on Fabric API lifecycle events. */
@Mixin(Commands.class)
public abstract class CommandsMixin {
    @Shadow
    private CommandDispatcher<CommandSourceStack> dispatcher;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void notkillable$registerCommands(CallbackInfo info) {
        NotKillableCommand.register(dispatcher);
        KillCommandOverride.register(dispatcher);
    }
}


