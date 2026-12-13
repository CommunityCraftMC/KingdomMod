package dev.stephan.kingdommod.Handlers;

import com.mojang.blaze3d.platform.InputConstants;
import dev.stephan.kingdommod.config.HudEditScreen;
import dev.stephan.kingdommod.waypoint.WaypointRenderer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class KeybindHandler {

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("kingdommod", "communitycraft"));

    private final KeyMapping sendCoordsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.kingdommod.send_coords", InputConstants.Type.KEYBOARD, InputConstants.KEY_R, CATEGORY));
    private final KeyMapping clearWaypointsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.kingdommod.clear_waypoints", InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CATEGORY));
    private final KeyMapping editHudKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.kingdommod.edit_hud", InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CATEGORY));

    public void registerKeybinds() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(Minecraft client) {
        while (sendCoordsKey.consumeClick()) CoordinateHandler.sendCoordinates();

        while (clearWaypointsKey.consumeClick()) WaypointRenderer.followWaypoints.clear();

        while (editHudKey.consumeClick()) client.gui.setScreen(new HudEditScreen());
    }
}
