package top.meali.notkillable;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.DamageSource;

/** 1.7.10 /kill override preserving self-kill semantics. */
public final class KillCommandOverride extends CommandBase {
    @Override
    public String getCommandName() {
        return "kill";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/kill [player]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length > 1) {
            throw new CommandException(getCommandUsage(sender));
        }

        EntityPlayerMP target;
        if (args.length == 0) {
            target = CommandBase.getCommandSenderAsPlayer(sender);
        } else {
            if (!sender.canCommandSenderUseCommand(2, getCommandName())) {
                throw new CommandException("commands.generic.permission");
            }
            target = CommandBase.getPlayer(sender, args[0]);
        }

        EntityPlayerMP executor = sender instanceof EntityPlayerMP ? (EntityPlayerMP) sender : null;
        boolean self = executor == target;

        if (NotKillableForge1710.isProtected(target)
                && !(self && NotKillableForge1710.isSelfKillable(target))) {
            sender.addChatMessage(new ChatComponentText("NotKillable: target is protected from /kill"));
            return;
        }

        boolean selfKillAllowed = self && NotKillableForge1710.isSelfKillable(target);
        SelfKillContext.runCommand(
                target,
                selfKillAllowed,
                () -> target.attackEntityFrom(DamageSource.outOfWorld, Float.MAX_VALUE));
        sender.addChatMessage(new ChatComponentTranslation("commands.kill.success"));
    }
}
