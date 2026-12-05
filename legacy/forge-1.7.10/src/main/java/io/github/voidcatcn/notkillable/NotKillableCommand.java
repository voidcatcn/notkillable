package io.github.voidcatcn.notkillable;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentText;

/** 1.7.10 command implementation. */
public final class NotKillableCommand extends CommandBase {
    @Override
    public String getCommandName() {
        return "notkillable";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/notkillable <player> [true|false]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length < 1 || args.length > 2) {
            throw new CommandException(getCommandUsage(sender));
        }

        EntityPlayerMP player = CommandBase.getPlayer(sender, args[0]);
        boolean enabled = args.length == 1 || parseBoolean(args[1]);
        player.getEntityData().setBoolean(NotKillableForge1710.TAG, enabled);
        sender.addChatMessage(new ChatComponentText(
                "NotKillable: " + player.getCommandSenderName() + " protection "
                        + (enabled ? "enabled" : "disabled")));
    }

    private static boolean parseBoolean(String value) {
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        throw new CommandException("Expected true or false, got: " + value);
    }
}
