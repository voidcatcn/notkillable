package top.meali.notkillable;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandSource;
import net.minecraft.command.Commands;
import net.minecraft.command.arguments.EntityArgument;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;

import java.util.Collection;
import java.util.Collections;

/** 1.14.4 /kill override for the self-kill permission. */
public final class KillCommandOverride {
    private KillCommandOverride() {
    }

    public static void register(CommandDispatcher<CommandSource> dispatcher) {
        dispatcher.register(Commands.literal("kill")
                .requires(source -> source.hasPermission(2))
                .executes(context -> kill(context.getSource(), Collections.singletonList(context.getSource().getEntityOrException())))
                .then(Commands.argument("targets", EntityArgument.entities())
                        .executes(context -> kill(
                                context.getSource(),
                                EntityArgument.getEntities(context, "targets")))));
    }

    private static int kill(CommandSource source, Collection<? extends Entity> targets) {
        Entity executor = source.getEntity();
        int killed = 0;
        for (Entity target : targets) {
            if (!canKill(executor, target)) {
                continue;
            }
            Runnable action = target::kill;
            boolean selfKillAllowed = executor == target
                    && target instanceof ServerPlayerEntity
                    && NotKillableState.isSelfKillable((ServerPlayerEntity) target);
            SelfKillContext.runCommand(target, selfKillAllowed, action);
            killed++;
        }
        return killed;
    }

    private static boolean canKill(Entity executor, Entity target) {
        if (!(target instanceof ServerPlayerEntity)) {
            return true;
        }
        ServerPlayerEntity player = (ServerPlayerEntity) target;
        return !NotKillableState.isProtected(player)
                || (executor == player && NotKillableState.isSelfKillable(player));
    }
}



