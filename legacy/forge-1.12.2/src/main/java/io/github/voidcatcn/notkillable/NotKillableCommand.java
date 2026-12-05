package io.github.voidcatcn.notkillable;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

/** 1.12.2 command implementation. */
public final class NotKillableCommand extends CommandBase {
    @Override
    public String getName() {
        return "notkillable";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/notkillable <player> [true|false]";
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
        boolean enabled = args.length == 1 || parseBoolean(sender, args[1]);
        player.getEntityData().setBoolean(NotKillableForge1122.TAG, enabled);
        sender.sendMessage(new TextComponentString(
                "NotKillable: " + player.getName() + " protection " + (enabled ? "enabled" : "disabled")));
    }

    private static boolean parseBoolean(ICommandSender sender, String value) throws CommandException {
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        throw new CommandException("Expected true or false, got: " + value);
    }
}
