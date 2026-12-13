package dev.stephan.kingdommod.ability;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.jspecify.annotations.Nullable;

public record ArcRenderState(
        Matrix3x2fc pose,
        float centerX,
        float centerY,
        float outerRadius,
        float innerRadius,
        float startDegrees,
        float sweepDegrees,
        int color,
        @Nullable ScreenRectangle scissorArea,
        @Nullable ScreenRectangle bounds
) implements GuiElementRenderState {

    private static final int SEGMENTS_PER_FULL_CIRCLE = 90;

    public static void circle(GuiGraphicsExtractor graphics, float x, float y, float radius, int color) {
        arc(graphics, x, y, radius, 0f, 0f, 360f, color);
    }

    public static void arc(GuiGraphicsExtractor graphics, float x, float y, float outerRadius, float innerRadius,
                           float startDegrees, float sweepDegrees, int color) {
        if (sweepDegrees == 0f || outerRadius <= 0f) return;

        Matrix3x2f pose = new Matrix3x2f(graphics.pose());
        ScreenRectangle scissor = graphics.scissorStack.peek();
        int r = (int) Math.ceil(outerRadius);
        ScreenRectangle bounds = new ScreenRectangle((int) x - r, (int) y - r, 2 * r, 2 * r).transformMaxBounds(pose);
        if (scissor != null) bounds = scissor.intersection(bounds);

        graphics.guiRenderState.addGuiElement(new ArcRenderState(
                pose, x, y, outerRadius, Math.max(0f, innerRadius), startDegrees, sweepDegrees, color, scissor, bounds));
    }

    @Override
    public void buildVertices(VertexConsumer consumer) {
        int segments = Math.max(1, (int) Math.ceil(SEGMENTS_PER_FULL_CIRCLE * Math.abs(sweepDegrees) / 360f));

        for (int i = 0; i < segments; i++) {
            double a0 = Math.toRadians(startDegrees + sweepDegrees * i / segments);
            double a1 = Math.toRadians(startDegrees + sweepDegrees * (i + 1) / segments);

            float cos0 = (float) Math.cos(a0), sin0 = (float) Math.sin(a0);
            float cos1 = (float) Math.cos(a1), sin1 = (float) Math.sin(a1);

            float[] xs = {
                    centerX + cos0 * outerRadius,
                    centerX + cos1 * outerRadius,
                    centerX + cos1 * innerRadius,
                    centerX + cos0 * innerRadius
            };
            float[] ys = {
                    centerY + sin0 * outerRadius,
                    centerY + sin1 * outerRadius,
                    centerY + sin1 * innerRadius,
                    centerY + sin0 * innerRadius
            };

            float area = 0f;
            for (int v = 0; v < 4; v++) {
                int n = (v + 1) % 4;
                area += xs[v] * ys[n] - xs[n] * ys[v];
            }
            if (area > 0f) {
                for (int v = 3; v >= 0; v--) consumer.addVertexWith2DPose(pose, xs[v], ys[v]).setColor(color);
            } else {
                for (int v = 0; v < 4; v++) consumer.addVertexWith2DPose(pose, xs[v], ys[v]).setColor(color);
            }
        }
    }

    @Override
    public RenderPipeline pipeline() {
        return RenderPipelines.GUI;
    }

    @Override
    public TextureSetup textureSetup() {
        return TextureSetup.noTexture();
    }
}
