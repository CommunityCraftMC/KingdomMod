package dev.stephan.kingdommod.Handlers;

import com.mojang.authlib.GameProfile;
import dev.stephan.kingdommod.KingdomMod;
import dev.stephan.kingdommod.waypoint.FollowManager;
import dev.stephan.kingdommod.waypoint.Waypoint;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CoordinateHandler {

    private static final Pattern COORD_PATTERN = Pattern.compile("\\[x:\\s*(-?\\d+),\\s*y:\\s*(-?\\d+),\\s*z:\\s*(-?\\d+)]");

    public void register() {
        ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signedMessage, sender, params, time) -> {
            handleCoordinateMessage(message);
            return true;
        });

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> handleCoordinateMessage(message));
    }

    public static void handleCoordinateMessage(Component message) {
        String raw = message.getString();
        Matcher matcher = COORD_PATTERN.matcher(raw);
        if (!matcher.find()) return;

        int x = Integer.parseInt(matcher.group(1));
        int y = Integer.parseInt(matcher.group(2));
        int z = Integer.parseInt(matcher.group(3));

        String name = extractIGN(raw);
        if (name == null) return;

        GameProfile profile = getProfile(name);
        if (FollowManager.isFollowing(name) || KingdomMod.config.AutoFollow) {
            FollowManager.addFollowWaypoint(new Waypoint(profile, new BlockPos(x, y, z)));
        }
    }

    public static String extractIGN(String messageString) {
        Pattern newFormatPattern = Pattern.compile("\\(To\\s+([A-Za-z0-9_]+)\\)");
        Matcher newFormatMatcher = newFormatPattern.matcher(messageString);
        if (newFormatMatcher.find()) return newFormatMatcher.group(1);

        if (messageString.contains("->")) {
            String[] parts = messageString.split("->");
            if (parts.length < 2) return null;
            return parts[0].replace("[PRIVATE]", "").trim().split(" ")[0].trim();
        } else {
            Pattern ignPattern = Pattern.compile("(?:\\[.*?])*\\s*([A-Za-z0-9_]+):");
            Matcher matcher = ignPattern.matcher(messageString);
            if (matcher.find()) return matcher.group(1);
        }
        return null;
    }

    public static GameProfile getProfile(String name) {
        Minecraft client = Minecraft.getInstance();
        ClientPacketListener connection = client.getConnection();

        if (connection != null) {
            for (PlayerInfo entry : connection.getOnlinePlayers()) {
                if (entry.getProfile().name().equalsIgnoreCase(name)) return entry.getProfile();
            }
        }
        return new GameProfile(UUIDUtil.createOfflinePlayerUUID(name), name);
    }

    public static void sendCoordinates() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        double x = client.player.getX();
        double y = client.player.getY();
        double z = client.player.getZ();
        String message = String.format("[x:%d, y:%d, z:%d]", Math.round(x), Math.round(y), Math.round(z));
        String prefix = KingdomMod.config.CoordsPrefix == null ? "" : KingdomMod.config.CoordsPrefix.trim();
        if (!prefix.isEmpty()) message = prefix + " " + message;
        client.player.connection.sendChat(message);
    }
}
