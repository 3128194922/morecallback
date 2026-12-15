package com.morecallback.mixin;

import com.morecallback.EffectForceApplier;
import com.morecallback.ForceEffectWhitelist;
import com.morecallback.MobEffectHighPriorityLogic;
import com.morecallback.event.MobEffectHighPriorityEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

@Pseudo
@Mixin(targets = "vzling.lib.entity.mob.boss.BossEntity", remap = false)
public abstract class BossEntityEffectMixin {
    @Inject(
            method = {
                    "m_147207_(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
                    "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z"
            },
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private void morecallback$handleHighPriorityAddEffect(MobEffectInstance effectInstance,
                                                          @Nullable Entity source,
                                                          CallbackInfoReturnable<Boolean> cir) {
        if (morecallback$applyHighPriorityDecision(effectInstance, source)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(
            method = {
                    "m_147215_(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)V",
                    "forceAddEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)V"
            },
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private void morecallback$handleHighPriorityForceAddEffect(MobEffectInstance effectInstance,
                                                               @Nullable Entity source,
                                                               CallbackInfo ci) {
        if (morecallback$applyHighPriorityDecision(effectInstance, source)) {
            ci.cancel();
        }
    }

    @Unique
    private boolean morecallback$applyHighPriorityDecision(MobEffectInstance effectInstance,
                                                           @Nullable Entity source) {
        LivingEntity self = (LivingEntity) (Object) this;
        MobEffectHighPriorityEvent event = new MobEffectHighPriorityEvent(self, effectInstance, source);
        MinecraftForge.EVENT_BUS.post(event);
        boolean forceApply = event.isForceApply()
                || ForceEffectWhitelist.isAllowed(source, effectInstance.getEffect());
        if (MobEffectHighPriorityLogic.resolve(forceApply)
                == MobEffectHighPriorityLogic.Decision.FORCE_APPLY) {
            ((EffectForceApplier) self).morecallback$forceApplyEffect(effectInstance, source);
            return true;
        }
        return false;
    }
}
