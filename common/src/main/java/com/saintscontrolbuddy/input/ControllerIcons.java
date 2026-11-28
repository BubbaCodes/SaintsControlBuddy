package com.saintscontrolbuddy.input;

import org.lwjgl.sdl.SDLGamepad;

public final class ControllerIcons {
    public static final int LEFT_STICK = 40;
    public static final int RIGHT_STICK = 41;
    public static final int DPAD = 42;
    private static final int FIRST_GLYPH = 0xE000;

    private ControllerIcons() {
    }

    public static int index(int binding, int type) {
        int shared = switch (binding) {
            case SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_UP -> 36;
            case SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_DOWN -> 37;
            case SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_LEFT -> 38;
            case SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_RIGHT -> 39;
            default -> -1;
        };
        if (shared >= 0) {
            return shared;
        }
        int family = switch (ControllerFamily.name(type)) {
            case "xbox" -> 0;
            case "playstation" -> 1;
            case "switch" -> 2;
            default -> -1;
        };
        if (family < 0) {
            return -1;
        }
        int button = switch (binding) {
            case SDLGamepad.SDL_GAMEPAD_BUTTON_SOUTH -> 0;
            case SDLGamepad.SDL_GAMEPAD_BUTTON_EAST -> 1;
            case SDLGamepad.SDL_GAMEPAD_BUTTON_WEST -> 2;
            case SDLGamepad.SDL_GAMEPAD_BUTTON_NORTH -> 3;
            case SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_SHOULDER -> 4;
            case SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER -> 5;
            case ControllerBindings.LEFT_TRIGGER -> 6;
            case ControllerBindings.RIGHT_TRIGGER -> 7;
            case SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_STICK -> 8;
            case SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_STICK -> 9;
            case SDLGamepad.SDL_GAMEPAD_BUTTON_START -> 10;
            case SDLGamepad.SDL_GAMEPAD_BUTTON_BACK -> 11;
            default -> -1;
        };
        return button < 0 ? -1 : family * 12 + button;
    }

    public static String glyph(int index) {
        if (index < 0 || index > DPAD) {
            throw new IllegalArgumentException("Invalid controller icon index: " + index);
        }
        return Character.toString(FIRST_GLYPH + index);
    }
}
