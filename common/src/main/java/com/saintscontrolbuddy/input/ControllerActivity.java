package com.saintscontrolbuddy.input;

import java.util.Set;

public final class ControllerActivity {
    private ControllerActivity() {
    }

    public static boolean detected(Set<Integer> current, Set<Integer> previous,
                                   float leftX, float leftY, float rightX, float rightY) {
        return current.stream().anyMatch(button -> !previous.contains(button))
                || leftX != 0 || leftY != 0 || rightX != 0 || rightY != 0;
    }

    public static boolean detectedAfterHandoff(Set<Integer> current, Set<Integer> previous,
                                                float[] axes, float[] baseline) {
        if (current.stream().anyMatch(button -> !previous.contains(button))) {
            return true;
        }
        for (int i = 0; i < axes.length; i++) {
            if (axes[i] != 0 && Math.abs(axes[i] - baseline[i]) >= 0.15F) {
                return true;
            }
        }
        return false;
    }
}
