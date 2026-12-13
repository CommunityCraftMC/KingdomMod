package dev.stephan.kingdommod.Handlers;

import dev.stephan.kingdommod.KingdomMod;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class TooltipHandler {

    private final int MAX_ANVIL_COST = 39;

    public void registerRepairTooltip() {
        ItemTooltipCallback.EVENT.register(this::addRepairCostTooltip);
    }

    private void addRepairCostTooltip(ItemStack stack, Item.TooltipContext ctx, TooltipFlag flag, List<Component> lines) {
        if (!KingdomMod.config.ShowRepairCost || !stack.isDamageableItem()) return;

        int cost = getRepairCost(stack);
        if (cost > MAX_ANVIL_COST) {
            lines.add(Component.literal("Verwachte fix prijs: Too Expensive!").withStyle(ChatFormatting.RED));
        } else {
            lines.add(Component.literal("Verwachte fix prijs: " + cost + " levels").withStyle(ChatFormatting.GREEN));
        }
    }

    private int getRepairCost(ItemStack stack) {
        Integer repairCost = stack.get(DataComponents.REPAIR_COST);
        int estimated = calculateEstimatedRepairCost(stack, repairCost != null ? repairCost : 0);
        return Math.max(1, estimated);
    }

    private int calculateEstimatedRepairCost(ItemStack stack, int baseCost) {
        int missing = stack.getDamageValue();
        int max = stack.getMaxDamage();
        int diamonds = (int) Math.ceil((double) missing / (max * 0.25));
        return baseCost + diamonds;
    }
}
