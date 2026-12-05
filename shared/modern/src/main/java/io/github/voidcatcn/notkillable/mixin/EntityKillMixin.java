package io.github.voidcatcn.notkillable.mixin;

import io.github.voidcatcn.notkillable.NotKillableState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Precisely cancels the vanilla {@code /kill} path for protected players. */
@Mixin(Entity.class)
public abstract class EntityKillMixin {
    @Inject(method = "kill", at = @At("HEAD"), cancellable = true)
    private void notkillable$cancelKill(CallbackInfo info) {
        if ((Object) this instanceof ServerPlayer
                && NotKillableState.isProtected((ServerPlayer) (Object) this)) {
            info.cancel();
        }
    }
}
