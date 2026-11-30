package com.saintscontrolbuddy.input;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class RainbowBlockOutline {
    private static final long CYCLE_NANOS = 8_000_000_000L;
    private static final int SEGMENTS_PER_BLOCK = 12;
    private static final int MAX_SEGMENTS_PER_EDGE = 64;

    private RainbowBlockOutline() {
    }

    public static int color(double x, double y, double z, long timeNanos) {
        double phase = (double) Math.floorMod(timeNanos, CYCLE_NANOS) / CYCLE_NANOS;
        double position = (x + y + z) * 0.5 + phase;
        float hue = Math.min((float) (position - Math.floor(position)), Math.nextDown(1.0F));
        return 0xFF000000 | Mth.hsvToRgb(hue, 1.0F, 1.0F);
    }

    public static void render(VoxelShape shape, PoseStack.Pose pose, VertexConsumer vertices,
                              float width, long timeNanos) {
        shape.forAllEdges((x1, y1, z1, x2, y2, z2) -> {
            double dx = x2 - x1;
            double dy = y2 - y1;
            double dz = z2 - z1;
            double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (length == 0) {
                return;
            }
            int segments = Math.min(MAX_SEGMENTS_PER_EDGE, Math.max(1, (int) Math.ceil(length * SEGMENTS_PER_BLOCK)));
            float nx = (float) (dx / length);
            float ny = (float) (dy / length);
            float nz = (float) (dz / length);
            for (int i = 0; i < segments; i++) {
                vertex(vertices, pose, x1 + dx * i / segments, y1 + dy * i / segments,
                        z1 + dz * i / segments, nx, ny, nz, width, timeNanos);
                vertex(vertices, pose, x1 + dx * (i + 1) / segments, y1 + dy * (i + 1) / segments,
                        z1 + dz * (i + 1) / segments, nx, ny, nz, width, timeNanos);
            }
        });
    }

    private static void vertex(VertexConsumer vertices, PoseStack.Pose pose, double x, double y, double z,
                               float nx, float ny, float nz, float width, long timeNanos) {
        vertices.addVertex(pose, (float) x, (float) y, (float) z)
                .setColor(color(x, y, z, timeNanos))
                .setNormal(pose, nx, ny, nz)
                .setLineWidth(width);
    }
}
