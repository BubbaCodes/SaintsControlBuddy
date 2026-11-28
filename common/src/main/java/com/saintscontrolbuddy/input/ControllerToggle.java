package com.saintscontrolbuddy.input;

public final class ControllerToggle {
    private boolean latched;

    public boolean update(boolean pressed, boolean justPressed, boolean toggle) {
        if (!toggle) {
            latched = false;
            return pressed;
        }
        if (justPressed) {
            latched = !latched;
        }
        return latched;
    }

    public void reset() {
        latched = false;
    }

    public static boolean shouldClick(boolean justPressed, boolean active) {
        return justPressed && active;
    }
}
