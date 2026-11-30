package com.saintscontrolbuddy.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;
import org.lwjgl.sdl.SDLGamepad;

class ControllerInputTest {
    @Test
    void rainbowOutlineVariesAcrossPositionAndMovesContinuously() {
        int red = RainbowBlockOutline.color(0, 0, 0, 0);
        assertEquals(0xFFFF0000, red);
        assertEquals(0xFF00FFFF, RainbowBlockOutline.color(1, 0, 0, 0));
        assertEquals(0xFF00FFFF, RainbowBlockOutline.color(0, 0, 0, 4_000_000_000L));
        assertEquals(red, RainbowBlockOutline.color(0, 0, 0, 8_000_000_000L));
        int beforeWrap = RainbowBlockOutline.color(0, 0, 0, 7_999_999_999L);
        assertEquals(0xFF, beforeWrap >>> 24);
        assertTrue((beforeWrap >>> 16 & 0xFF) >= 254);
        assertTrue((beforeWrap & 0xFF) <= 1);
        assertEquals(beforeWrap, RainbowBlockOutline.color(0, 0, 0, -1));
    }

    @Test
    void defaultsUsePhysicalFacePositionsAcrossControllerFamilies() {
        ControllerBindings bindings = new ControllerBindings();
        assertEquals(SDLGamepad.SDL_GAMEPAD_BUTTON_SOUTH, bindings.get(ControllerAction.JUMP));
        assertEquals(SDLGamepad.SDL_GAMEPAD_BUTTON_EAST, bindings.get(ControllerAction.SNEAK));
        assertEquals(SDLGamepad.SDL_GAMEPAD_BUTTON_NORTH, bindings.get(ControllerAction.INVENTORY));
        assertEquals(ControllerBindings.RIGHT_TRIGGER, bindings.get(ControllerAction.ATTACK));
        assertEquals(ControllerBindings.LEFT_TRIGGER, bindings.get(ControllerAction.USE));
    }

    @Test
    void supportsIndependentRawButtonsAndRejectsInvalidInputs() {
        ControllerBindings bindings = new ControllerBindings();
        int extra = ControllerBindings.RAW_BUTTON_BASE + 20;
        bindings.set(ControllerAction.JUMP, extra);
        assertTrue(bindings.pressed(ControllerAction.JUMP, Set.of(extra)));
        assertFalse(bindings.pressed(ControllerAction.JUMP, Set.of(SDLGamepad.SDL_GAMEPAD_BUTTON_SOUTH)));
        assertThrows(IllegalArgumentException.class, () -> bindings.set(ControllerAction.JUMP, -1));
        assertThrows(IllegalArgumentException.class, () -> bindings.set(ControllerAction.JUMP, 999));
    }

    @Test
    void stickClicksAndCombinationsCanBeAssigned() {
        ControllerBindings bindings = new ControllerBindings();
        bindings.set(ControllerAction.JUMP, SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_STICK);
        assertTrue(bindings.pressed(ControllerAction.JUMP, Set.of(SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_STICK)));
        bindings.set(ControllerAction.JUMP, SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_STICK,
                SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_STICK);
        assertFalse(bindings.pressed(ControllerAction.JUMP, Set.of(SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_STICK)));
        assertTrue(bindings.pressed(ControllerAction.JUMP, Set.of(SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_STICK,
                SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_STICK)));
        assertThrows(IllegalArgumentException.class, () -> bindings.set(ControllerAction.JUMP, 1, 1));
    }

    @Test
    void combinationsSuppressIndividualActionsAndShortTapsAreNotLost() {
        ControllerBindings bindings = new ControllerBindings();
        int shoulder = SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_SHOULDER;
        int stick = SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_STICK;
        bindings.set(ControllerAction.JUMP, stick, shoulder);
        GameplayBindings gameplay = new GameplayBindings();
        assertFalse(gameplay.resolve(bindings, Set.of(shoulder)).contains(ControllerAction.HOTBAR_PREVIOUS));
        Set<ControllerAction> chord = gameplay.resolve(bindings, Set.of(shoulder, stick));
        assertTrue(chord.contains(ControllerAction.JUMP));
        assertFalse(chord.contains(ControllerAction.HOTBAR_PREVIOUS));
        assertFalse(gameplay.resolve(bindings, Set.of(shoulder)).contains(ControllerAction.HOTBAR_PREVIOUS));
        assertFalse(gameplay.resolve(bindings, Set.of()).contains(ControllerAction.HOTBAR_PREVIOUS));
        assertFalse(gameplay.resolve(bindings, Set.of(shoulder)).contains(ControllerAction.HOTBAR_PREVIOUS));
        assertTrue(gameplay.resolve(bindings, Set.of()).contains(ControllerAction.HOTBAR_PREVIOUS));
        assertFalse(gameplay.resolve(bindings, Set.of()).contains(ControllerAction.HOTBAR_PREVIOUS));
    }

    @Test
    void individualActionsAreImmediateUnlessTheyParticipateInAChord() {
        ControllerBindings bindings = new ControllerBindings();
        int shoulder = SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_SHOULDER;
        GameplayBindings gameplay = new GameplayBindings();
        assertTrue(gameplay.resolve(bindings, Set.of(shoulder)).contains(ControllerAction.HOTBAR_PREVIOUS));
        gameplay.clear();
        bindings.set(ControllerAction.JUMP, SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_STICK, shoulder);
        for (int i = 0; i < 4; i++) {
            assertFalse(gameplay.resolve(bindings, Set.of(shoulder)).contains(ControllerAction.HOTBAR_PREVIOUS));
        }
        assertTrue(gameplay.resolve(bindings, Set.of(shoulder)).contains(ControllerAction.HOTBAR_PREVIOUS));
    }

    @Test
    void mapZoomRequiresShoulderAndRepeatsWhileHeld() {
        MapZoomControls zoom = new MapZoomControls();
        assertEquals(0, zoom.update(false, -1));
        assertEquals(1, zoom.update(true, -1));
        for (int i = 0; i < 4; i++) {
            assertEquals(0, zoom.update(true, -1));
        }
        assertEquals(1, zoom.update(true, -1));
        assertEquals(-1, zoom.update(true, 1));
        assertEquals(0, zoom.update(false, 1));
        assertEquals(-1, zoom.update(true, 1));
    }

    @Test
    void deadzoneAndAxisEndpointsAreScaled() {
        assertEquals(0, ControllerMath.axis((short) 6553, 0.2F), 0.0001F);
        assertEquals(1, ControllerMath.axis(Short.MAX_VALUE, 0.2F), 0.0001F);
        assertEquals(-1, ControllerMath.axis(Short.MIN_VALUE, 0.2F), 0.0001F);
        assertEquals(0.5F, ControllerMath.axis((short) 19660, 0.2F), 0.0001F);
    }

    @Test
    void analogMovementCombinesKeyboardAndNormalizesDiagonals() {
        float[] partial = ControllerMath.movement(0, 0, 0.5F, -0.25F);
        assertEquals(-0.5F, partial[0]);
        assertEquals(0.25F, partial[1]);
        float[] diagonal = ControllerMath.movement(0, 1, -1, 0);
        assertEquals(1.0F, Math.sqrt(diagonal[0] * diagonal[0] + diagonal[1] * diagonal[1]), 0.0001F);
        assertEquals(0, ControllerMath.movement(1, 0, 1, 0)[0]);
    }

    @Test
    void movementSensitivityScalesAndClampsStickWithoutChangingDirection() {
        assertEquals(0.5F, ControllerMath.movementAxis(0.5F, 100), 0.0001F);
        assertEquals(0.125F, ControllerMath.movementAxis(0.5F, 25), 0.0001F);
        assertEquals(-1.0F, ControllerMath.movementAxis(-0.75F, 200), 0.0001F);
        assertEquals(0.0F, ControllerMath.movementAxis(0, 200), 0.0001F);
    }

    @Test
    void cursorSensitivityScalesSpeedAndPreservesDefault() {
        assertEquals(6.0, ControllerMath.cursorDistance(0.5F, 100), 0.0001);
        assertEquals(1.5, ControllerMath.cursorDistance(0.5F, 25), 0.0001);
        assertEquals(-12.0, ControllerMath.cursorDistance(-0.5F, 200), 0.0001);
    }

    @Test
    void lookSpeedIsFrameRateIndependentAndFasterAtDefault() {
        double sixtyFrames = 60 * ControllerMath.lookDelta(1, 8, 1.0 / 60);
        double oneHundredFortyFourFrames = 144 * ControllerMath.lookDelta(1, 8, 1.0 / 144);
        assertEquals(sixtyFrames, oneHundredFortyFourFrames, 0.0001);
        assertEquals(144, sixtyFrames * 0.15, 0.0001);
        assertEquals(-sixtyFrames / 2, 60 * ControllerMath.lookDelta(-0.5F, 8, 1.0 / 60), 0.0001);
        assertEquals(sixtyFrames * 2, 60 * ControllerMath.lookDelta(1, 16, 1.0 / 60), 0.0001);
    }

    @Test
    void lookDeltaLimitsLongAndInvalidFrameIntervals() {
        assertEquals(0, ControllerMath.lookDelta(1, 8, -1), 0.0001);
        assertEquals(96, ControllerMath.lookDelta(1, 8, 1), 0.0001);
        assertEquals(0, ControllerMath.lookDelta(0, 8, 0.1), 0.0001);
    }
}
