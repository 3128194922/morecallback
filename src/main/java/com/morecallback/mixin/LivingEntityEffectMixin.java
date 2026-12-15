package com.morecallback.mixin;

import com.morecallback.CanBeAffectedOverrideLogic;
import com.morecallback.EffectForceApplier;
import com.morecallback.ForceEffectWhitelist;
import com.morecallback.MobEffectImmuneLogic;
import com.morecallback.event.CanBeAffectedEvent;
import com.morecallback.event.MobEffectImmuneEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.Map;

@Mixin(LivingEntity.class)
public abstract class LivingEntityEffectMixin implements EffectForceApplier {
    @Shadow
    @Final
    private Map<MobEffect, MobEffectInstance> activeEffects;

    @Shadow
    protected abstract void onEffectAdded(MobEffectInstance effectInstance, @Nullable Entity source);

    @Shadow
    protected abstract void onEffectUpdated(MobEffectInstance effectInstance, boolean forced,
                                            @Nullable Entity source);

    @Inject(
            method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void morecallback$handleMobEffectImmune(MobEffectInstance effectInstance,
                                                    @Nullable Entity source,
                                                    CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        boolean originalAllowed = self.canBeAffected(effectInstance);
        MobEffectImmuneEvent event = new MobEffectImmuneEvent(self, effectInstance, source, originalAllowed);
        MinecraftForge.EVENT_BUS.post(event);
        boolean whitelisted = !event.isImmune()
                && ForceEffectWhitelist.isAllowed(source, effectInstance.getEffect());
        MobEffectImmuneLogic.Decision decision = MobEffectImmuneLogic.resolve(
                event.isForceApply() || whitelisted, event.isImmune(), originalAllowed);
        if (decision == MobEffectImmuneLogic.Decision.FORCE_APPLY) {
            cir.setReturnValue(morecallback$forceApplyEffect(effectInstance, source));
        } else if (decision == MobEffectImmuneLogic.Decision.DENY) {
            cir.setReturnValue(false);
        }
    }

    @Override
    @Unique
    public boolean morecallback$forceApplyEffect(MobEffectInstance effectInstance, @Nullable Entity source) {
        MobEffectInstance previous = activeEffects.put(effectInstance.getEffect(), effectInstance);
        if (previous == null) {
            onEffectAdded(effectInstance, source);
        } else {
            onEffectUpdated(effectInstance, true, source);
        }
        return true;
    }

    @Redirect(
            method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;canBeAffected(Lnet/minecraft/world/effect/MobEffectInstance;)Z"
            )
    )
    private boolean morecallback$publishCanBeAffected(LivingEntity entity, MobEffectInstance effectInstance) {
        boolean originalAllowed = entity.canBeAffected(effectInstance);
        CanBeAffectedEvent event = new CanBeAffectedEvent(entity, effectInstance, originalAllowed);
        MinecraftForge.EVENT_BUS.post(event);
        return CanBeAffectedOverrideLogic.resolve(event.isForceAllowed(), originalAllowed);
    }
}
