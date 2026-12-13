package dev.stephan.kingdommod.ability;

import dev.stephan.kingdommod.KingdomMod;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.phys.AABB;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class AbilityManager {

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    public static final List<Ability> ABILITIES = new ArrayList<>();
    public static final Map<Integer, AABB> trackedArrows = new HashMap<>();

    public static void addAbility(Ability ability) {
        ABILITIES.add(ability);
    }

    public static Optional<String> getAbilityName(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return Optional.empty();

        ItemLore lore = stack.get(DataComponents.LORE);
        if (lore == null) return Optional.empty();

        for (Component line : lore.lines()) {
            String plain = line.getString();
            if (plain.startsWith("Ability:")) {
                String abilityName = plain.substring("Ability:".length()).trim();
                if (!abilityName.isEmpty()) return Optional.of(abilityName);
            }
        }

        return Optional.empty();
    }

    public static boolean hasAbility(ItemStack stack, String abilityName) {
        return getAbilityName(stack).map(a -> a.equals(abilityName)).orElse(false);
    }

    public static void RegisterAbility() {

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            ItemStack held = client.player.getMainHandItem();
            AbilityManager.tickAll();

            boolean leftClickPressed = client.options.keyAttack.isDown();
            boolean rightClickPressed = client.options.keyUse.isDown();

            AbilityManager.tryActivate(client, held, leftClickPressed, rightClickPressed);
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level == null || client.player == null) return;

            client.level.getEntitiesOfClass(Arrow.class,
                    client.player.getBoundingBox().inflate(128),
                    arrow -> {
                        Entity owner = arrow.getOwner();
                        return owner != null && owner.getUUID().equals(client.player.getUUID());
                    }
            ).forEach(arrow -> trackedArrows.put(arrow.getId(), arrow.getBoundingBox().inflate(1.1)));

            trackedArrows.keySet()
                    .removeIf(id -> client.level.getEntity(id) == null);
        });

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.MISC_OVERLAYS,
                Identifier.fromNamespaceAndPath("kingdommod", "ability_cooldowns"),
                (graphics, deltaTracker) -> {
                    if (!KingdomMod.config.ShowAbilityCooldown) return;

                    Minecraft mc = Minecraft.getInstance();
                    if (mc.player == null) return;

                    int backgroundColor = new Color(220, 220, 220, 100).getRGB();
                    int ringColor = new Color(80, 80, 80, 180).getRGB();
                    int progressColor = new Color(120, 255, 120, 80).getRGB();

                    for (Ability ability : AbilityManager.ABILITIES) {
                        boolean hasItem = mc.player.getInventory().getNonEquipmentItems().stream()
                                .anyMatch(s -> !s.isEmpty() && hasAbility(s, ability.abilityName));

                        if (!hasItem) continue;

                        ItemStack stack = ability.getHudItem().copy();
                        int percent = ability.cooldownTicks / 20;

                        if (percent > 0) {
                            AbilityRenderer.drawAbilityCooldown(
                                    graphics,
                                    ability,
                                    stack,
                                    backgroundColor,
                                    ringColor,
                                    progressColor,
                                    14,
                                    16,
                                    2,
                                    percent
                            );
                        }
                    }
                }
        );

        register(
                "molten_battle_axe",
                Items.DIAMOND_AXE,
                "Throw-Axe",
                20 * 90,
                50,
                50,
                TriggerType.RIGHT_CLICK
        );

        register(
                "ice_bow",
                Items.BOW,
                "Slow Arrow",
                20 * 120,
                100,
                100,
                TriggerType.SHOOT_BOW
        );
    }

    private static void register(String id, Item item, String abilityName, int cooldown, int x, int y, TriggerType trigger) {
        Ability ability = new Ability(
                id,
                item,
                abilityName,
                cooldown,
                x,
                y,
                trigger
        );

        ability.hudX = KingdomMod.config.getAbilityHudX(id, x);
        ability.hudY = KingdomMod.config.getAbilityHudY(id, y);

        addAbility(ability);
    }

    public static void tickAll() {
        for (Ability ability : ABILITIES) {
            ability.tick();
        }
    }

    public static void tryActivate(Minecraft client, ItemStack held, boolean leftClickPressed, boolean rightClickPressed) {
        if (client.player == null) return;

        for (Ability ability : ABILITIES) {
            switch (ability.trigger) {
                case LEFT_CLICK -> {
                    if (leftClickPressed && hasAbility(held, ability.abilityName)) {
                        ability.tryActivate();
                    }
                }
                case RIGHT_CLICK -> {
                    if (rightClickPressed && held != null
                            && hasAbility(held, ability.abilityName)) {
                        ability.tryActivate();
                    }
                }
                case SNEAK -> {
                    boolean hasAbilityArmor = false;
                    for (EquipmentSlot slot : ARMOR_SLOTS) {
                        if (hasAbility(client.player.getItemBySlot(slot), ability.abilityName)) {
                            hasAbilityArmor = true;
                            break;
                        }
                    }

                    if (client.options.keyShift.isDown() && hasAbilityArmor) {
                        ability.tryActivate();
                    }
                }
                default -> { }
            }
        }
    }
}
