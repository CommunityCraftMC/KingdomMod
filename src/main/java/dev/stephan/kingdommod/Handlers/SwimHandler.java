package dev.stephan.kingdommod.Handlers;

import dev.stephan.kingdommod.KingdomMod;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;

public class SwimHandler {

    public void registerSwimListener() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(Minecraft client) {
        ClientLevel level = client.level;
        if (level == null || !KingdomMod.config.SwimAnimation) return;

        ClientPacketListener connection = client.getConnection();
        String serverAddress = connection != null && connection.getServerData() != null
                ? connection.getServerData().ip
                : "localhost";

        if (serverAddress != null && (serverAddress.endsWith("communitycraft.nl") || "localhost".equalsIgnoreCase(serverAddress))) {
            disableSwimming(level);
        }
    }

    private static void disableSwimming(ClientLevel level) {
        for (Player player : level.players()) {
            if (player.isSwimming()) {
                player.setSwimming(false);
                player.setPose(Pose.STANDING);
            }
        }
    }
}
