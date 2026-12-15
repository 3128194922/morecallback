package com.morecallback;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;

public final class EffectForceHelper {
    private EffectForceHelper() {
    }

    public static boolean canForceApply(LivingEntity target) {
        return target instanceof EffectForceApplier;
    }

    public static boolean forceAddEffect(LivingEntity target, MobEffectInstance effectInstance,
                                         @Nullable Entity source) {
        if (target == null || effectInstance == null) {
            return false;
        }
        if (target instanceof EffectForceApplier applier) {
            return applier.morecallback$forceApplyEffect(effectInstance, source);
        }
        return target.addEffect(effectInstance, source);
    }

    public static boolean forceAddEffect(LivingEntity target, MobEffect effect, int duration, int amplifier,
                                         @Nullable Entity source) {
        if (effect == null) {
            return false;
        }
        return forceAddEffect(target, new MobEffectInstance(effect, duration, amplifier), source);
    }

    public static boolean forceAddEffect(LivingEntity target, MobEffect effect, int duration, int amplifier) {
        return forceAddEffect(target, effect, duration, amplifier, null);
    }

    public static boolean forceAddEffect(LivingEntity target, String effectId, int duration, int amplifier,
                                         @Nullable Entity source) {
        if (effectId == null) {
            return false;
        }
        ResourceLocation id = ResourceLocation.tryParse(effectId);
        if (id == null) {
            return false;
        }
        MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(id);
        return effect != null && forceAddEffect(target, effect, duration, amplifier, source);
    }

    public static boolean forceAddEffect(LivingEntity target, String effectId, int duration, int amplifier) {
        return forceAddEffect(target, effectId, duration, amplifier, null);
    }
}
