package top.meali.notkillable.mixin;

import top.meali.notkillable.NotKillableState;
import top.meali.notkillable.SelfKillContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.21.11 Fabric /kill interception. */
@Mixin(LivingEntity.class)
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




