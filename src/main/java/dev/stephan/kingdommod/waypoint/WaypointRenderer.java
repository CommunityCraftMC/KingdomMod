package dev.stephan.kingdommod.waypoint;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.stephan.kingdommod.KingdomMod;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class WaypointRenderer {

    private static final int FULL_BRIGHT = 0xF000F0;

    private static final Minecraft client = Minecraft.getInstance();
    public static final List<Waypoint> followWaypoints = new ArrayList<>();

    public static void init() {
        LevelRenderEvents.COLLECT_SUBMITS.register(WaypointRenderer::renderInWorld);
    }

    public static void renderInWorld(LevelRenderContext context) {
        CameraRenderState camera = context.levelState().cameraRenderState;
        Entity focused = client.getCameraEntity();
        if (focused == null) return;

        Vec3 camPos = camera.pos;
        float partialTicks = camera.cameraEntityPartialTicks;

        synchronized (followWaypoints) {
            for (Waypoint pt : followWaypoints) {
                double x = pt.getX() + 0.5;
                double y = pt.getY() + 0.5;
                double z = pt.getZ() + 0.5;

                double dx = x - camPos.x;
                double dy = y - camPos.y;
                double dz = z - camPos.z;

                double distance = Math.sqrt(camPos.distanceToSqr(x, y, z));

                boolean isPointedAt = isPointedAt(pt, focused, partialTicks);

                renderWaypoint(context.poseStack(), context.submitNodeCollector(), camera, distance, isPointedAt,
                        pt.getPlayerName(), dx, dy, dz, pt.player());
            }
        }
    }

    public static void renderWaypoint(PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, double distance,
                                      boolean isPointedAt, String name, double baseX, double baseY, double baseZ, GameProfile profile) {
        name = name + " (" + (int) distance + "m)";
        double maxDistance = client.options.renderDistance().get() * 16.0 * 0.99;
        double adjustedDistance = distance;

        if (distance > maxDistance) {
            baseX = baseX / distance * maxDistance;
            baseY = baseY / distance * maxDistance;
            baseZ = baseZ / distance * maxDistance;
            adjustedDistance = maxDistance;
        }

        float scale = ((float) adjustedDistance * 0.1F + 1.0F) * 0.0266F * (KingdomMod.config.FollowWaypointScale / 100f);

        poseStack.pushPose();
        poseStack.translate(baseX, baseY, baseZ);
        poseStack.rotate(camera.orientation);
        poseStack.translate(0, 0, 0.06f);
        poseStack.scale(scale, -scale, scale);

        float fade = distance > 5.0 ? 1.0F : (float) distance / 5.0F;

        Identifier skinTexture = client.getSkinManager().createLookup(profile, false).get().body().texturePath();

        collector.submitCustomGeometry(poseStack, RenderTypes.textSeeThrough(skinTexture), WaypointRenderer::buildHeadQuads);

        if (isPointedAt) {
            Font font = client.font;
            int elevateBy = -19;
            int alpha = (int) (255.0F * fade) << 24;
            int textColor = alpha | 0xFFFFFF;
            int outlineColor = alpha | 0x000000;
            FormattedCharSequence text = Component.literal(name).getVisualOrderText();
            float x = -font.width(name) / 2f;

            for (int ox = -1; ox <= 1; ox++) {
                for (int oy = -1; oy <= 1; oy++) {
                    if (ox == 0 && oy == 0) continue;
                    collector.submitText(poseStack, x + ox, elevateBy + oy, text, false,
                            Font.DisplayMode.SEE_THROUGH, FULL_BRIGHT, outlineColor, 0, 0);
                }
            }

            collector.submitText(poseStack, x, elevateBy, text, false,
                    Font.DisplayMode.SEE_THROUGH, FULL_BRIGHT, textColor, 0, 0);
        }

        poseStack.popPose();
    }

    private static void buildHeadQuads(PoseStack.Pose pose, VertexConsumer buffer) {
        float width = 9F;
        float height = 9F;
        int color = 0xFFFFFFFF;

        float u1 = 8f / 64f;
        float u2 = 16f / 64f;
        float v1 = 8f / 64f;
        float v2 = 16f / 64f;

        buffer.addVertex(pose, -width, -height, 0).setUv(u1, v1).setColor(color);
        buffer.addVertex(pose, -width, height, 0).setUv(u1, v2).setColor(color);
        buffer.addVertex(pose, width, height, 0).setUv(u2, v2).setColor(color);
        buffer.addVertex(pose, width, -height, 0).setUv(u2, v1).setColor(color);

        float hu1 = 40f / 64f;
        float hu2 = 48f / 64f;
        float hv1 = 8f / 64f;
        float hv2 = 16f / 64f;

        buffer.addVertex(pose, -width, -height, 0).setUv(hu1, hv1).setColor(color);
        buffer.addVertex(pose, -width, height, 0).setUv(hu1, hv2).setColor(color);
        buffer.addVertex(pose, width, height, 0).setUv(hu2, hv2).setColor(color);
        buffer.addVertex(pose, width, -height, 0).setUv(hu2, hv1).setColor(color);
    }

    private static boolean isPointedAt(Waypoint waypoint, Entity cameraEntity, float partialTicks) {
        Vec3 cameraPos = cameraEntity.getEyePosition(partialTicks);
        Vec3 toTarget = new Vec3(waypoint.getX() + 0.5 - cameraPos.x, waypoint.getY() + 1.0 - cameraPos.y, waypoint.getZ() + 0.5 - cameraPos.z).normalize();

        Vec3 lookVec = cameraEntity.getViewVector(partialTicks).normalize();

        double dot = lookVec.dot(toTarget);

        double angleThreshold = Math.cos(Math.toRadians(10));

        return dot >= angleThreshold;
    }
}
