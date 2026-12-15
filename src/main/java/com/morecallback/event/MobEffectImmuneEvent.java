package com.morecallback.event;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.Event;

import javax.annotation.Nullable;

public class MobEffectImmuneEvent extends Event {
    private final LivingEntity entity;
    private final MobEffectInstance effectInstance;
    @Nullable
    private final Entity source;
    private final boolean originalAllowed;
    private boolean immune;
    private boolean forceApply;

    public MobEffectImmuneEvent(LivingEntity entity, MobEffectInstance effectInstance,
                                @Nullable Entity source, boolean originalAllowed) {
        this.entity = entity;
        this.effectInstance = effectInstance;
        this.source = source;
        this.originalAllowed = originalAllowed;
    }

    public LivingEntity getEntity() {
        return entity;
    }

    public MobEffectInstance getEffectInstance() {
        return effectInstance;
    }

    @Nullable
    public Entity getSource() {
        return source;
    }

    public boolean isOriginalAllowed() {
        return originalAllowed;
    }

    public boolean isImmune() {
        return immune;
    }

    public void setImmune(boolean immune) {
        this.immune = immune;
    }

    public boolean isForceApply() {
        return forceApply;
    }

    public void setForceApply(boolean forceApply) {
        this.forceApply = forceApply;
    }

    public String getEntityTypeId() {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
    }

    public String getEffectId() {
        return BuiltInRegistries.MOB_EFFECT.getKey(effectInstance.getEffect()).toString();
    }

    @Nullable
    public String getSourceId() {
        return source == null ? null : BuiltInRegistries.ENTITY_TYPE.getKey(source.getType()).toString();
    }
}
