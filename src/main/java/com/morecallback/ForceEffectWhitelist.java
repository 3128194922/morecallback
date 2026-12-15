package com.morecallback;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class ForceEffectWhitelist {
    private static final Set<ResourceLocation> ALL_EFFECTS = ConcurrentHashMap.newKeySet();
    private static final ConcurrentHashMap<ResourceLocation, Set<ResourceLocation>> BY_SOURCE =
            new ConcurrentHashMap<>();

    private ForceEffectWhitelist() {
    }

    public static boolean allowEffect(String effectId) {
        ResourceLocation id = ResourceLocation.tryParse(effectId);
        return id != null && ALL_EFFECTS.add(id);
    }

    public static boolean allowEffect(ResourceLocation effectId) {
        return effectId != null && ALL_EFFECTS.add(effectId);
    }

    public static boolean allowEffect(MobEffect effect) {
        if (effect == null) {
            return false;
        }
        ResourceLocation id = ForgeRegistries.MOB_EFFECTS.getKey(effect);
        return id != null && ALL_EFFECTS.add(id);
    }

    public static boolean allowEffectFrom(String sourceTypeId, String effectId) {
        ResourceLocation source = ResourceLocation.tryParse(sourceTypeId);
        ResourceLocation effect = ResourceLocation.tryParse(effectId);
        return source != null && effect != null && allowEffectFrom(source, effect);
    }

    public static boolean allowEffectFrom(ResourceLocation sourceTypeId, ResourceLocation effectId) {
        if (sourceTypeId == null || effectId == null) {
            return false;
        }
        Set<ResourceLocation> effects = BY_SOURCE.computeIfAbsent(sourceTypeId, ignored -> ConcurrentHashMap.newKeySet());
        return effects.add(effectId);
    }

    public static boolean allowEffectFrom(Entity source, MobEffect effect) {
        if (source == null || effect == null) {
            return false;
        }
        ResourceLocation sourceId = BuiltInRegistries.ENTITY_TYPE.getKey(source.getType());
        ResourceLocation effectId = ForgeRegistries.MOB_EFFECTS.getKey(effect);
        return allowEffectFrom(sourceId, effectId);
    }

    public static boolean isAllowed(@Nullable Entity source, MobEffect effect) {
        if (effect == null) {
            return false;
        }
        ResourceLocation effectId = ForgeRegistries.MOB_EFFECTS.getKey(effect);
        if (effectId == null) {
            return false;
        }
        if (ALL_EFFECTS.contains(effectId)) {
            return true;
        }
        if (source == null) {
            return false;
        }
        Set<ResourceLocation> effects = BY_SOURCE.get(BuiltInRegistries.ENTITY_TYPE.getKey(source.getType()));
        return effects != null && effects.contains(effectId);
    }

    public static boolean isAllowed(@Nullable Entity source, String effectId) {
        if (effectId == null) {
            return false;
        }
        ResourceLocation id = ResourceLocation.tryParse(effectId);
        if (id == null) {
            return false;
        }
        MobEffect effect = ForgeRegistries.MOB_EFFECTS.getValue(id);
        return effect != null && isAllowed(source, effect);
    }

    public static void clear() {
        ALL_EFFECTS.clear();
        BY_SOURCE.clear();
    }
}
