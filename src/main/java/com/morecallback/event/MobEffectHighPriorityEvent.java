package com.morecallback.event;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.Event;

import javax.annotation.Nullable;

public class MobEffectHighPriorityEvent extends Event {
    private final LivingEntity entity;
    private final MobEffectInstance effectInstance;
    @Nullable
    private final Entity source;
    private boolean forceApply;

    public MobEffectHighPriorityEvent(LivingEntity entity, MobEffectInstance effectInstance,
                                      @Nullable Entity source) {
        this.entity = entity;
        this.effectInstance = effectInstance;
        this.source = source;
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
