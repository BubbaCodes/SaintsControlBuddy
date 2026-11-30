package com.saintscontrolbuddy.input;

import org.lwjgl.sdl.SDLGamepad;

public enum ControllerAction {
    JUMP("key.jump", SDLGamepad.SDL_GAMEPAD_BUTTON_SOUTH),
    SNEAK("key.sneak", SDLGamepad.SDL_GAMEPAD_BUTTON_EAST),
    INVENTORY("key.inventory", SDLGamepad.SDL_GAMEPAD_BUTTON_NORTH),
    DROP("key.drop", SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_DOWN),
    SPRINT("key.sprint", SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_STICK),
    PERSPECTIVE("key.togglePerspective", SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_UP),
    CHAT("key.chat", SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_RIGHT),
    ATTACK("key.attack", 100),
    USE("key.use", 101),
    HOTBAR_PREVIOUS(null, SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_SHOULDER),
    HOTBAR_NEXT(null, SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER),
    PAUSE(null, SDLGamepad.SDL_GAMEPAD_BUTTON_START),
    VOXELMAP("key.minimap.voxelmapMenu", SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_LEFT),
    XAEROMAP("gui.xaero_open_map", SDLGamepad.SDL_GAMEPAD_BUTTON_BACK);

    public final String keyName;
    public final int defaultBinding;

    ControllerAction(String keyName, int defaultBinding) {
        this.keyName = keyName;
        this.defaultBinding = defaultBinding;
    }
}
