package com.saintscontrolbuddy.input;

import org.lwjgl.sdl.SDLGamepad;

public final class ControllerFamily {
    private ControllerFamily() {
    }

    public static String name(int type) {
        return switch (type) {
            case SDLGamepad.SDL_GAMEPAD_TYPE_PS3, SDLGamepad.SDL_GAMEPAD_TYPE_PS4,
                    SDLGamepad.SDL_GAMEPAD_TYPE_PS5 -> "playstation";
            case SDLGamepad.SDL_GAMEPAD_TYPE_NINTENDO_SWITCH_PRO,
                    SDLGamepad.SDL_GAMEPAD_TYPE_NINTENDO_SWITCH_JOYCON_LEFT,
                    SDLGamepad.SDL_GAMEPAD_TYPE_NINTENDO_SWITCH_JOYCON_RIGHT,
                    SDLGamepad.SDL_GAMEPAD_TYPE_NINTENDO_SWITCH_JOYCON_PAIR -> "switch";
            case SDLGamepad.SDL_GAMEPAD_TYPE_XBOX360, SDLGamepad.SDL_GAMEPAD_TYPE_XBOXONE -> "xbox";
            default -> "generic";
        };
    }
}
