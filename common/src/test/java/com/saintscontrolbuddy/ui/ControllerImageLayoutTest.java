package com.saintscontrolbuddy.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ControllerImageLayoutTest {
    @Test
    void fitsBetweenButtonsAndStatus() {
        assertEquals(62, ControllerImageLayout.height(320, 240, 1));
        assertEquals(34, ControllerImageLayout.height(320, 230, 3));
        assertEquals(0, ControllerImageLayout.height(320, 175, 1));
        assertEquals(20, ControllerImageLayout.height(60, 240, 0));
    }
}
