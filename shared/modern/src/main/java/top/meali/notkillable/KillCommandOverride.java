package top.meali.notkillable;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.Collection;
import java.util.Collections;

/** Re-registers /kill so protected players may only self-kill when explicitly allowed. */
public final class KillCommandOverride {
    private KillCommandOverride() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("kill")
                .requires(source -> source.hasPermission(2))
                .executes(context -> kill(context.getSource(), Collections.singletonList(context.getSource().getEntityOrException())))
                .then(Commands.argument("targets", EntityArgument.entities())
                        .executes(context -> kill(
                                context.getSource(),
                                EntityArgument.getEntities(context, "targets")))));
    }

    private static int kill(CommandSourceStack source, Collection<? extends Entity> targets) {
        Entity executor = source.getEntity();
        int killed = 0;
        for (Entity target : targets) {
            if (!canKill(executor, target)) {
                continue;
            }
            Runnable action = () -> target.kill();
            boolean selfKillAllowed = executor == target
                    && target instanceof ServerPlayer
                    && NotKillableState.isSelfKillable((ServerPlayer) target);
            SelfKillContext.runCommand(target, selfKillAllowed, action);
            killed++;
        }
        return killed;
    }

    private static boolean canKill(Entity executor, Entity target) {
        if (!(target instanceof ServerPlayer)) {
            return true;
        }
        ServerPlayer player = (ServerPlayer) target;
        return !NotKillableState.isProtected(player)
                || (executor == player && NotKillableState.isSelfKillable(player));
    }
}



