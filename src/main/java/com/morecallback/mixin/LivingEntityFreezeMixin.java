package com.morecallback.mixin;

import com.morecallback.event.CanFreezeEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityFreezeMixin {
    @Inject(method = "canFreeze", at = @At("RETURN"), cancellable = true)
    private void morecallback$publishCanFreeze(CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        CanFreezeEvent event = new CanFreezeEvent(self, cir.getReturnValue());
        MinecraftForge.EVENT_BUS.post(event);
        if (event.isModified()) {
            cir.setReturnValue(event.isCanFreeze());
        }
    }
}
