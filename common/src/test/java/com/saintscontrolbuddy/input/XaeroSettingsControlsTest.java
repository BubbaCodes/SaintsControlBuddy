package com.saintscontrolbuddy.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

class XaeroSettingsControlsTest {
    @Test
    void recognizesBothXaeroSettingsScreensOnly() {
        assertTrue(XaeroSettingsControls.isSettingsClass("xaero.common.gui.GuiMinimapSettings"));
        assertTrue(XaeroSettingsControls.isSettingsClass("xaero.map.gui.GuiWorldMapSettings"));
        assertFalse(XaeroSettingsControls.isSettingsClass("xaero.map.gui.GuiMap"));
    }

    @Test
    void navigatesGridAndSkipsUnavailableControls() {
        TestScreen screen = new TestScreen();
        Button topLeft = screen.add(button(0, 0, Component.literal("Top left"), () -> {}));
        Button topRight = screen.add(button(210, 0, Component.literal("Top right"), () -> {}));
        Button disabled = screen.add(button(0, 24, Component.literal("Disabled"), () -> {}));
        disabled.active = false;
        Button bottomLeft = screen.add(button(0, 48, Component.literal("Bottom left"), () -> {}));
        XaeroSettingsControls controls = new XaeroSettingsControls();

        controls.navigate(screen, 2);
        assertSame(topLeft, screen.getFocused());
        controls.navigate(screen, 4);
        assertSame(topRight, screen.getFocused());
        controls.navigate(screen, 3);
        assertSame(topLeft, screen.getFocused());
        controls.navigate(screen, 2);
        assertSame(bottomLeft, screen.getFocused());
        controls.navigate(screen, 1);
        assertSame(topLeft, screen.getFocused());
    }

    @Test
    void shouldersActivateOnlyAvailablePageButtons() {
        TestScreen screen = new TestScreen();
        AtomicInteger page = new AtomicInteger();
        Button previous = screen.add(button(0, 100, Component.translatable("gui.xaero_previous"),
                () -> page.decrementAndGet()));
        screen.add(button(210, 100, Component.translatable("gui.xaero_next"),
                () -> page.incrementAndGet()));
        previous.active = false;
        XaeroSettingsControls controls = new XaeroSettingsControls();

        assertFalse(controls.changePage(screen, -1));
        assertTrue(controls.changePage(screen, 1));
        assertEquals(1, page.get());
        previous.active = true;
        assertTrue(controls.changePage(screen, -1));
        assertEquals(0, page.get());
    }

    @Test
    void shoulderRoutingReachesXaeroWhenVoxelSettingsAreNotOpen() {
        TestScreen screen = new TestScreen();
        AtomicInteger page = new AtomicInteger();
        screen.add(button(0, 100, Component.translatable("gui.xaero_previous"),
                () -> page.decrementAndGet()));
        screen.add(button(210, 100, Component.translatable("gui.xaero_next"),
                () -> page.incrementAndGet()));
        VoxelMapOptionsControls voxel = new VoxelMapOptionsControls();
        XaeroSettingsControls xaero = new XaeroSettingsControls();

        ControllerService.handleMapSettingsShoulder(screen, false, 1, voxel, xaero);
        assertEquals(1, page.get());
        ControllerService.handleMapSettingsShoulder(screen, false, -1, voxel, xaero);
        assertEquals(0, page.get());
    }

    @Test
    void adjustsFocusedSliderWithoutMovingFocus() {
        TestScreen screen = new TestScreen();
        TestSlider slider = screen.add(new TestSlider());
        screen.add(button(210, 0, Component.literal("Other"), () -> {}));
        XaeroSettingsControls controls = new XaeroSettingsControls();

        controls.navigate(screen, 2);
        controls.navigate(screen, 4);
        assertSame(slider, screen.getFocused());
        assertTrue(slider.value() > 0.5);
        controls.navigate(screen, 3);
        assertEquals(0.5, slider.value(), 0.0001);
    }

    private static Button button(int x, int y, Component label, Runnable action) {
        return Button.builder(label, ignored -> action.run()).bounds(x, y, 100, 20).build();
    }

    private static final class TestScreen extends Screen {
        private TestScreen() {
            super(null, null, Component.empty());
        }

        private <T extends AbstractWidget> T add(T widget) {
            return addRenderableWidget(widget);
        }

        @Override
        public void afterKeyboardAction() {
        }
    }

    private static final class TestSlider extends AbstractSliderButton {
        private boolean focused;

        private TestSlider() {
            super(0, 0, 100, 20, Component.literal("Slider"), 0.5);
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
}
