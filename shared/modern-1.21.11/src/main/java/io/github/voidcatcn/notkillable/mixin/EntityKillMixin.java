package io.github.voidcatcn.notkillable.mixin;

import io.github.voidcatcn.notkillable.NotKillableState;
import io.github.voidcatcn.notkillable.SelfKillContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 26.3 variant of the Fabric /kill interception. */
@Mixin(Entity.class)
public abstract class EntityKillMixin {
    @Inject(method = "kill", at = @At("HEAD"), cancellable = true)
    private void notkillable$cancelKill(ServerLevel level, CallbackInfo info) {
        if ((Object) this instanceof ServerPlayer
                && NotKillableState.isProtected((ServerPlayer) (Object) this)
                && !SelfKillContext.isAllowed(this)) {
            info.cancel();
        }
    }
}



