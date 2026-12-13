package dev.stephan.kingdommod.waypoint;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class FollowManager {

    private static final List<String> followers = new ArrayList<>();

    public static void followPlayer(String ign) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        followers.add(ign);
        client.player.sendSystemMessage(Component.literal("Now following: " + ign).withStyle(ChatFormatting.GREEN));
    }

    public static void unfollowPlayer(String ign) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        followers.remove(ign);
        WaypointRenderer.followWaypoints.removeIf(wp -> wp.getPlayerName().equals(ign));
        client.player.sendSystemMessage(Component.literal("Stopped following: " + ign).withStyle(ChatFormatting.GREEN));
    }

    public static void unfollowAllPlayers() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        followers.clear();
        WaypointRenderer.followWaypoints.clear();
        client.player.sendSystemMessage(Component.literal("Cleared following list").withStyle(ChatFormatting.GREEN));
    }

    public static boolean isFollowing(String ign) {
        return followers.contains(ign);
    }

    public static List<String> getFollowers() {
        return followers;
    }

    public static void addFollowWaypoint(Waypoint waypoint) {
        boolean found = false;
        for (int i = 0; i < WaypointRenderer.followWaypoints.size(); i++) {
            Waypoint existing = WaypointRenderer.followWaypoints.get(i);
            if (existing.getPlayerName().equals(waypoint.getPlayerName())) {
                WaypointRenderer.followWaypoints.set(i, waypoint);
                found = true;
                break;
            }
        }
        if (!found) WaypointRenderer.followWaypoints.add(waypoint);
    }
}
