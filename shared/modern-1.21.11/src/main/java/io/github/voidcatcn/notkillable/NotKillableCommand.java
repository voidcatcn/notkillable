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

/** 1.21.11 command implementation. */
public final class NotKillableCommand {
    private NotKillableCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("notkillable")
                .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                .then(Commands.argument("player", EntityArgument.players())
                        .executes(context -> applyProtection(context, true))
                        .then(Commands.argument("enabled", BoolArgumentType.bool())
                                .executes(context -> applyProtection(
                                        context,
                                        BoolArgumentType.getBool(context, "enabled"))))));

        dispatcher.register(Commands.literal("selfkillable")
                .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                .then(Commands.argument("player", EntityArgument.players())
                        .executes(context -> applySelfKill(context, true))
                        .then(Commands.argument("enabled", BoolArgumentType.bool())
                                .executes(context -> applySelfKill(
                                        context,
                                        BoolArgumentType.getBool(context, "enabled"))))));
    }

    private static int applyProtection(CommandContext<CommandSourceStack> context, boolean enabled)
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

    private static int applySelfKill(CommandContext<CommandSourceStack> context, boolean enabled)
            throws CommandSyntaxException {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, "player");
        int changed = 0;
        for (ServerPlayer player : players) {
            if (NotKillableState.setSelfKillable(player, enabled)) {
                changed++;
            }
        }
        return changed;
    }
}
