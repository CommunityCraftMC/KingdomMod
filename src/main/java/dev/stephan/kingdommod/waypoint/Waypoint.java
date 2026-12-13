package dev.stephan.kingdommod.waypoint;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

import java.io.Serializable;

public record Waypoint(GameProfile player, BlockPos pos) implements Serializable {

    private static final Minecraft client = Minecraft.getInstance();

    public String getPlayerName() {
        return player.name();
    }

    public int getX() {
        if (client.player == null) return 0;
        return (int) (pos.getX() / client.player.level().dimensionType().coordinateScale());
    }

    public int getZ() {
        if (client.player == null) return 0;
        return (int) (pos.getZ() / client.player.level().dimensionType().coordinateScale());
    }

    public int getY() {
        return pos.getY();
    }

}
