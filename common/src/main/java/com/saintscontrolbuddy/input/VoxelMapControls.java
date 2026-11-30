package com.saintscontrolbuddy.input;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class VoxelMapControls {
    private static final Logger LOG = LoggerFactory.getLogger("SaintsControlBuddy");
    private static final String WORLD_MAP = "com.mamiyaotaru.voxelmap.persistent.GuiPersistentMap";
    private static final String XAERO_MAP = "xaero.map.gui.GuiMap";
    private final KeyEvent[] held = new KeyEvent[4];
    private final boolean[] invalidHeld = new boolean[4];
    private Screen screen;

    static boolean isWorldMap(Screen screen) {
        return screen != null && screen.getClass().getName().equals(WORLD_MAP);
    }

    static boolean isXaeroMap(Screen screen) {
        return screen != null && screen.getClass().getName().equals(XAERO_MAP);
    }

    void update(Screen current, float x, float y, KeyMapping up, KeyMapping down,
                KeyMapping left, KeyMapping right) {
        if (screen != current) {
            release();
            screen = current;
        }
        updateDirection(0, y < -0.5F, up);
        updateDirection(1, y > 0.5F, down);
        updateDirection(2, x < -0.5F, left);
        updateDirection(3, x > 0.5F, right);
    }

    private void updateDirection(int index, boolean pressed, KeyMapping mapping) {
        if (!pressed) {
            invalidHeld[index] = false;
            if (held[index] != null) {
                screen.keyReleased(held[index]);
                held[index] = null;
            }
        } else if (held[index] == null && !invalidHeld[index]) {
            InputConstants.Key key = InputConstants.getKey(mapping.saveString());
            if (mapping.isUnbound() || key.getType() != InputConstants.Type.KEYBOARD) {
                LOG.warn("Cannot pan VoxelMap: {} is not bound to a keyboard key", mapping.getName());
                invalidHeld[index] = true;
                return;
            }
            held[index] = new KeyEvent(key.getValue(), 0, 0);
            screen.keyPressed(held[index]);
        }
    }

    void release() {
        if (screen != null) {
            for (int i = 0; i < held.length; i++) {
                if (held[i] != null) {
                    screen.keyReleased(held[i]);
                    held[i] = null;
                }
                invalidHeld[i] = false;
            }
        }
        screen = null;
    }
}
