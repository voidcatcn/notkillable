package io.github.voidcatcn.notkillable;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.arguments.EntityArgument;
import net.minecraft.entity.player.ServerPlayerEntity;

import java.util.Collection;

/** 1.14.4 command implementation. */
public final class NotKillableCommand {
    private NotKillableCommand() {
    }

    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(Commands.literal("notkillable")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("player", EntityArgument.players())
                        .executes(context -> apply(context, true))
                        .then(Commands.argument("enabled", BoolArgumentType.bool())
                                .executes(context -> apply(
                                        context,
                                        BoolArgumentType.getBool(context, "enabled"))))));
    }

    private static int apply(CommandContext<CommandSource> context, boolean enabled)
            throws CommandSyntaxException {
        Collection<ServerPlayerEntity> players = EntityArgument.getPlayers(context, "player");
        int changed = 0;
        for (ServerPlayerEntity player : players) {
            if (NotKillableState.setProtected(player, enabled)) {
                changed++;
            }
        }
        return changed;
    }
}
