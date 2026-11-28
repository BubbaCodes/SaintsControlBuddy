package com.saintscontrolbuddy.input;

import java.util.List;

public final class SlotNavigator {
    public record Point(int x, int y) {}

    private SlotNavigator() {
    }

    public static int cyclicIndex(int current, int count, int direction) {
        if (count <= 0 || direction != -1 && direction != 1) {
            throw new IllegalArgumentException("Invalid navigation direction or item count");
        }
        if (current < 0 || current >= count) {
            return direction > 0 ? 0 : count - 1;
        }
        return Math.floorMod(current + direction, count);
    }

    public static Point next(List<Point> slots, double x, double y, int dx, int dy) {
        Point nearest = null;
        double nearestDistance = Double.POSITIVE_INFINITY;
        for (Point slot : slots) {
            double distance = Math.hypot(slot.x() - x, slot.y() - y);
            if (distance < nearestDistance) {
                nearest = slot;
                nearestDistance = distance;
            }
        }
        if (nearestDistance > 10) {
            return nearest;
        }
        Point best = null;
        double bestScore = Double.POSITIVE_INFINITY;
        for (Point slot : slots) {
            double forward = (slot.x() - x) * dx + (slot.y() - y) * dy;
            if (forward <= 1) {
                continue;
            }
            double sideways = Math.abs((slot.x() - x) * dy - (slot.y() - y) * dx);
            double score = forward + sideways * 2;
            if (score < bestScore) {
                best = slot;
                bestScore = score;
            }
        }
        return best;
    }
}
