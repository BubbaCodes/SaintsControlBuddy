package com.saintscontrolbuddy.input;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

class ControllerActivityTest {
    @Test
    void detectsNewButtonsAndStickMovement() {
        assertTrue(ControllerActivity.detected(Set.of(1), Set.of(), 0, 0, 0, 0));
        assertTrue(ControllerActivity.detected(Set.of(), Set.of(), 0, 0, 0.1F, 0));
        assertTrue(ControllerActivity.detected(Set.of(), Set.of(), 0, -0.5F, 0, 0));
    }

    @Test
    void ignoresHeldButtonsReleasesAndNeutralSticks() {
        assertFalse(ControllerActivity.detected(Set.of(1), Set.of(1), 0, 0, 0, 0));
        assertFalse(ControllerActivity.detected(Set.of(), Set.of(1), 0, 0, 0, 0));
        assertFalse(ControllerActivity.detected(Set.of(), Set.of(), 0, 0, 0, 0));
    }

    @Test
    void physicalHandoffRequiresNewControllerActivity() {
        float[] baseline = {0.6F, 0, 0, 0};
        assertFalse(ControllerActivity.detectedAfterHandoff(Set.of(1), Set.of(1), baseline.clone(), baseline));
        assertFalse(ControllerActivity.detectedAfterHandoff(Set.of(), Set.of(), new float[] {0, 0, 0, 0}, baseline));
        assertFalse(ControllerActivity.detectedAfterHandoff(Set.of(), Set.of(), new float[] {0.65F, 0, 0, 0}, baseline));
        assertTrue(ControllerActivity.detectedAfterHandoff(Set.of(2), Set.of(), baseline.clone(), baseline));
        assertTrue(ControllerActivity.detectedAfterHandoff(Set.of(), Set.of(), new float[] {0.85F, 0, 0, 0}, baseline));
        assertTrue(ControllerActivity.detectedAfterHandoff(Set.of(), Set.of(), new float[] {0.6F, 0, 0, 0}, new float[4]));
    }
}
