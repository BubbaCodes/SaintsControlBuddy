package com.saintscontrolbuddy.input;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.IntBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.input.KeyEvent;
import com.saintscontrolbuddy.ui.ControllerScreen;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDLGamepad;
import org.lwjgl.sdl.SDLInit;
import org.lwjgl.sdl.SDLJoystick;
import org.lwjgl.sdl.SDLKeycode;
import org.lwjgl.sdl.SDLScancode;
import org.lwjgl.sdl.SDLStdinc;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ControllerService {
    public record Device(int id, String name, int type) {}

    private static final Logger LOG = LoggerFactory.getLogger("SaintsControlBuddy");
    private static ControllerService instance;
    private final Minecraft client;
    private final VirtualCursor cursor = new VirtualCursor();
    private final VoxelMapControls voxelMap = new VoxelMapControls();
    private final VoxelMapOptionsControls voxelOptions = new VoxelMapOptionsControls();
    private final XaeroSettingsControls xaeroSettingsControls = new XaeroSettingsControls();
    private final ControllerBindings bindings = new ControllerBindings();
    private final GameplayBindings gameplayBindings = new GameplayBindings();
    private final MapZoomControls mapZoom = new MapZoomControls();
    private final ControllerToggle sneakToggle = new ControllerToggle();
    private final ControllerToggle sprintToggle = new ControllerToggle();
    private final ControllerToggle attackToggle = new ControllerToggle();
    private final ControllerToggle useToggle = new ControllerToggle();
    private final Map<ControllerAction, Boolean> down = new EnumMap<>(ControllerAction.class);
    private final Set<ControllerAction> clicks = new HashSet<>();
    private Set<Integer> previousInputs = Set.of();
    private Set<Integer> inputs = Set.of();
    private Set<ControllerAction> previousGameplay = Set.of();
    private final Path configPath;
    private boolean initialized;
    private long gamepad;
    private int selectedId = -1;
    private boolean autoSelect = true;
    private String error = "";
    private float deadzone = 0.2F;
    private float sensitivity = 8.0F;
    private int movementSensitivity = 100;
    private int cursorSensitivity = 100;
    private boolean invertY;
    private boolean rainbowBlockOutline;
    private float moveX;
    private float moveY;
    private boolean enabled = true;
    private boolean configWritable = true;
    private boolean openingKeyboardControls;
    private long lastLookFrameNanos;
    private boolean lookingLastFrame;
    private boolean physicalInputMode;
    private float[] handoffAxes = new float[4];
    private int navigationDirection;
    private int navigationTicks;
    private boolean xaeroPanning;
    private Screen currentMap;

    private ControllerService(Minecraft client) {
        this.client = client;
        configPath = client.gameDirectory.toPath().resolve("config").resolve("saintscontrolbuddy.properties");
        load();
        initialized = SDLInit.SDL_InitSubSystem(SDLInit.SDL_INIT_GAMEPAD);
        if (!initialized) {
            fail("Could not initialize controller input: " + SDLError.SDL_GetError());
        }
    }

    public static ControllerService get(Minecraft client) {
        if (instance == null) {
            instance = new ControllerService(client);
        }
        return instance;
    }

    public static ControllerService current() {
        return instance;
    }

    public void physicalMouseInput(long window) {
        if (window == client.getWindow().handle() && !cursor.syntheticMove()) {
            physicalInput();
        }
    }

    public void physicalKeyboardInput(long window) {
        if (window == client.getWindow().handle() && client.isWindowActive()) {
            physicalInput();
        }
    }

    private void physicalInput() {
        voxelMap.release();
        xaeroPanning = false;
        mapZoom.reset();
        if (initialized && enabled && gamepad != 0 && SDLGamepad.SDL_GamepadConnected(gamepad)) {
            handoffAxes = stickAxes();
            physicalInputMode = true;
        }
        cursor.deactivate(client);
    }

    private float[] stickAxes() {
        return new float[] {axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX), axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY),
                axis(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTX), axis(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTY)};
    }

    public boolean virtualCursorVisible(Screen screen) {
        return cursor.visible(screen);
    }

    public List<Device> devices() {
        List<Device> devices = new ArrayList<>();
        if (!initialized) {
            return devices;
        }
        IntBuffer ids = SDLGamepad.SDL_GetGamepads();
        if (ids == null) {
            fail("Could not list controllers: " + SDLError.SDL_GetError());
            return devices;
        }
        try {
            while (ids.hasRemaining()) {
                int id = ids.get();
                String name = SDLGamepad.SDL_GetGamepadNameForID(id);
                devices.add(new Device(id, name == null ? "Unknown controller" : name,
                        SDLGamepad.SDL_GetGamepadTypeForID(id)));
            }
        } finally {
            ids.rewind();
            SDLStdinc.SDL_free(ids);
        }
        return devices;
    }

    public void select(int id) {
        cursor.deactivate(client);
        closeGamepad();
        autoSelect = id == -1;
        selectedId = id;
        clearInput();
    }

    public int selectedId() {
        return autoSelect ? -1 : selectedId;
    }

    public String error() {
        return error;
    }

    public int gamepadType() {
        return gamepad == 0 ? SDLGamepad.SDL_GAMEPAD_TYPE_UNKNOWN : SDLGamepad.SDL_GetGamepadType(gamepad);
    }

    public boolean hasGamepad() {
        return gamepad != 0 && SDLGamepad.SDL_GamepadConnected(gamepad);
    }

    public boolean controllerConnected() {
        return gamepad != 0 && enabled;
    }

    public net.minecraft.network.chat.Component buttonLabel(int binding) {
        return ControllerLabels.button(binding, gamepadType());
    }

    public net.minecraft.network.chat.Component actionLabel(ControllerAction action) {
        if (bindings.modifier(action) == ControllerBindings.NO_MODIFIER) {
            return buttonLabel(bindings.get(action));
        }
        return net.minecraft.network.chat.Component.translatable("screen.saintscontrolbuddy.combo",
                buttonLabel(bindings.modifier(action)), buttonLabel(bindings.get(action)));
    }

    public boolean openingKeyboardControls() {
        return openingKeyboardControls;
    }

    public void openKeyboardControls(Screen parent) {
        openingKeyboardControls = true;
        try {
            client.gui.setScreen(new ControlsScreen(parent, client.options));
        } finally {
            openingKeyboardControls = false;
        }
    }

    public boolean enabled() {
        return enabled;
    }

    public float deadzone() {
        return deadzone;
    }

    public float sensitivity() {
        return sensitivity;
    }

    public int movementSensitivity() {
        return movementSensitivity;
    }

    public int cursorSensitivity() {
        return cursorSensitivity;
    }

    public boolean invertY() {
        return invertY;
    }

    public boolean rainbowBlockOutline() {
        return rainbowBlockOutline;
    }

    public ControllerBindings bindings() {
        return bindings;
    }

    public void setEnabled(boolean value) {
        enabled = value;
        if (!value) {
            voxelMap.release();
            cursor.deactivate(client);
        }
        clearInput();
        save();
    }

    public void setDeadzone(float value) {
        deadzone = Math.max(0.0F, Math.min(0.9F, value));
        save();
    }

    public void setSensitivity(float value) {
        sensitivity = Math.max(1.0F, Math.min(20.0F, value));
        save();
    }

    public void setMovementSensitivity(int value) {
        movementSensitivity = Math.max(25, Math.min(200, value));
        save();
    }

    public void setCursorSensitivity(int value) {
        cursorSensitivity = Math.max(25, Math.min(200, value));
        save();
    }

    public void setInvertY(boolean value) {
        invertY = value;
        save();
    }

    public void setRainbowBlockOutline(boolean value) {
        rainbowBlockOutline = value;
        save();
    }

    public void bind(ControllerAction action, int input) {
        bind(action, input, ControllerBindings.NO_MODIFIER);
    }

    public void bind(ControllerAction action, int input, int modifier) {
        bindings.set(action, input, modifier);
        clearInput();
        save();
    }

    public Set<Integer> inputs() {
        return Set.copyOf(inputs);
    }

    public float moveX() {
        return moveX;
    }

    public float moveY() {
        return moveY;
    }

    public boolean down(String name) {
        for (ControllerAction action : ControllerAction.values()) {
            if (name.equals(action.keyName) && down.getOrDefault(action, false)) {
                return true;
            }
        }
        return false;
    }

    public boolean consume(String name) {
        for (ControllerAction action : ControllerAction.values()) {
            if (name.equals(action.keyName) && clicks.remove(action)) {
                return true;
            }
        }
        return false;
    }

    public void prepareForScreen() {
        down.clear();
        attackToggle.reset();
        useToggle.reset();
    }

    public void tick(Minecraft client) {
        if (!initialized) {
            return;
        }
        List<Device> connected = devices();
        int id = selectedId;
        if (autoSelect) {
            id = connected.isEmpty() ? -1 : connected.get(0).id();
        } else if (connected.stream().noneMatch(device -> device.id() == selectedId)) {
            id = -1;
        }
        if (gamepad != 0 && (id == -1 || SDLGamepad.SDL_GetGamepadID(gamepad) != id)) {
            closeGamepad();
            clearInput();
        }
        if (gamepad == 0 && id != -1) {
            gamepad = SDLGamepad.SDL_OpenGamepad(id);
            if (gamepad == 0) {
                fail("Could not open controller: " + SDLError.SDL_GetError());
            }
        }
        previousInputs = inputs;
        inputs = readInputs();
        clicks.clear();
        down.clear();
        moveX = 0;
        moveY = 0;
        if (!enabled || gamepad == 0 || !client.isWindowActive() || client.gui.overlay() != null) {
            gameplayBindings.clear();
            previousGameplay = Set.of();
            xaeroPanning = false;
            mapZoom.reset();
            voxelMap.release();
            cursor.deactivate(client);
            sneakToggle.reset();
            sprintToggle.reset();
            attackToggle.reset();
            useToggle.reset();
            return;
        }
        Screen screen = client.gui.screen();
        if (!VoxelMapControls.isWorldMap(screen)) {
            voxelMap.release();
        }
        float[] axes = stickAxes();
        boolean controllerActivity = physicalInputMode
                ? ControllerActivity.detectedAfterHandoff(inputs, previousInputs, axes, handoffAxes)
                : ControllerActivity.detected(inputs, previousInputs, axes[0], axes[1], axes[2], axes[3]);
        if (physicalInputMode && !controllerActivity) {
            for (int i = 0; i < axes.length; i++) {
                if (axes[i] == 0) {
                    handoffAxes[i] = 0;
                }
            }
        }
        if (controllerActivity) {
            physicalInputMode = false;
            cursor.controllerInput();
        }
        cursor.synchronize(client, screen);
        if (screen != null) {
            gameplayBindings.clear();
            previousGameplay = Set.of();
            if (!client.options.toggleCrouch().get()) {
                sneakToggle.reset();
            }
            if (!client.options.toggleSprint().get()) {
                sprintToggle.reset();
            }
            if (!physicalInputMode) {
                navigateScreen(client, screen);
            }
            return;
        }
        cursor.resetVirtual(client);
        xaeroPanning = false;
        mapZoom.reset();
        navigationDirection = 0;
        navigationTicks = 0;
        if (client.player == null) {
            sneakToggle.reset();
            sprintToggle.reset();
            attackToggle.reset();
            useToggle.reset();
            return;
        }
        Set<ControllerAction> activeGameplay = gameplayBindings.resolve(bindings, inputs);
        for (ControllerAction action : ControllerAction.values()) {
            boolean pressed = activeGameplay.contains(action);
            boolean justPressed = pressed && !previousGameplay.contains(action);
            boolean active = switch (action) {
                case SNEAK -> sneakToggle.update(pressed, justPressed, client.options.toggleCrouch().get());
                case SPRINT -> sprintToggle.update(pressed, justPressed, client.options.toggleSprint().get());
                case ATTACK -> attackToggle.update(pressed, justPressed, client.options.toggleAttack().get());
                case USE -> useToggle.update(pressed, justPressed, client.options.toggleUse().get());
                default -> pressed;
            };
            down.put(action, active);
            boolean click = action == ControllerAction.ATTACK || action == ControllerAction.USE
                    ? ControllerToggle.shouldClick(justPressed, active) : justPressed;
            if (click) {
                clicks.add(action);
            }
        }
        previousGameplay = activeGameplay;
        moveX = ControllerMath.movementAxis(axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX), movementSensitivity);
        moveY = ControllerMath.movementAxis(axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY), movementSensitivity);
        if (clicks.remove(ControllerAction.HOTBAR_PREVIOUS)) {
            int slot = client.player.getInventory().getSelectedSlot();
            client.player.getInventory().setSelectedSlot((slot + 8) % 9);
        }
        if (clicks.remove(ControllerAction.HOTBAR_NEXT)) {
            int slot = client.player.getInventory().getSelectedSlot();
            client.player.getInventory().setSelectedSlot((slot + 1) % 9);
        }
        if (clicks.remove(ControllerAction.PAUSE)) {
            client.pauseGame(false);
        }
    }

    public void updateLook(Minecraft client) {
        long now = System.nanoTime();
        boolean canLook = initialized && enabled && gamepad != 0 && SDLGamepad.SDL_GamepadConnected(gamepad)
                && client.isWindowActive() && client.gui.overlay() == null && client.gui.screen() == null
                && client.player != null;
        if (canLook && lookingLastFrame) {
            double elapsed = (now - lastLookFrameNanos) / 1_000_000_000.0;
            float lookX = axis(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTX);
            float lookY = axis(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTY);
            double turnX = ControllerMath.lookDelta(lookX, sensitivity, elapsed);
            double turnY = ControllerMath.lookDelta(lookY, sensitivity, elapsed) * (invertY ? -1 : 1);
            if (turnX != 0 || turnY != 0) {
                client.player.turn(turnX, turnY);
                client.getTutorial().onMouse(turnX, turnY);
            }
        }
        lastLookFrameNanos = now;
        lookingLastFrame = canLook;
    }

    private void navigateScreen(Minecraft client, Screen screen) {
        boolean voxelSettings = VoxelMapOptionsControls.isOptions(screen) && voxelOptions.available(screen);
        boolean xaeroSettings = XaeroSettingsControls.isSettings(screen);
        if (screen instanceof ControllerScreen controllerScreen && controllerScreen.waitingForInput()) {
            cursor.resetVirtual(client);
            navigationDirection = 0;
            navigationTicks = 0;
            return;
        }
        if (screen instanceof ControllerScreen controllerScreen) {
            if (newPress(SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_SHOULDER)) {
                controllerScreen.changeSection(-1);
                return;
            }
            if (newPress(SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER)) {
                controllerScreen.changeSection(1);
                return;
            }
            if (newPress(ControllerBindings.LEFT_TRIGGER)) {
                controllerScreen.changePage(-1);
                return;
            }
            if (newPress(ControllerBindings.RIGHT_TRIGGER)) {
                controllerScreen.changePage(1);
                return;
            }
        }
        if (screen instanceof CreateWorldScreen) {
            if (newPress(SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_SHOULDER)) {
                cursor.resetVirtual(client);
                WorldCreationControls.switchTab(screen, true);
                return;
            }
            if (newPress(SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER)) {
                cursor.resetVirtual(client);
                WorldCreationControls.switchTab(screen, false);
                return;
            }
        }
        if (voxelSettings || xaeroSettings) {
            int shoulderDirection = newPress(SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_SHOULDER) ? -1
                    : newPress(SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER) ? 1 : 0;
            if (shoulderDirection != 0) {
                cursor.resetVirtual(client);
                handleMapSettingsShoulder(screen, voxelSettings, shoulderDirection, voxelOptions, xaeroSettingsControls);
                return;
            }
        }
        if (!cursor.visible(screen)) {
            cursor.resetVirtual(client);
        }
        if (screen instanceof AbstractRecipeBookScreen<?> recipeScreen && !cursor.holdingButton()) {
            if (newPress(SDLGamepad.SDL_GAMEPAD_BUTTON_BACK)) {
                RecipeBookControls.toggle(recipeScreen);
                if (RecipeBookControls.visible(recipeScreen)) {
                    RecipeBookControls.move(client, recipeScreen, cursor, 0, 0);
                }
                return;
            }
            if (RecipeBookControls.visible(recipeScreen)) {
                if (newPress(SDLGamepad.SDL_GAMEPAD_BUTTON_EAST)) {
                    if (!RecipeBookControls.closeOverlay(recipeScreen)) {
                        RecipeBookControls.toggle(recipeScreen);
                    }
                    return;
                }
                if (newPress(SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_SHOULDER)) {
                    RecipeBookControls.category(client, recipeScreen, cursor, -1);
                    return;
                }
                if (newPress(SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER)) {
                    RecipeBookControls.category(client, recipeScreen, cursor, 1);
                    return;
                }
                if (newPress(ControllerBindings.LEFT_TRIGGER)) {
                    RecipeBookControls.page(client, recipeScreen, cursor, -1);
                    return;
                }
                if (newPress(ControllerBindings.RIGHT_TRIGGER)) {
                    RecipeBookControls.page(client, recipeScreen, cursor, 1);
                    return;
                }
                if (newPress(SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_STICK)) {
                    RecipeBookControls.filter(client, recipeScreen, cursor);
                    return;
                }
            }
        }
        boolean container = screen instanceof AbstractContainerScreen<?>;
        boolean voxelWorldMap = VoxelMapControls.isWorldMap(screen);
        boolean xaeroWorldMap = VoxelMapControls.isXaeroMap(screen);
        boolean worldMap = voxelWorldMap || xaeroWorldMap;
        if (screen != currentMap) {
            mapZoom.reset();
            xaeroPanning = false;
            currentMap = worldMap ? screen : null;
        }
        int direction = 0;
        float x = axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX);
        float y = axis(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY);
        float cursorX = axis(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTX);
        float cursorY = axis(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTY);
        if (worldMap) {
            boolean modifier = inputs.contains(SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_SHOULDER);
            int zoomDirection = mapZoom.update(modifier, cursorY);
            if (zoomDirection != 0) {
                screen.mouseScrolled(client.mouseHandler.getScaledXPos(client.getWindow()),
                        client.mouseHandler.getScaledYPos(client.getWindow()), 0, zoomDirection);
            }
            if (modifier) {
                cursorX = 0;
                cursorY = 0;
            }
        } else {
            mapZoom.reset();
            xaeroPanning = false;
        }
        if (voxelWorldMap) {
            voxelMap.update(screen, x, y, client.options.keyUp, client.options.keyDown,
                    client.options.keyLeft, client.options.keyRight);
            if (newPress(ControllerBindings.LEFT_TRIGGER) || newPress(ControllerBindings.RIGHT_TRIGGER)) {
                double zoom = newPress(ControllerBindings.RIGHT_TRIGGER) ? 1 : -1;
                screen.mouseScrolled(client.mouseHandler.getScaledXPos(client.getWindow()),
                        client.mouseHandler.getScaledYPos(client.getWindow()), 0, zoom);
            }
        }
        if (xaeroWorldMap) {
            if (xaeroPanning && !cursor.holdingButton()) {
                xaeroPanning = false;
            }
            boolean pan = (x != 0 || y != 0) && !inputs.contains(SDLGamepad.SDL_GAMEPAD_BUTTON_SOUTH);
            if (pan && !xaeroPanning && !cursor.holdingButton()) {
                cursor.center(client, screen);
                cursor.press(client, screen, 1, false);
                xaeroPanning = cursor.holdingButton();
            }
            if (xaeroPanning && !pan) {
                cursor.release(client, screen, 1);
                xaeroPanning = false;
            }
            if (xaeroPanning) {
                cursor.move(client, screen, x, y, cursorSensitivity);
                cursorX = 0;
                cursorY = 0;
            }
        }
        if (inputs.contains(SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_UP) || !container && !worldMap && y < -0.5F) {
            direction = 1;
        } else if (inputs.contains(SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_DOWN) || !container && !worldMap && y > 0.5F) {
            direction = 2;
        } else if (inputs.contains(SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_LEFT) || !container && !worldMap && x < -0.5F) {
            direction = 3;
        } else if (inputs.contains(SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_RIGHT) || !container && !worldMap && x > 0.5F) {
            direction = 4;
        }
        if (direction == 0) {
            navigationTicks = 0;
        } else if (direction != navigationDirection || ++navigationTicks >= 6) {
            navigationTicks = 0;
            if (voxelSettings) {
                cursor.resetVirtual(client);
                voxelOptions.navigate(screen, direction);
            } else if (xaeroSettings) {
                cursor.resetVirtual(client);
                xaeroSettingsControls.navigate(screen, direction);
            } else if (screen instanceof AbstractContainerScreen<?> inventory) {
                if (screen instanceof AbstractRecipeBookScreen<?> recipeScreen && RecipeBookControls.visible(recipeScreen)) {
                    switch (direction) {
                        case 1 -> RecipeBookControls.move(client, recipeScreen, cursor, 0, -1);
                        case 2 -> RecipeBookControls.move(client, recipeScreen, cursor, 0, 1);
                        case 3 -> RecipeBookControls.move(client, recipeScreen, cursor, -1, 0);
                        case 4 -> RecipeBookControls.move(client, recipeScreen, cursor, 1, 0);
                        default -> throw new IllegalStateException("Invalid navigation direction");
                    }
                } else {
                    switch (direction) {
                        case 1 -> cursor.snap(client, inventory, 0, -1);
                        case 2 -> cursor.snap(client, inventory, 0, 1);
                        case 3 -> cursor.snap(client, inventory, -1, 0);
                        case 4 -> cursor.snap(client, inventory, 1, 0);
                        default -> throw new IllegalStateException("Invalid navigation direction");
                    }
                }
            } else {
                cursor.resetVirtual(client);
                switch (direction) {
                    case 1 -> key(screen, SDLScancode.SDL_SCANCODE_UP, SDLKeycode.SDLK_UP);
                    case 2 -> key(screen, SDLScancode.SDL_SCANCODE_DOWN, SDLKeycode.SDLK_DOWN);
                    case 3 -> key(screen, SDLScancode.SDL_SCANCODE_LEFT, SDLKeycode.SDLK_LEFT);
                    case 4 -> key(screen, SDLScancode.SDL_SCANCODE_RIGHT, SDLKeycode.SDLK_RIGHT);
                    default -> throw new IllegalStateException("Invalid navigation direction");
                }
            }
        }
        navigationDirection = direction;
        if (voxelWorldMap && (cursorX != 0 || cursorY != 0) && client.mouseHandler.isMouseGrabbed()) {
            client.mouseHandler.releaseMouse();
        }
        if (container && cursorX == 0 && cursorY == 0) {
            cursorX = x;
            cursorY = y;
        }
        cursor.move(client, screen, cursorX, cursorY, cursorSensitivity);
        if (!xaeroPanning && !inputs.contains(SDLGamepad.SDL_GAMEPAD_BUTTON_SOUTH)) {
            cursor.release(client, screen, 1);
        }
        if (!inputs.contains(SDLGamepad.SDL_GAMEPAD_BUTTON_WEST)) {
            cursor.release(client, screen, 3);
        }
        if ((screen instanceof TitleScreen || screen instanceof PauseScreen)
                && newPress(SDLGamepad.SDL_GAMEPAD_BUTTON_NORTH)) {
            cursor.resetVirtual(client);
            client.gui.setScreen(new OptionsScreen(screen, client.options));
            return;
        }
        if (screen instanceof OptionsScreen && newPress(SDLGamepad.SDL_GAMEPAD_BUTTON_WEST)) {
            cursor.resetVirtual(client);
            client.gui.setScreen(new ControllerScreen(screen));
            return;
        }
        if (newPress(SDLGamepad.SDL_GAMEPAD_BUTTON_SOUTH)) {
            if (container || cursor.visible(screen)) {
                cursor.press(client, screen, 1, false);
            } else if (voxelSettings && voxelOptions.activate(screen)) {
                return;
            } else {
                key(screen, SDLScancode.SDL_SCANCODE_RETURN, SDLKeycode.SDLK_RETURN);
            }
        } else if ((container || cursor.visible(screen)) && newPress(SDLGamepad.SDL_GAMEPAD_BUTTON_WEST)) {
            cursor.press(client, screen, 3, false);
        } else if (container && newPress(SDLGamepad.SDL_GAMEPAD_BUTTON_NORTH)) {
            cursor.press(client, screen, 1, true);
        } else if (newPress(SDLGamepad.SDL_GAMEPAD_BUTTON_EAST)
                || newPress(SDLGamepad.SDL_GAMEPAD_BUTTON_START)) {
            cursor.resetVirtual(client);
            key(screen, SDLScancode.SDL_SCANCODE_ESCAPE, SDLKeycode.SDLK_ESCAPE);
        }
    }

    static void handleMapSettingsShoulder(Screen screen, boolean voxelSettings, int direction,
                                          VoxelMapOptionsControls voxelOptions, XaeroSettingsControls xaeroSettings) {
        if (voxelSettings) {
            voxelOptions.changeCategory(screen, direction);
        } else {
            xaeroSettings.changePage(screen, direction);
        }
    }

    private boolean newPress(int button) {
        return inputs.contains(button) && !previousInputs.contains(button);
    }

    private void key(Screen screen, int scancode, int keycode) {
        screen.keyPressed(new KeyEvent(scancode, keycode, 0));
        screen.afterKeyboardAction();
    }

    private Set<Integer> readInputs() {
        Set<Integer> result = new HashSet<>();
        if (gamepad == 0) {
            return result;
        }
        for (int i = 0; i < SDLGamepad.SDL_GAMEPAD_BUTTON_COUNT; i++) {
            if (SDLGamepad.SDL_GetGamepadButton(gamepad, i)) {
                result.add(i);
            }
        }
        if (SDLGamepad.SDL_GetGamepadAxis(gamepad, SDLGamepad.SDL_GAMEPAD_AXIS_RIGHT_TRIGGER) > 16000) {
            result.add(ControllerBindings.RIGHT_TRIGGER);
        }
        if (SDLGamepad.SDL_GetGamepadAxis(gamepad, SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER) > 16000) {
            result.add(ControllerBindings.LEFT_TRIGGER);
        }
        long joystick = SDLGamepad.SDL_GetGamepadJoystick(gamepad);
        if (joystick == 0) {
            fail("Could not access controller buttons: " + SDLError.SDL_GetError());
            return result;
        }
        int count = SDLJoystick.SDL_GetNumJoystickButtons(joystick);
        if (count < 0) {
            fail("Could not read controller buttons: " + SDLError.SDL_GetError());
        } else {
            for (int i = 0; i < Math.min(count, 1024); i++) {
                if (SDLJoystick.SDL_GetJoystickButton(joystick, i)) {
                    result.add(ControllerBindings.RAW_BUTTON_BASE + i);
                }
            }
        }
        return result;
    }

    private float axis(int axis) {
        return ControllerMath.axis(SDLGamepad.SDL_GetGamepadAxis(gamepad, axis), deadzone);
    }

    private void clearInput() {
        gameplayBindings.clear();
        previousGameplay = Set.of();
        inputs = Set.of();
        previousInputs = Set.of();
        down.clear();
        clicks.clear();
        sneakToggle.reset();
        sprintToggle.reset();
        attackToggle.reset();
        useToggle.reset();
        moveX = 0;
        moveY = 0;
    }

    private void closeGamepad() {
        voxelMap.release();
        xaeroPanning = false;
        cursor.deactivate(client);
        if (gamepad != 0) {
            SDLGamepad.SDL_CloseGamepad(gamepad);
            gamepad = 0;
        }
    }

    public void close() {
        closeGamepad();
        if (initialized) {
            SDLInit.SDL_QuitSubSystem(SDLInit.SDL_INIT_GAMEPAD);
            initialized = false;
        }
        clearInput();
    }

    private void load() {
        if (!Files.exists(configPath)) {
            return;
        }
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(configPath)) {
            properties.load(reader);
            float loadedDeadzone = Float.parseFloat(properties.getProperty("deadzone", "0.2"));
            float loadedSensitivity = Float.parseFloat(properties.getProperty("sensitivity", "8"));
            int loadedMovementSensitivity = readSensitivity(properties, "movementSensitivity");
            int loadedCursorSensitivity = readSensitivity(properties, "cursorSensitivity");
            if (!Float.isFinite(loadedDeadzone) || loadedDeadzone < 0 || loadedDeadzone > 0.9F
                    || !Float.isFinite(loadedSensitivity) || loadedSensitivity < 1 || loadedSensitivity > 20) {
                throw new IllegalArgumentException("Invalid controller sensitivity or deadzone");
            }
            ControllerBindings loadedBindings = new ControllerBindings();
            for (ControllerAction action : ControllerAction.values()) {
                loadedBindings.set(action, Integer.parseInt(properties.getProperty("binding." + action.name(),
                        Integer.toString(action.defaultBinding))), Integer.parseInt(properties.getProperty(
                                "modifier." + action.name(), Integer.toString(ControllerBindings.NO_MODIFIER))));
            }
            boolean loadedEnabled = readBoolean(properties, "enabled", true);
            boolean loadedInvertY = readBoolean(properties, "invertY", false);
            boolean loadedRainbowBlockOutline = readBoolean(properties, "rainbowBlockOutline", false);
            deadzone = loadedDeadzone;
            sensitivity = loadedSensitivity;
            movementSensitivity = loadedMovementSensitivity;
            cursorSensitivity = loadedCursorSensitivity;
            enabled = loadedEnabled;
            invertY = loadedInvertY;
            rainbowBlockOutline = loadedRainbowBlockOutline;
            for (ControllerAction action : ControllerAction.values()) {
                bindings.set(action, loadedBindings.get(action), loadedBindings.modifier(action));
            }
        } catch (IOException | IllegalArgumentException exception) {
            configWritable = false;
            fail("Could not load controller settings from " + configPath + ": " + exception.getMessage());
        }
    }

    public void save() {
        if (!configWritable) {
            fail("Controller settings were not saved; repair the invalid file at " + configPath + " and restart.");
            return;
        }
        Properties properties = new Properties();
        properties.setProperty("deadzone", Float.toString(deadzone));
        properties.setProperty("sensitivity", Float.toString(sensitivity));
        properties.setProperty("movementSensitivity", Integer.toString(movementSensitivity));
        properties.setProperty("cursorSensitivity", Integer.toString(cursorSensitivity));
        properties.setProperty("invertY", Boolean.toString(invertY));
        properties.setProperty("rainbowBlockOutline", Boolean.toString(rainbowBlockOutline));
        properties.setProperty("enabled", Boolean.toString(enabled));
        for (ControllerAction action : ControllerAction.values()) {
            properties.setProperty("binding." + action.name(), Integer.toString(bindings.get(action)));
            properties.setProperty("modifier." + action.name(), Integer.toString(bindings.modifier(action)));
        }
        try {
            Files.createDirectories(configPath.getParent());
            Path temporary = configPath.resolveSibling(configPath.getFileName() + ".tmp");
            try (Writer writer = Files.newBufferedWriter(temporary)) {
                properties.store(writer, "Saint's Control Buddy settings");
            }
            try {
                Files.move(temporary, configPath, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, configPath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            fail("Could not save controller settings to " + configPath + ": " + exception.getMessage());
        }
    }

    private static int readSensitivity(Properties properties, String name) {
        int value = Integer.parseInt(properties.getProperty(name, "100"));
        if (value < 25 || value > 200) {
            throw new IllegalArgumentException("Invalid sensitivity for " + name + ": " + value);
        }
        return value;
    }

    private static boolean readBoolean(Properties properties, String name, boolean defaultValue) {
        String value = properties.getProperty(name, Boolean.toString(defaultValue));
        if (!value.equalsIgnoreCase("true") && !value.equalsIgnoreCase("false")) {
            throw new IllegalArgumentException("Invalid boolean for " + name + ": " + value);
        }
        return Boolean.parseBoolean(value);
    }

    private void fail(String message) {
        if (!message.equals(error)) {
            LOG.error(message);
        }
        error = message;
    }
}
