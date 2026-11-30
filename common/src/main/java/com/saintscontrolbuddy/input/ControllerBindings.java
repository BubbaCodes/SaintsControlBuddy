package com.saintscontrolbuddy.input;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

public final class ControllerBindings {
    public static final int RIGHT_TRIGGER = 100;
    public static final int LEFT_TRIGGER = 101;
    public static final int RAW_BUTTON_BASE = 1000;
    public static final int NO_MODIFIER = -1;

    private final Map<ControllerAction, Integer> bindings = new EnumMap<>(ControllerAction.class);
    private final Map<ControllerAction, Integer> modifiers = new EnumMap<>(ControllerAction.class);

    public ControllerBindings() {
        for (ControllerAction action : ControllerAction.values()) {
            bindings.put(action, action.defaultBinding);
            modifiers.put(action, NO_MODIFIER);
        }
    }

    public int get(ControllerAction action) {
        return bindings.get(action);
    }

    public void set(ControllerAction action, int input) {
        set(action, input, NO_MODIFIER);
    }

    public void set(ControllerAction action, int input, int modifier) {
        if (!isValid(input)) {
            throw new IllegalArgumentException("Invalid controller input: " + input);
        }
        if (modifier != NO_MODIFIER && (!isValid(modifier) || modifier == input)) {
            throw new IllegalArgumentException("Invalid controller modifier: " + modifier);
        }
        bindings.put(action, input);
        modifiers.put(action, modifier);
    }

    public int modifier(ControllerAction action) {
        return modifiers.get(action);
    }

    public boolean pressed(ControllerAction action, Set<Integer> pressedInputs) {
        return pressedInputs.contains(get(action))
                && (modifier(action) == NO_MODIFIER || pressedInputs.contains(modifier(action)));
    }

    public static boolean isValid(int input) {
        return input >= 0 && input < org.lwjgl.sdl.SDLGamepad.SDL_GAMEPAD_BUTTON_COUNT
                || input == RIGHT_TRIGGER || input == LEFT_TRIGGER
                || input >= RAW_BUTTON_BASE && input < RAW_BUTTON_BASE + 1024;
    }
}
