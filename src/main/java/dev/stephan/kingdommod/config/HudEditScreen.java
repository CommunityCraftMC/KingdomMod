package dev.stephan.kingdommod.config;

import com.mojang.blaze3d.platform.InputConstants;
import dev.stephan.kingdommod.KingdomMod;
import dev.stephan.kingdommod.ability.Ability;
import dev.stephan.kingdommod.ability.AbilityManager;
import dev.stephan.kingdommod.ability.ArcRenderState;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.awt.Color;

public class HudEditScreen extends Screen {

    private static final int CIRCLE_RADIUS = 16;
    private Ability draggingAbility = null;
    private int dragOffsetX;
    private int dragOffsetY;

    public HudEditScreen() {
        super(Component.literal("Edit HUD"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);

        Font font = Minecraft.getInstance().font;

        int lightGray = new Color(220, 220, 220, 120).getRGB();
        int darkGray  = new Color(80, 80, 80, 120).getRGB();

        for (Ability ability : AbilityManager.ABILITIES) {
            int x = ability.hudX;
            int y = ability.hudY;

            ArcRenderState.circle(graphics, x, y, CIRCLE_RADIUS, darkGray);
            ArcRenderState.circle(graphics, x, y, CIRCLE_RADIUS - 2, lightGray);

            graphics.item(ability.getHudItem(), x - 8, y - 12);

            String previewText = String.valueOf(ability.maxCooldownTicks / 20);
            int textWidth = font.width(previewText);
            graphics.text(
                    font,
                    previewText,
                    x - textWidth / 2,
                    y - font.lineHeight / 2 + 9,
                    Color.BLACK.getRGB(),
                    false
            );
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(event, doubleClick);

        for (Ability ability : AbilityManager.ABILITIES) {
            if (isMouseOverCircle(event.x(), event.y(), ability.hudX, ability.hudY)) {
                draggingAbility = ability;
                dragOffsetX = (int) (event.x() - ability.hudX);
                dragOffsetY = (int) (event.y() - ability.hudY);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (draggingAbility != null) {

            KingdomMod.config.setAbilityHud(
                    draggingAbility.id,
                    draggingAbility.hudX,
                    draggingAbility.hudY
            );

            AutoConfig.getConfigHolder(KingdomModConfig.class).save();
        }

        draggingAbility = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (draggingAbility == null) return super.mouseDragged(event, dx, dy);

        Minecraft client = Minecraft.getInstance();
        int screenW = client.getWindow().getGuiScaledWidth();
        int screenH = client.getWindow().getGuiScaledHeight();

        int newX = (int) (event.x() - dragOffsetX);
        int newY = (int) (event.y() - dragOffsetY);

        newX = Math.max(CIRCLE_RADIUS, Math.min(newX, screenW - CIRCLE_RADIUS));
        newY = Math.max(CIRCLE_RADIUS, Math.min(newY, screenH - CIRCLE_RADIUS));

        draggingAbility.hudX = newX;
        draggingAbility.hudY = newY;

        return true;
    }

    private boolean isMouseOverCircle(double mouseX, double mouseY, int x, int y) {
        double dx = mouseX - x;
        double dy = mouseY - y;
        return dx * dx + dy * dy <= CIRCLE_RADIUS * CIRCLE_RADIUS;
    }
}
