package com.saintscontrolbuddy.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.shapes.Shapes;
import org.junit.jupiter.api.Test;

class RainbowBlockOutlineTest {
    @Test
    void fullBlockHasMultipleColorsThatMoveAndRepeat() {
        List<Integer> first = render(0);
        List<Integer> moved = render(1_000_000_000L);
        assertEquals(12 * 12 * 2, first.size());
        assertTrue(first.stream().distinct().count() > 6);
        assertNotEquals(first, moved);
        assertEquals(first, render(8_000_000_000L));
        for (int color : first) {
            assertEquals(255, color >>> 24);
        }
    }

    private static List<Integer> render(long time) {
        RecordingVertices vertices = new RecordingVertices();
        RainbowBlockOutline.render(Shapes.block(), new PoseStack().last(), vertices, 2, time);
        return vertices.colors;
    }

    private static final class RecordingVertices implements VertexConsumer {
        private final List<Integer> colors = new ArrayList<>();

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            return setColor(alpha << 24 | red << 16 | green << 8 | blue);
        }

        @Override
        public VertexConsumer setColor(int color) {
            colors.add(color);
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer setUv3(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            return this;
        }

        @Override
        public VertexConsumer setLineWidth(float width) {
            return this;
        }
    }
}
