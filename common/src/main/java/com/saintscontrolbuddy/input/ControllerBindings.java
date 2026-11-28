package com.saintscontrolbuddy.input;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

public final class ControllerBindings {
    public static final int RIGHT_TRIGGER = 100;
    public static final int LEFT_TRIGGER = 101;
    public static final int RAW_BUTTON_BASE = 1000;

    private final Map<ControllerAction, Integer> bindings = new EnumMap<>(ControllerAction.class);

    public ControllerBindings() {
        for (ControllerAction action : ControllerAction.values()) {
            bindings.put(action, action.defaultBinding);
        }
    }

    public int get(ControllerAction action) {
        return bindings.get(action);
    }

    public void set(ControllerAction action, int input) {
        if (!isValid(input)) {
            throw new IllegalArgumentException("Invalid controller input: " + input);
        }
        bindings.put(action, input);
    }

    public boolean pressed(ControllerAction action, Set<Integer> pressedInputs) {
        return pressedInputs.contains(get(action));
    }

    public static boolean isValid(int input) {
        return input >= 0 && input < org.lwjgl.sdl.SDLGamepad.SDL_GAMEPAD_BUTTON_COUNT
                || input == RIGHT_TRIGGER || input == LEFT_TRIGGER
                || input >= RAW_BUTTON_BASE && input < RAW_BUTTON_BASE + 1024;
    }
}
