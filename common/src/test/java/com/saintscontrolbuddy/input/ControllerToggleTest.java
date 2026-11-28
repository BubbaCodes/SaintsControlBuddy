package com.saintscontrolbuddy.input;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ControllerToggleTest {
    @Test
    void holdFollowsTheButtonAndClearsPreviousToggle() {
        ControllerToggle state = new ControllerToggle();
        assertTrue(state.update(true, true, true));
        assertTrue(state.update(true, false, false));
        assertFalse(state.update(false, false, false));
        assertFalse(state.update(false, false, true));
    }

    @Test
    void toggleChangesOncePerPressAndSurvivesRelease() {
        ControllerToggle state = new ControllerToggle();
        assertTrue(state.update(true, true, true));
        assertTrue(state.update(true, false, true));
        assertTrue(state.update(false, false, true));
        assertFalse(state.update(true, true, true));
        assertFalse(state.update(false, false, true));
    }

    @Test
    void resetClearsLatchedState() {
        ControllerToggle state = new ControllerToggle();
        assertTrue(state.update(true, true, true));
        state.reset();
        assertFalse(state.update(false, false, true));
    }

    @Test
    void attackAndUseActivateOnlyOnTheToggleOnPress() {
        ControllerToggle attack = new ControllerToggle();
        ControllerToggle use = new ControllerToggle();
        boolean attackOn = attack.update(true, true, true);
        assertTrue(attackOn);
        assertTrue(ControllerToggle.shouldClick(true, attackOn));
        assertTrue(attack.update(false, false, true));
        assertFalse(ControllerToggle.shouldClick(false, true));
        boolean attackOff = attack.update(true, true, true);
        assertFalse(attackOff);
        assertFalse(ControllerToggle.shouldClick(true, attackOff));
        assertFalse(use.update(false, false, true));
        assertTrue(use.update(true, true, false));
        assertTrue(ControllerToggle.shouldClick(true, true));
        assertFalse(use.update(false, false, false));
    }

    @Test
    void holdKeepsAttackAndUseActiveAcrossTicksAndStopsOnRelease() {
        ControllerToggle attack = new ControllerToggle();
        ControllerToggle use = new ControllerToggle();
        for (int tick = 0; tick < 10; tick++) {
            boolean justPressed = tick == 0;
            boolean attackActive = attack.update(true, justPressed, false);
            boolean useActive = use.update(true, justPressed, false);
            assertTrue(attackActive);
            assertTrue(useActive);
            if (justPressed) {
                assertTrue(ControllerToggle.shouldClick(true, attackActive));
                assertTrue(ControllerToggle.shouldClick(true, useActive));
            } else {
                assertFalse(ControllerToggle.shouldClick(false, attackActive));
                assertFalse(ControllerToggle.shouldClick(false, useActive));
            }
        }
        assertFalse(attack.update(false, false, false));
        assertFalse(use.update(false, false, false));
    }
}
