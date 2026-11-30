package com.saintscontrolbuddy.input;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.lwjgl.sdl.SDLKeycode;
import org.lwjgl.sdl.SDLScancode;

final class XaeroSettingsControls {
    private static final String PREVIOUS = "gui.xaero_previous";
    private static final String NEXT = "gui.xaero_next";

    static boolean isSettings(Screen screen) {
        if (screen == null) {
            return false;
        }
        for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
            if (isSettingsClass(type.getName())) {
                return true;
            }
        }
        return false;
    }

    static boolean isSettingsClass(String name) {
        return name.equals("xaero.common.gui.GuiMinimapSettings")
                || name.equals("xaero.map.gui.GuiWorldMapSettings");
    }

    boolean changePage(Screen screen, int direction) {
        String key = direction < 0 ? PREVIOUS : NEXT;
        for (GuiEventListener child : screen.children()) {
            if (child instanceof Button button && button.active && button.visible
                    && button.getMessage().getContents() instanceof TranslatableContents contents
                    && contents.getKey().equals(key)) {
                button.onPress(selectionKey());
                screen.afterKeyboardAction();
                return true;
            }
        }
        return false;
    }

    void navigate(Screen screen, int direction) {
        List<AbstractWidget> widgets = new ArrayList<>();
        for (GuiEventListener child : screen.children()) {
            if (child instanceof AbstractWidget widget && widget.active && widget.visible) {
                widgets.add(widget);
            }
        }
        if (widgets.isEmpty()) {
            return;
        }
        AbstractWidget current = screen.getFocused() instanceof AbstractWidget widget && widgets.contains(widget)
                ? widget : null;
        if (current instanceof AbstractSliderButton slider && (direction == 3 || direction == 4)) {
            KeyEvent arrow = direction == 3
                    ? new KeyEvent(SDLScancode.SDL_SCANCODE_LEFT, SDLKeycode.SDLK_LEFT, 0)
                    : new KeyEvent(SDLScancode.SDL_SCANCODE_RIGHT, SDLKeycode.SDLK_RIGHT, 0);
            if (!slider.keyPressed(arrow)) {
                slider.keyPressed(selectionKey());
                slider.keyPressed(arrow);
            }
            screen.afterKeyboardAction();
            return;
        }
        AbstractWidget target;
        if (current == null) {
            target = widgets.stream().min(Comparator.comparingInt(AbstractWidget::getY)
                    .thenComparingInt(AbstractWidget::getX)).orElseThrow();
        } else {
            target = nearest(widgets, current, direction);
        }
        if (target != null) {
            screen.setFocused(target);
            screen.afterKeyboardAction();
        }
    }

    private static AbstractWidget nearest(List<AbstractWidget> widgets, AbstractWidget current, int direction) {
        AbstractWidget best = null;
        long bestDistance = Long.MAX_VALUE;
        int x = current.getX() + current.getWidth() / 2;
        int y = current.getY() + current.getHeight() / 2;
        for (AbstractWidget widget : widgets) {
            if (widget == current) {
                continue;
            }
            long dx = (long) widget.getX() + widget.getWidth() / 2 - x;
            long dy = (long) widget.getY() + widget.getHeight() / 2 - y;
            if ((direction == 1 && dy >= 0) || (direction == 2 && dy <= 0)
                    || (direction == 3 && dx >= 0) || (direction == 4 && dx <= 0)) {
                continue;
            }
            long distance = dx * dx + dy * dy;
            if (distance < bestDistance) {
                best = widget;
                bestDistance = distance;
            }
        }
        return best;
    }

    private static KeyEvent selectionKey() {
        return new KeyEvent(SDLScancode.SDL_SCANCODE_RETURN, SDLKeycode.SDLK_RETURN, 0);
    }
}
