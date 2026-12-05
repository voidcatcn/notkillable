package io.github.voidcatcn.notkillable;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

/** 1.12.2 OP command controlling whether a player may /kill themselves. */
public final class SelfKillableCommand extends CommandBase {
    @Override
    public String getName() {
        return "selfkillable";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/selfkillable <player> [true|false]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length < 1 || args.length > 2) {
            throw new CommandException(getUsage(sender));
        }
        EntityPlayerMP player = getPlayer(server, sender, args[0]);
        boolean enabled = args.length == 1 || parseToggle(args[1]);
        NotKillableForge1122.setSelfKillable(player, enabled);
        sender.sendMessage(new TextComponentString(
                "NotKillable: " + player.getName() + " self-kill " + (enabled ? "enabled" : "disabled")));
    }

    private static boolean parseToggle(String value) throws CommandException {
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        throw new CommandException("Expected true or false, got: " + value);
    }
}

