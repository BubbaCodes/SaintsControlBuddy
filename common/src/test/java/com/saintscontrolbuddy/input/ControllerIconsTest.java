package com.saintscontrolbuddy.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.lwjgl.sdl.SDLGamepad;

class ControllerIconsTest {
    @Test
    void assignsDistinctIconsForAllButtonsInEachKnownFamily() {
        int[] bindings = {
                SDLGamepad.SDL_GAMEPAD_BUTTON_SOUTH, SDLGamepad.SDL_GAMEPAD_BUTTON_EAST,
                SDLGamepad.SDL_GAMEPAD_BUTTON_WEST, SDLGamepad.SDL_GAMEPAD_BUTTON_NORTH,
                SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_SHOULDER, SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER,
                ControllerBindings.LEFT_TRIGGER, ControllerBindings.RIGHT_TRIGGER,
                SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_STICK, SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_STICK,
                SDLGamepad.SDL_GAMEPAD_BUTTON_START, SDLGamepad.SDL_GAMEPAD_BUTTON_BACK
        };
        int[] types = {SDLGamepad.SDL_GAMEPAD_TYPE_XBOXONE, SDLGamepad.SDL_GAMEPAD_TYPE_PS5,
                SDLGamepad.SDL_GAMEPAD_TYPE_NINTENDO_SWITCH_PRO};
        for (int family = 0; family < types.length; family++) {
            for (int button = 0; button < bindings.length; button++) {
                int index = ControllerIcons.index(bindings[button], types[family]);
                assertEquals(family * 12 + button, index);
                assertEquals(0xE000 + index, ControllerIcons.glyph(index).codePointAt(0));
            }
        }
        assertNotEquals(ControllerIcons.index(bindings[0], types[0]), ControllerIcons.index(bindings[0], types[2]));
    }

    @Test
    void usesSharedDpadAndTextFallbackForUnknownButtons() {
        assertEquals(36, ControllerIcons.index(SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_UP, SDLGamepad.SDL_GAMEPAD_TYPE_UNKNOWN));
        assertEquals(39, ControllerIcons.index(SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_RIGHT, SDLGamepad.SDL_GAMEPAD_TYPE_PS5));
        assertEquals(-1, ControllerIcons.index(SDLGamepad.SDL_GAMEPAD_BUTTON_SOUTH, SDLGamepad.SDL_GAMEPAD_TYPE_UNKNOWN));
        assertEquals(-1, ControllerIcons.index(ControllerBindings.RAW_BUTTON_BASE + 3, SDLGamepad.SDL_GAMEPAD_TYPE_PS5));
        assertEquals(0xE02A, ControllerIcons.glyph(ControllerIcons.DPAD).codePointAt(0));
        assertThrows(IllegalArgumentException.class, () -> ControllerIcons.glyph(43));
    }

    @Test
    void dpadGlyphsExistAndIndicateDifferentDirections() throws IOException {
        var resource = getClass().getResourceAsStream("/assets/saintscontrolbuddy/textures/font/controller_icons.png");
        assertNotNull(resource);
        BufferedImage image;
        try (resource) {
            image = ImageIO.read(resource);
        }
        assertEquals(384, image.getWidth());
        assertEquals(128, image.getHeight());
        int y = 3 * 32;
        assertTrue((image.getRGB(16, y + 5) >>> 24) != 0);
        assertEquals(0xFFFFFFFF, image.getRGB(16, y + 7));
        assertNotEquals(image.getRGB(16, y + 7), image.getRGB(32 + 16, y + 7));
        assertTrue((image.getRGB(6 * 32 + 16, y + 16) >>> 24) != 0);
    }
}
