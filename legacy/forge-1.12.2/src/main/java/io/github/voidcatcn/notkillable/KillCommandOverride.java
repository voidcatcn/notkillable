package io.github.voidcatcn.notkillable;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.text.TextComponentString;

/** 1.12.2 /kill override enforcing self-kill permission. */
public final class KillCommandOverride extends CommandBase {
    @Override
    public String getName() {
        return "kill";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/kill <player>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length != 1) {
            throw new CommandException(getUsage(sender));
        }
        EntityPlayerMP target = getPlayer(server, sender, args[0]);
        EntityPlayerMP executor = sender instanceof EntityPlayerMP ? (EntityPlayerMP) sender : null;
        boolean self = executor == target;

        if (NotKillableForge1122.isProtected(target)
                && !(self && NotKillableForge1122.isSelfKillable(target))) {
            sender.sendMessage(new TextComponentString("NotKillable: target is protected from /kill"));
            return;
        }

        Runnable action = () -> target.attackEntityFrom(DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
        if (self && NotKillableForge1122.isProtected(target)) {
            SelfKillContext.runAllowed(target, action);
        } else {
            action.run();
        }
    }
}
