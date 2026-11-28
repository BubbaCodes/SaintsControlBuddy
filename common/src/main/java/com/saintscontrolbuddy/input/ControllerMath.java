package com.saintscontrolbuddy.input;

public final class ControllerMath {
    private ControllerMath() {
    }

    public static float axis(short raw, float deadzone) {
        float value = Math.max(-1.0F, raw / 32767.0F);
        float magnitude = Math.abs(value);
        return magnitude <= deadzone ? 0 : Math.copySign((magnitude - deadzone) / (1 - deadzone), value);
    }

    public static float movementAxis(float axis, int sensitivityPercent) {
        return Math.max(-1.0F, Math.min(1.0F, axis * sensitivityPercent / 100.0F));
    }

    public static double cursorDistance(float axis, int sensitivityPercent) {
        return axis * 12.0 * sensitivityPercent / 100.0;
    }

    public static double lookDelta(float axis, float sensitivity, double elapsedSeconds) {
        return axis * sensitivity * 120.0 * Math.max(0.0, Math.min(0.1, elapsedSeconds));
    }

    public static float[] movement(float keyboardLeft, float keyboardForward, float stickX, float stickY) {
        float left = Math.max(-1, Math.min(1, keyboardLeft - stickX));
        float forward = Math.max(-1, Math.min(1, keyboardForward - stickY));
        float length = (float) Math.sqrt(left * left + forward * forward);
        if (length > 1) {
            left /= length;
            forward /= length;
        }
        return new float[] {left, forward};
    }
}
