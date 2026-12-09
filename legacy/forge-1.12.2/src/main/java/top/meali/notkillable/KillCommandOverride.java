package top.meali.notkillable;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;

import java.util.Collections;
import java.util.List;

/** 1.12.2 /kill override preserving vanilla target semantics. */
public final class KillCommandOverride extends CommandBase {
    @Override
    public String getName() {
        return "kill";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/kill [player]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length > 1) {
            throw new CommandException(getUsage(sender));
        }

        Entity target = args.length == 0
                ? getCommandSenderAsPlayer(sender)
                : getEntity(server, sender, args[0]);
        EntityPlayerMP executor = sender instanceof EntityPlayerMP ? (EntityPlayerMP) sender : null;
        boolean self = executor == target;

        if (target instanceof EntityPlayerMP) {
            EntityPlayerMP player = (EntityPlayerMP) target;
            if (NotKillableForge1122.isProtected(player)
                    && !(self && NotKillableForge1122.isSelfKillable(player))) {
                sender.sendMessage(new TextComponentString("NotKillable: target is protected from /kill"));
                return;
            }
        }

        boolean selfKillAllowed = self
                && target instanceof EntityPlayerMP
                && NotKillableForge1122.isSelfKillable((EntityPlayerMP) target);
        SelfKillContext.runCommand(target, selfKillAllowed, target::onKillCommand);
        notifyCommandListener(sender, this, "commands.kill.successful", target.getDisplayName());
    }

    @Override
    public boolean isUsernameIndex(String[] args, int index) {
        return index == 0;
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, BlockPos pos) {
        return args.length == 1
                ? getListOfStringsMatchingLastWord(args, server.getOnlinePlayerNames())
                : Collections.emptyList();
    }
}
