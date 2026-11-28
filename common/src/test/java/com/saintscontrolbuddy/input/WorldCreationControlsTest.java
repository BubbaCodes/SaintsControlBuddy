package com.saintscontrolbuddy.input;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.client.input.KeyEvent;
import org.junit.jupiter.api.Test;

class WorldCreationControlsTest {
    @Test
    void shoulderShortcutsUseVanillaTabCyclingInBothDirections() {
        KeyEvent previous = WorldCreationControls.tabShortcut(true);
        KeyEvent next = WorldCreationControls.tabShortcut(false);

        assertTrue(previous.isCycleFocus());
        assertTrue(previous.hasControlDownWithQuirk());
        assertTrue(previous.hasShiftDown());
        assertTrue(next.isCycleFocus());
        assertTrue(next.hasControlDownWithQuirk());
        assertFalse(next.hasShiftDown());
    }
}
