package dev.stephan.kingdommod.ability;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public class AbilityRenderer {

    public static void drawRing(GuiGraphicsExtractor graphics, float screenX, float screenY, float radius, float thickness, int color, float percentFilled) {
        ArcRenderState.arc(graphics, screenX, screenY, radius, radius - thickness, -90f, -360f * percentFilled, color);
    }

    public static void drawCooldownCircle(GuiGraphicsExtractor graphics, float screenX, float screenY, float radius, int color, int percentRemaining) {
        ArcRenderState.circle(graphics, screenX, screenY, radius, color);

        Font font = Minecraft.getInstance().font;
        String text = String.valueOf(percentRemaining);
        int textWidth = font.width(text);
        graphics.text(font, text, Math.round(screenX - textWidth / 2f), Math.round(screenY + 5), 0xFF000000, false);
    }

    public static void drawAbilityCooldown(GuiGraphicsExtractor graphics, Ability ability, ItemStack stack, int backgroundColor, int ringColor, int progressColor, float circleRadius, float ringRadius, float ringWidth, int percent) {
        if (ability.cooldownTicks <= 0) return;

        drawCooldownCircle(graphics, ability.hudX, ability.hudY, circleRadius, backgroundColor, percent);
        drawRing(graphics, ability.hudX, ability.hudY, ringRadius, ringWidth, ringColor, 1f);
        drawRing(graphics, ability.hudX, ability.hudY, ringRadius, ringWidth, progressColor, percent / (ability.maxCooldownTicks / 20f));
        graphics.item(stack, ability.hudX - 8, ability.hudY - 12);
    }

}
