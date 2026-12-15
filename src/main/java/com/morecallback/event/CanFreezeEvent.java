package com.morecallback.event;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.eventbus.api.Event;

public class CanFreezeEvent extends Event {
    private final LivingEntity entity;
    private final boolean originalCanFreeze;
    private Boolean canFreeze;

    public CanFreezeEvent(LivingEntity entity, boolean originalCanFreeze) {
        this.entity = entity;
        this.originalCanFreeze = originalCanFreeze;
    }

    public LivingEntity getEntity() {
        return entity;
    }

    public boolean getOriginalCanFreeze() {
        return originalCanFreeze;
    }

    public boolean isCanFreeze() {
        return canFreeze == null ? originalCanFreeze : canFreeze;
    }

    public void setCanFreeze(boolean canFreeze) {
        this.canFreeze = canFreeze;
    }

    public boolean isModified() {
        return canFreeze != null;
    }

    public String getEntityTypeId() {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
    }
}
