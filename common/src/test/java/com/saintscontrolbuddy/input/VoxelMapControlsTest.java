package com.saintscontrolbuddy.input;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;
import org.lwjgl.sdl.SDLScancode;

class VoxelMapControlsTest {
    private static KeyMapping mapping(String name, int key) {
        return new KeyMapping(name, key, KeyMapping.Category.MOVEMENT);
    }

    @Test
    void pansUsingCurrentMovementBindingsAndReleasesOnDirectionChange() {
        KeyMapping up = mapping("test.up", SDLScancode.SDL_SCANCODE_W);
        KeyMapping down = mapping("test.down", SDLScancode.SDL_SCANCODE_S);
        KeyMapping left = mapping("test.left", SDLScancode.SDL_SCANCODE_A);
        KeyMapping right = mapping("test.right", SDLScancode.SDL_SCANCODE_D);
        up.setKey(InputConstants.Type.KEYBOARD.getOrCreate(SDLScancode.SDL_SCANCODE_I));
        TestScreen screen = new TestScreen();
        VoxelMapControls controls = new VoxelMapControls();

        controls.update(screen, 1, -1, up, down, left, right);
        controls.update(screen, 1, -1, up, down, left, right);
        assertEquals(List.of(SDLScancode.SDL_SCANCODE_I, SDLScancode.SDL_SCANCODE_D), screen.pressed);

        controls.update(screen, -1, 0, up, down, left, right);
        assertEquals(List.of(SDLScancode.SDL_SCANCODE_I, SDLScancode.SDL_SCANCODE_D), screen.released);
        assertEquals(List.of(SDLScancode.SDL_SCANCODE_I, SDLScancode.SDL_SCANCODE_D,
                SDLScancode.SDL_SCANCODE_A), screen.pressed);
        controls.release();
        assertEquals(List.of(SDLScancode.SDL_SCANCODE_I, SDLScancode.SDL_SCANCODE_D,
                SDLScancode.SDL_SCANCODE_A), screen.released);
    }

    @Test
    void changingScreensReleasesOldScreenAndMouseBindingsDoNotGenerateKeys() {
        KeyMapping up = mapping("test.up2", SDLScancode.SDL_SCANCODE_W);
        KeyMapping down = mapping("test.down2", SDLScancode.SDL_SCANCODE_S);
        KeyMapping left = mapping("test.left2", SDLScancode.SDL_SCANCODE_A);
        KeyMapping right = mapping("test.right2", SDLScancode.SDL_SCANCODE_D);
        left.setKey(InputConstants.Type.MOUSE.getOrCreate(1));
        TestScreen first = new TestScreen();
        TestScreen second = new TestScreen();
        VoxelMapControls controls = new VoxelMapControls();

        controls.update(first, -1, -1, up, down, left, right);
        assertEquals(List.of(SDLScancode.SDL_SCANCODE_W), first.pressed);
        controls.update(second, 0, 0, up, down, left, right);
        assertEquals(first.pressed, first.released);
        assertEquals(List.of(), second.pressed);
    }

    private static final class TestScreen extends Screen {
        private final List<Integer> pressed = new ArrayList<>();
        private final List<Integer> released = new ArrayList<>();

        private TestScreen() {
            super(null, null, Component.empty());
        }

        @Override
        public boolean keyPressed(KeyEvent event) {
            pressed.add(event.key());
            return true;
        }

        @Override
        public boolean keyReleased(KeyEvent event) {
            released.add(event.key());
            return true;
        }
    }
}
