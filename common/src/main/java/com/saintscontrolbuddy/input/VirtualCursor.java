package com.saintscontrolbuddy.input;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.saintscontrolbuddy.mixin.ContainerScreenAccessor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.world.inventory.Slot;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDLMouse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class VirtualCursor {
    private static final Logger LOG = LoggerFactory.getLogger("SaintsControlBuddy");
    private Screen screen;
    private boolean active;
    private boolean controllerMode;
    private boolean restoreSystemCursor;
    private boolean syntheticMove;
    private int heldButton;
    private long lastClickTime;
    private int lastClickButton;
    private Screen lastClickScreen;

    public boolean visible(Screen current) {
        return active && screen == current;
    }

    public boolean syntheticMove() {
        return syntheticMove;
    }

    public boolean holdingButton() {
        return heldButton != 0;
    }

    public void controllerInput() {
        controllerMode = true;
    }

    public void synchronize(Minecraft client, Screen current) {
        if (current == null || client.mouseHandler.isMouseGrabbed()) {
            restoreSystemCursor = false;
        } else if (controllerMode && SDLMouse.SDL_CursorVisible()) {
            if (SDLMouse.SDL_HideCursor()) {
                restoreSystemCursor = true;
            } else {
                LOG.error("Could not hide the mouse cursor: {}", SDLError.SDL_GetError());
            }
        }
    }

    public void activate(Minecraft client, Screen current) {
        if (screen != current) {
            resetVirtual(client);
            screen = current;
        }
        if (!active) {
            controllerInput();
            synchronize(client, current);
            active = true;
        }
    }

    public void move(Minecraft client, Screen current, float x, float y, int sensitivityPercent) {
        if (x == 0 && y == 0) {
            return;
        }

        activate(client, current);
        Window window = client.getWindow();
        double scaleX = (double) window.getScreenWidth() / window.getGuiScaledWidth();
        double scaleY = (double) window.getScreenHeight() / window.getGuiScaledHeight();
        moveTo(client, current, client.mouseHandler.xpos() + ControllerMath.cursorDistance(x, sensitivityPercent) * scaleX,
                client.mouseHandler.ypos() + ControllerMath.cursorDistance(y, sensitivityPercent) * scaleY);
    }

    public void center(Minecraft client, Screen current) {
        activate(client, current);
        Window window = client.getWindow();
        moveTo(client, current, window.getScreenWidth() / 2.0, window.getScreenHeight() / 2.0);
    }

    public void snap(Minecraft client, AbstractContainerScreen<?> current, int dx, int dy) {
        ContainerScreenAccessor position = (ContainerScreenAccessor) current;
        List<SlotNavigator.Point> points = new ArrayList<>();
        for (Slot slot : current.getMenu().slots) {
            int x = position.saintscontrolbuddy$leftPos() + slot.x + 8;
            int y = position.saintscontrolbuddy$topPos() + slot.y + 8;
            if (slot.isActive() && x >= 0 && x < current.width && y >= 0 && y < current.height) {
                points.add(new SlotNavigator.Point(x, y));
            }
        }
        snapToPoints(client, current, points, dx, dy);
    }

    public void snapToPoints(Minecraft client, Screen current, List<SlotNavigator.Point> points, int dx, int dy) {
        Window window = client.getWindow();
        double x = client.mouseHandler.getScaledXPos(window);
        double y = client.mouseHandler.getScaledYPos(window);
        SlotNavigator.Point point = SlotNavigator.next(points, x, y, dx, dy);
        if (point != null) {
            activate(client, current);
            moveTo(client, current, (double) point.x() * window.getScreenWidth() / window.getGuiScaledWidth(),
                    (double) point.y() * window.getScreenHeight() / window.getGuiScaledHeight());
        }
    }

    private void moveTo(Minecraft client, Screen current, double x, double y) {
        Window window = client.getWindow();
        x = Math.max(0, Math.min(window.getScreenWidth() - 1, x));
        y = Math.max(0, Math.min(window.getScreenHeight() - 1, y));
        double oldX = client.mouseHandler.getScaledXPos(window);
        double oldY = client.mouseHandler.getScaledYPos(window);
        syntheticMove = true;
        try {
            client.mouseHandler.onMove(window.handle(), x, y, 0, 0);
        } finally {
            syntheticMove = false;
        }
        if (heldButton != 0) {
            MouseButtonEvent event = event(client, heldButton, 0);
            current.mouseDragged(event, event.x() - oldX, event.y() - oldY);
        }
    }

    public void press(Minecraft client, Screen current, int button, boolean quickMove) {
        if (heldButton != 0) {
            return;
        }
        activate(client, current);
        int modifiers = quickMove ? InputConstants.MOD_SHIFT : 0;
        MouseButtonEvent event = event(client, button, modifiers);
        long now = System.nanoTime();
        boolean doubleClick = !quickMove && current == lastClickScreen && lastClickButton == button
                && now - lastClickTime < 250_000_000L;
        current.afterMouseAction();
        current.mouseClicked(event, doubleClick);
        if (client.gui.screen() != current) {
            resetVirtual(client);
            return;
        }
        if (quickMove) {
            current.mouseReleased(event);
            lastClickScreen = null;
        } else {
            heldButton = button;
            lastClickButton = button;
            lastClickScreen = current;
            lastClickTime = now;
        }
    }

    public void release(Minecraft client, Screen current, int button) {
        if (heldButton == button && screen == current) {
            heldButton = 0;
            current.mouseReleased(event(client, button, 0));
        }
    }

    public void deactivate(Minecraft client) {
        resetVirtual(client);
        boolean shouldRestore = restoreSystemCursor || controllerMode;
        controllerMode = false;
        if (shouldRestore && client.gui.screen() != null && !client.mouseHandler.isMouseGrabbed()) {
            if (SDLMouse.SDL_CursorVisible() || SDLMouse.SDL_ShowCursor()) {
                restoreSystemCursor = false;
            } else {
                LOG.error("Could not restore the mouse cursor: {}", SDLError.SDL_GetError());
            }
        } else {
            restoreSystemCursor = false;
        }
    }

    public void resetVirtual(Minecraft client) {
        if (heldButton != 0 && screen != null && client.gui.screen() == screen) {
            int button = heldButton;
            heldButton = 0;
            screen.mouseReleased(event(client, button, 0));
        }
        heldButton = 0;
        active = false;
        screen = null;
        lastClickScreen = null;
    }

    private MouseButtonEvent event(Minecraft client, int button, int modifiers) {
        Window window = client.getWindow();
        return new MouseButtonEvent(client.mouseHandler.getScaledXPos(window),
                client.mouseHandler.getScaledYPos(window), new MouseButtonInfo(button, modifiers));
    }
}
