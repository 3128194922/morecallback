package com.morecallback;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;

public interface EffectForceApplier {
    boolean morecallback$forceApplyEffect(MobEffectInstance effectInstance, @Nullable Entity source);
}
