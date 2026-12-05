package io.github.voidcatcn.notkillable.mixin;

import com.mojang.brigadier.CommandDispatcher;
import io.github.voidcatcn.notkillable.KillCommandOverride;
import io.github.voidcatcn.notkillable.NotKillableCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.14.4 command registration via the command manager constructor. */
@Mixin(Commands.class)
public abstract class CommandsMixin {
    @Shadow
    private CommandDispatcher<CommandSource> dispatcher;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void notkillable$registerCommands(CallbackInfo info) {
        NotKillableCommand.register(dispatcher);
        KillCommandOverride.register(dispatcher);
    }
}


