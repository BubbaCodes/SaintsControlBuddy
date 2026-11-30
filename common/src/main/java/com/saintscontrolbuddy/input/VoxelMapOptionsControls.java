package com.saintscontrolbuddy.input;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.sdl.SDLKeycode;
import org.lwjgl.sdl.SDLScancode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class VoxelMapOptionsControls {
    private static final Logger LOG = LoggerFactory.getLogger("SaintsControlBuddy");
    private static final String SCREEN = "com.mamiyaotaru.voxelmap.gui.GuiMinimapOptions";
    private static final String CATEGORY = SCREEN + "$CategoryButton";
    private static final String LIST = "com.mamiyaotaru.voxelmap.gui.settings.SettingsListWidget";
    private static final String DIALOG = "com.mamiyaotaru.voxelmap.gui.settings.EntityTypeDialog";
    private AbstractWidget focusedControl;

    static boolean isOptions(Screen screen) {
        return screen != null && screen.getClass().getName().equals(SCREEN);
    }

    boolean available(Screen screen) {
        return screen.children().stream().noneMatch(child -> child.getClass().getName().equals(DIALOG));
    }

    boolean changeCategory(Screen screen, int direction) {
        AbstractSelectionList<?> list = optionList(screen);
        if (list == null || editingKey(list)) {
            return true;
        }
        List<Button> categories = new ArrayList<>();
        for (GuiEventListener child : screen.children()) {
            if (child instanceof Button button && child.getClass().getName().equals(CATEGORY)) {
                categories.add(button);
            }
        }
        clearFocus();
        if (selectCategory(categories, direction)) {
            screen.afterKeyboardAction();
        }
        return true;
    }

    static boolean selectCategory(List<Button> categories, int direction) {
        int selected = -1;
        for (int i = 0; i < categories.size(); i++) {
            if (!categories.get(i).active) {
                selected = i;
                break;
            }
        }
        if (selected < 0 || categories.size() < 2) {
            LOG.warn("Cannot navigate VoxelMap categories: the selected category was not found");
            return false;
        }
        int next = SlotNavigator.cyclicIndex(selected, categories.size(), direction);
        categories.get(next).onPress(selectionKey());
        return true;
    }

    boolean navigate(Screen screen, int direction) {
        AbstractSelectionList<?> list = optionList(screen);
        if (list == null || editingKey(list)) {
            return true;
        }
        return navigate(screen, list, direction);
    }

    boolean navigate(Screen screen, AbstractSelectionList<?> list, int direction) {
        List<Control> controls = controls(list);
        int current = indexOfFocused(screen, list, controls);
        if (direction == 3 || direction == 4) {
            if (current >= 0 && controls.get(current).widget() instanceof AbstractSliderButton slider) {
                KeyEvent arrow = direction == 3
                        ? new KeyEvent(SDLScancode.SDL_SCANCODE_LEFT, SDLKeycode.SDLK_LEFT, 0)
                        : new KeyEvent(SDLScancode.SDL_SCANCODE_RIGHT, SDLKeycode.SDLK_RIGHT, 0);
                if (!slider.keyPressed(arrow)) {
                    slider.keyPressed(selectionKey());
                    slider.keyPressed(arrow);
                }
                screen.afterKeyboardAction();
            } else if (current >= 0) {
                int next = current + (direction == 3 ? -1 : 1);
                if (next >= 0 && next < controls.size()
                        && controls.get(next).entry() == controls.get(current).entry()) {
                    focus(screen, list, controls.get(next));
                }
            }
            return true;
        }
        int next = nextRow(controls, current, direction == 1 ? -1 : 1);
        if (next >= 0) {
            focus(screen, list, controls.get(next));
        }
        return true;
    }

    boolean activate(Screen screen) {
        AbstractSelectionList<?> list = optionList(screen);
        if (list == null || editingKey(list)) {
            return true;
        }
        return activate(screen, list);
    }

    boolean activate(Screen screen, AbstractSelectionList<?> list) {
        List<Control> controls = controls(list);
        int current = indexOfFocused(screen, list, controls);
        if (current < 0) {
            return false;
        }
        controls.get(current).widget().keyPressed(selectionKey());
        screen.afterKeyboardAction();
        return true;
    }

    private AbstractSelectionList<?> optionList(Screen screen) {
        for (GuiEventListener child : screen.children()) {
            if (child instanceof AbstractSelectionList<?> list && child.getClass().getName().equals(LIST)) {
                return list;
            }
        }
        LOG.warn("Cannot navigate VoxelMap options: the settings list was not found");
        return null;
    }

    private boolean editingKey(AbstractSelectionList<?> list) {
        try {
            return (boolean) list.getClass().getMethod("isEditingKey").invoke(list);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException exception) {
            LOG.error("Cannot determine whether VoxelMap is waiting for a key binding", exception);
            return true;
        }
    }

    private static List<Control> controls(AbstractSelectionList<?> list) {
        List<Control> controls = new ArrayList<>();
        for (Object entry : list.children()) {
            if (!(entry instanceof LayoutElement layout) || !(entry instanceof GuiEventListener listener)) {
                continue;
            }
            layout.visitWidgets(widget -> {
                if (widget.active && widget.visible) {
                    controls.add(new Control(listener, layout, widget));
                }
            });
        }
        return controls;
    }

    private int indexOfFocused(Screen screen, AbstractSelectionList<?> list, List<Control> controls) {
        if (screen.getFocused() != list) {
            return -1;
        }
        for (int i = 0; i < controls.size(); i++) {
            if (controls.get(i).entry() == list.getFocused() && controls.get(i).widget().isFocused()) {
                return i;
            }
        }
        return -1;
    }

    private static int nextRow(List<Control> controls, int current, int direction) {
        if (controls.isEmpty()) {
            return -1;
        }
        if (current < 0) {
            return direction > 0 ? 0 : controls.size() - 1;
        }
        for (int i = current + direction; i >= 0 && i < controls.size(); i += direction) {
            if (controls.get(i).entry() != controls.get(current).entry()) {
                return i;
            }
        }
        return current;
    }

    private void focus(Screen screen, AbstractSelectionList<?> list, Control control) {
        clearFocus();
        screen.setFocused(list);
        list.setFocused(control.entry());
        control.widget().setFocused(true);
        focusedControl = control.widget();
        int top = control.layout().getY() - list.getY() - 2;
        int bottom = control.layout().getY() + control.layout().getHeight() - list.getBottom() + 2;
        if (top < 0) {
            list.setScrollAmount(list.scrollAmount() + top);
        } else if (bottom > 0) {
            list.setScrollAmount(list.scrollAmount() + bottom);
        }
        screen.afterKeyboardAction();
    }

    private void clearFocus() {
        if (focusedControl != null) {
            focusedControl.setFocused(false);
        }
        focusedControl = null;
    }

    private static KeyEvent selectionKey() {
        return new KeyEvent(SDLScancode.SDL_SCANCODE_RETURN, SDLKeycode.SDLK_RETURN, 0);
    }

    private record Control(GuiEventListener entry, LayoutElement layout, AbstractWidget widget) {}
}
