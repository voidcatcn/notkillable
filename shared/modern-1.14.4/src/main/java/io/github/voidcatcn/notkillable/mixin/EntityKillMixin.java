package io.github.voidcatcn.notkillable.mixin;

import io.github.voidcatcn.notkillable.NotKillableState;
import io.github.voidcatcn.notkillable.SelfKillContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.14.4 Fabric /kill interception. */
@Mixin(Entity.class)
public abstract class EntityKillMixin {
    @Inject(method = "kill", at = @At("HEAD"), cancellable = true)
    private void notkillable$cancelKill(CallbackInfo info) {
        if ((Object) this instanceof ServerPlayerEntity
                && NotKillableState.isProtected((ServerPlayerEntity) (Object) this)
                && !SelfKillContext.isAllowed(this)) {
            info.cancel();
        }
    }
}



