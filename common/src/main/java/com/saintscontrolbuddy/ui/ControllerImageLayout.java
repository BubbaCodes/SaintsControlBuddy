package com.saintscontrolbuddy.ui;

final class ControllerImageLayout {
    private ControllerImageLayout() {
    }

    static int height(int width, int height, int statusLines) {
        int bottom = height - 42 - Math.max(0, statusLines - 1) * 9;
        return Math.max(0, Math.min(64, Math.min((width - 24) * 9 / 16, bottom - 136)));
    }
}
