package dev.stephan.kingdommod.ability;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class Ability {

    public final String id;
    public final Item hudItemType;
    public final String abilityName;
    public final int maxCooldownTicks;
    public int cooldownTicks = 0;
    public int hudX;
    public int hudY;
    public final TriggerType trigger;

    private ItemStack hudItem;

    public Ability(String id, Item hudItemType, String abilityName, int maxCooldownTicks, int hudX, int hudY, TriggerType trigger) {
        this.id = id;
        this.hudItemType = hudItemType;
        this.abilityName = abilityName;
        this.maxCooldownTicks = maxCooldownTicks;
        this.hudX = hudX;
        this.hudY = hudY;
        this.trigger = trigger;
    }

    public ItemStack getHudItem() {
        if (hudItem == null) hudItem = new ItemStack(hudItemType);
        return hudItem;
    }

    public void tick() {
        if (cooldownTicks > 0) {
            cooldownTicks--;
        }
    }

    public void tryActivate() {
        if (cooldownTicks > 0) return;
        cooldownTicks = maxCooldownTicks;
    }

}
