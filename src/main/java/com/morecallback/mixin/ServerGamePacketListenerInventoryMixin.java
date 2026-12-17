package com.morecallback.mixin;

import com.morecallback.event.PlayerSelectedSlotChangeEvent;
import net.minecraft.network.protocol.game.ServerboundPickItemPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerInventoryMixin {
    @Shadow
    public ServerPlayer player;

    @Unique
    private int morecallback$previousSelectedSlot;

    @Unique
    private ItemStack morecallback$previousItemStack = ItemStack.EMPTY;

    @Inject(
            method = "handleSetCarriedItem(Lnet/minecraft/network/protocol/game/ServerboundSetCarriedItemPacket;)V",
            at = @At("HEAD"),
            require = 1
    )
    private void morecallback$captureCarriedItem(ServerboundSetCarriedItemPacket packet, CallbackInfo ci) {
        this.morecallback$captureInventorySelection();
    }

    @Inject(
            method = "handleSetCarriedItem(Lnet/minecraft/network/protocol/game/ServerboundSetCarriedItemPacket;)V",
            at = @At("TAIL"),
            require = 1
    )
    private void morecallback$publishCarriedItem(ServerboundSetCarriedItemPacket packet, CallbackInfo ci) {
        this.morecallback$publishInventorySelection();
    }

    @Inject(
            method = "handlePickItem(Lnet/minecraft/network/protocol/game/ServerboundPickItemPacket;)V",
            at = @At("HEAD"),
            require = 1
    )
    private void morecallback$capturePickItem(ServerboundPickItemPacket packet, CallbackInfo ci) {
        this.morecallback$captureInventorySelection();
    }

    @Inject(
            method = "handlePickItem(Lnet/minecraft/network/protocol/game/ServerboundPickItemPacket;)V",
            at = @At("TAIL"),
            require = 1
    )
    private void morecallback$publishPickItem(ServerboundPickItemPacket packet, CallbackInfo ci) {
        this.morecallback$publishInventorySelection();
    }

    @Unique
    private void morecallback$captureInventorySelection() {
        Inventory inventory = this.player.getInventory();
        this.morecallback$previousSelectedSlot = inventory.selected;
        this.morecallback$previousItemStack = inventory.getSelected();
    }

    @Unique
    private void morecallback$publishInventorySelection() {
        Inventory inventory = this.player.getInventory();
        int currentSelectedSlot = inventory.selected;
        if (currentSelectedSlot == this.morecallback$previousSelectedSlot) {
            return;
        }

        ItemStack previousItemStack = this.morecallback$previousItemStack;
        this.morecallback$previousItemStack = ItemStack.EMPTY;
        MinecraftForge.EVENT_BUS.post(new PlayerSelectedSlotChangeEvent(
                this.player,
                this.morecallback$previousSelectedSlot,
                currentSelectedSlot,
                previousItemStack,
                inventory.getSelected()
        ));
    }
}
