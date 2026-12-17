package com.morecallback.event;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.Event;

public class PlayerSelectedSlotChangeEvent extends Event {
    private final Player player;
    private final int previousSlot;
    private final int currentSlot;
    private final ItemStack previousItemStack;
    private final ItemStack currentItemStack;

    public PlayerSelectedSlotChangeEvent(Player player, int previousSlot, int currentSlot,
                                         ItemStack previousItemStack, ItemStack currentItemStack) {
        this.player = player;
        this.previousSlot = previousSlot;
        this.currentSlot = currentSlot;
        this.previousItemStack = previousItemStack;
        this.currentItemStack = currentItemStack;
    }

    public Player getPlayer() {
        return player;
    }

    public int getPreviousSlot() {
        return previousSlot;
    }

    public int getCurrentSlot() {
        return currentSlot;
    }

    public ItemStack getPreviousItemStack() {
        return previousItemStack;
    }

    public ItemStack getCurrentItemStack() {
        return currentItemStack;
    }
}
