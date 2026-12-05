package io.github.voidcatcn.notkillable;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;

/** 1.7.10 /kill override enforcing self-kill permission. */
public final class KillCommandOverride extends CommandBase {
    @Override
    public String getCommandName() {
        return "kill";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/kill <player>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length != 1) {
            throw new CommandException(getCommandUsage(sender));
        }
        EntityPlayerMP target = CommandBase.getPlayer(sender, args[0]);
        EntityPlayerMP executor = sender instanceof EntityPlayerMP ? (EntityPlayerMP) sender : null;
        boolean self = executor == target;

        if (NotKillableForge1710.isProtected(target)
                && !(self && NotKillableForge1710.isSelfKillable(target))) {
            sender.addChatMessage(new ChatComponentText("NotKillable: target is protected from /kill"));
            return;
        }

        Runnable action = () -> target.attackEntityFrom(DamageSource.outOfWorld, Float.MAX_VALUE);
        if (self && NotKillableForge1710.isProtected(target)) {
            SelfKillContext.runAllowed(target, action);
        } else {
            action.run();
        }
    }
}
