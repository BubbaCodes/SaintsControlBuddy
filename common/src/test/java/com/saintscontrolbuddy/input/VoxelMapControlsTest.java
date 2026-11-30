package com.saintscontrolbuddy.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.narration.NarrationElementOutput;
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

    @Test
    void categoryButtonsCycleFromTheSelectedCategory() {
        List<Integer> selected = new ArrayList<>();
        Button first = button(() -> selected.add(0));
        Button second = button(() -> selected.add(1));
        Button third = button(() -> selected.add(2));
        first.active = false;
        List<Button> categories = List.of(first, second, third);

        assertTrue(VoxelMapOptionsControls.selectCategory(categories, -1));
        assertEquals(List.of(2), selected);
        assertTrue(VoxelMapOptionsControls.selectCategory(categories, 1));
        assertEquals(List.of(2, 1), selected);
        first.active = true;
        assertFalse(VoxelMapOptionsControls.selectCategory(categories, 1));
    }

    @Test
    void settingsNavigationSkipsHeadersAndDisabledControlsAndScrolls() {
        AtomicInteger activations = new AtomicInteger();
        Button first = button(activations::incrementAndGet);
        Button disabled = button(() -> {});
        disabled.active = false;
        Button last = button(activations::incrementAndGet);
        TestOptionsList list = new TestOptionsList();
        list.row();
        list.row(first);
        list.row(disabled);
        list.row(last);
        TestScreen screen = new TestScreen();
        VoxelMapOptionsControls controls = new VoxelMapOptionsControls();

        controls.navigate(screen, list, 2);
        assertTrue(first.isFocused());
        assertTrue(controls.activate(screen, list));
        assertEquals(1, activations.get());
        controls.navigate(screen, list, 2);
        assertFalse(first.isFocused());
        assertTrue(last.isFocused());
        assertTrue(list.scrollAmount() > 0);
        assertTrue(controls.activate(screen, list));
        assertEquals(2, activations.get());
        controls.navigate(screen, list, 1);
        assertTrue(first.isFocused());
    }

    @Test
    void settingsNavigationMovesBetweenControlsInOneRow() {
        AtomicInteger selected = new AtomicInteger();
        Button left = button(() -> selected.set(1));
        Button right = button(() -> selected.set(2));
        TestOptionsList list = new TestOptionsList();
        list.row(left, right);
        TestScreen screen = new TestScreen();
        VoxelMapOptionsControls controls = new VoxelMapOptionsControls();

        controls.navigate(screen, list, 2);
        controls.navigate(screen, list, 4);
        assertTrue(right.isFocused());
        assertFalse(left.isFocused());
        controls.activate(screen, list);
        assertEquals(2, selected.get());
        controls.navigate(screen, list, 3);
        assertTrue(left.isFocused());
        assertSame(list, screen.getFocused());
    }

    @Test
    void settingsSliderAdjustsWithDirectionalInput() {
        TestSlider slider = new TestSlider();
        TestOptionsList list = new TestOptionsList();
        list.row(slider);
        TestScreen screen = new TestScreen();
        VoxelMapOptionsControls controls = new VoxelMapOptionsControls();

        controls.navigate(screen, list, 2);
        controls.navigate(screen, list, 4);
        assertTrue(slider.value() > 0.5);
        controls.navigate(screen, list, 3);
        assertEquals(0.5, slider.value(), 0.0001);
    }

    private static Button button(Runnable action) {
        return new TestButton(action);
    }

    private static final class TestButton extends Button.Plain {
        private TestButton(Runnable action) {
            super(0, 0, 100, 20, Component.literal("Test"), ignored -> action.run(), DEFAULT_NARRATION);
        }

        @Override
        public boolean keyPressed(KeyEvent event) {
            if (active && visible && event.isSelection()) {
                onPress(event);
                return true;
            }
            return false;
        }
    }

    private static final class TestSlider extends AbstractSliderButton {
        private boolean focused;

        private TestSlider() {
            super(0, 0, 100, 20, Component.literal("Test"), 0.5);
        }

        private double value() {
            return value;
        }

        @Override
        public void setFocused(boolean value) {
            focused = value;
            if (!value) {
                canChangeValue = false;
            }
        }

        @Override
        public boolean isFocused() {
            return focused;
        }

        @Override
        protected void updateMessage() {
        }

        @Override
        protected void applyValue() {
        }
    }

    private static final class TestOptionsList extends AbstractSelectionList<TestOptionsList.Row> {
        private TestOptionsList() {
            super(null, 200, 60, 10, 28);
        }

        private void row(AbstractWidget... widgets) {
            addEntry(new Row(List.of(widgets)), 28);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
        }

        @Override
        public void setSelected(Row row) {
        }

        private static final class Row extends AbstractSelectionList.Entry<Row> {
            private final List<AbstractWidget> widgets;

            private Row(List<AbstractWidget> widgets) {
                this.widgets = widgets;
            }

            @Override
            public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                       boolean hovered, float delta) {
            }

            @Override
            public void visitWidgets(Consumer<AbstractWidget> consumer) {
                widgets.forEach(consumer);
            }
        }
    }

    private static final class TestScreen extends Screen {
        private final List<Integer> pressed = new ArrayList<>();
        private final List<Integer> released = new ArrayList<>();

        private TestScreen() {
            super(null, null, Component.empty());
        }

        @Override
        public void afterKeyboardAction() {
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
