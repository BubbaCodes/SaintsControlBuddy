package com.saintscontrolbuddy.input;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.lwjgl.sdl.SDLGamepad;

class ControllerLabelsTest {
    @Test
    void distinguishesXboxPlayStationAndSwitchFamilies() {
        assertEquals("xbox", ControllerFamily.name(SDLGamepad.SDL_GAMEPAD_TYPE_XBOXONE));
        assertEquals("playstation", ControllerFamily.name(SDLGamepad.SDL_GAMEPAD_TYPE_PS5));
        assertEquals("switch", ControllerFamily.name(SDLGamepad.SDL_GAMEPAD_TYPE_NINTENDO_SWITCH_PRO));
        assertEquals("switch", ControllerFamily.name(SDLGamepad.SDL_GAMEPAD_TYPE_NINTENDO_SWITCH_JOYCON_PAIR));
        assertEquals("generic", ControllerFamily.name(SDLGamepad.SDL_GAMEPAD_TYPE_UNKNOWN));
    }
}
