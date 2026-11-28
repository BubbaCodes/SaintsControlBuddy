package com.saintscontrolbuddy.input;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputQuirks;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.sdl.SDLKeycode;
import org.lwjgl.sdl.SDLScancode;

final class WorldCreationControls {
    private WorldCreationControls() {}

    static void switchTab(Screen screen, boolean previous) {
        screen.keyPressed(tabShortcut(previous));
        screen.afterKeyboardAction();
    }

    static KeyEvent tabShortcut(boolean previous) {
        int modifiers = InputQuirks.EDIT_SHORTCUT_KEY_MODIFIER;
        if (previous) {
            modifiers |= InputConstants.MOD_SHIFT;
        }
        return new KeyEvent(SDLScancode.SDL_SCANCODE_TAB, SDLKeycode.SDLK_TAB, modifiers);
    }
}
