package com.saintscontrolbuddy.input;

final class MapZoomControls {
    private int direction;
    private int ticks;

    int update(boolean modifier, float stickY) {
        int next = modifier && stickY < -0.5F ? 1 : modifier && stickY > 0.5F ? -1 : 0;
        if (next == 0) {
            ticks = 0;
        } else if (next != direction || ++ticks >= 5) {
            ticks = 0;
            direction = next;
            return next;
        }
        direction = next;
        return 0;
    }

    void reset() {
        direction = 0;
        ticks = 0;
    }
}
