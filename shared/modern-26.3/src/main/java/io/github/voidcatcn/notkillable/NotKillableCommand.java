package io.github.voidcatcn.notkillable;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

import java.util.Collection;

/** Registers {@code /notkillable <player> [enabled]} for command game-master permission. */
public final class NotKillableCommand {
    private NotKillableCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("notkillable")
                .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                .then(Commands.argument("player", EntityArgument.players())
                        .executes(context -> apply(context, true))
                        .then(Commands.argument("enabled", BoolArgumentType.bool())
                                .executes(context -> apply(
                                        context,
                                        BoolArgumentType.getBool(context, "enabled"))))));
    }

    private static int apply(CommandContext<CommandSourceStack> context, boolean enabled)
            throws CommandSyntaxException {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, "player");
        int changed = 0;
        for (ServerPlayer player : players) {
            if (NotKillableState.setProtected(player, enabled)) {
                changed++;
            }
        }
        return changed;
    }
}
