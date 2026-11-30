package com.saintscontrolbuddy.ui;

import com.saintscontrolbuddy.input.ControllerAction;
import com.saintscontrolbuddy.input.ControllerBindings;
import com.saintscontrolbuddy.input.ControllerFamily;
import com.saintscontrolbuddy.input.ControllerService;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import org.lwjgl.sdl.SDLGamepad;

public final class ControllerScreen extends Screen {
    private static final int ACTIONS_PER_PAGE = 5;
    private final Screen parent;
    private ControllerService service;
    private boolean mappingPage;
    private boolean devicePage = true;
    private int page;
    private int settingsPage;
    private ControllerAction waitingFor;
    private boolean waitForRelease;
    private boolean combinationMode;
    private int firstCombinationInput = ControllerBindings.NO_MODIFIER;

    public ControllerScreen(Screen parent) {
        super(Component.translatable("screen.saintscontrolbuddy.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        service = ControllerService.get(minecraft);
        addRenderableWidget(Button.builder(Component.translatable("screen.saintscontrolbuddy.devices"), button -> {
            mappingPage = false;
            devicePage = true;
            waitingFor = null;
            rebuildWidgets();
        }).bounds(width / 2 - 150, 30, 96, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.saintscontrolbuddy.input"), button -> {
            mappingPage = false;
            devicePage = false;
            waitingFor = null;
            rebuildWidgets();
        }).bounds(width / 2 - 48, 30, 96, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.saintscontrolbuddy.mappings"), button -> {
            mappingPage = true;
            waitingFor = null;
            page = 0;
            rebuildWidgets();
        }).bounds(width / 2 + 54, 30, 96, 20).build());
        if (mappingPage) {
            initMappings();
        } else if (devicePage) {
            initDevice();
        } else {
            initSettings();
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> {
            if (waitingFor != null) {
                waitingFor = null;
                rebuildWidgets();
            } else if (mappingPage) {
                mappingPage = false;
                rebuildWidgets();
            } else {
                onClose();
            }
        }).bounds(width / 2 - 100, height - 27, 200, 20).build());
    }

    private void initDevice() {
        int x = width / 2 - 100;
        addRenderableWidget(Button.builder(Component.translatable("screen.saintscontrolbuddy.controller", selectedName()),
                button -> cycleController()).bounds(x, 62, 200, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.saintscontrolbuddy.enabled", onOff(service.enabled())),
                button -> { service.setEnabled(!service.enabled()); rebuildWidgets(); }).bounds(x, 86, 200, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.saintscontrolbuddy.keyboard"),
                button -> service.openKeyboardControls(this)).bounds(x, 110, 200, 20).build());
    }

    private void initSettings() {
        int x = width / 2 - 100;
        if (settingsPage == 1) {
            addRenderableWidget(minecraft.options.toggleCrouch().createButton(minecraft.options, x, 54, 200));
            addRenderableWidget(minecraft.options.toggleSprint().createButton(minecraft.options, x, 76, 200));
            addRenderableWidget(minecraft.options.toggleAttack().createButton(minecraft.options, x, 98, 200));
            addRenderableWidget(minecraft.options.toggleUse().createButton(minecraft.options, x, 120, 200));
            addRenderableWidget(rainbowOutlineButton(service).bounds(x, 142, 200, 20).build());
        } else {
            addRenderableWidget(Button.builder(Component.translatable("screen.saintscontrolbuddy.deadzone",
                            Math.round(service.deadzone() * 100)),
                    button -> { service.setDeadzone(service.deadzone() >= 0.4F ? 0.05F : service.deadzone() + 0.05F); rebuildWidgets(); })
                    .bounds(x, 54, 200, 20).build());
            addRenderableWidget(Button.builder(Component.translatable("screen.saintscontrolbuddy.sensitivity",
                            Math.round(service.sensitivity())),
                    button -> { service.setSensitivity(service.sensitivity() >= 20 ? 1 : service.sensitivity() + 1); rebuildWidgets(); })
                    .bounds(x, 76, 200, 20).build());
            addRenderableWidget(Button.builder(Component.translatable("screen.saintscontrolbuddy.movement_sensitivity",
                            service.movementSensitivity()),
                    button -> { service.setMovementSensitivity(service.movementSensitivity() >= 200 ? 25 : service.movementSensitivity() + 25); rebuildWidgets(); })
                    .bounds(x, 98, 200, 20).build());
            addRenderableWidget(Button.builder(Component.translatable("screen.saintscontrolbuddy.cursor_sensitivity",
                            service.cursorSensitivity()),
                    button -> { service.setCursorSensitivity(service.cursorSensitivity() >= 200 ? 25 : service.cursorSensitivity() + 25); rebuildWidgets(); })
                    .bounds(x, 120, 200, 20).build());
            addRenderableWidget(Button.builder(Component.translatable("screen.saintscontrolbuddy.invert_y", onOff(service.invertY())),
                    button -> { service.setInvertY(!service.invertY()); rebuildWidgets(); }).bounds(x, 142, 200, 20).build());
        }
        Button previous = Button.builder(Component.translatable("screen.saintscontrolbuddy.previous"), button -> {
            changePage(-1);
        }).bounds(x, 166, 95, 20).build();
        previous.active = settingsPage != 0;
        addRenderableWidget(previous);
        Button next = Button.builder(Component.translatable("screen.saintscontrolbuddy.next"), button -> {
            changePage(1);
        }).bounds(x + 105, 166, 95, 20).build();
        next.active = settingsPage != 1;
        addRenderableWidget(next);
    }

    private void initMappings() {
        ControllerAction[] actions = ControllerAction.values();
        int start = page * ACTIONS_PER_PAGE;
        int x = width / 2 - 120;
        for (int i = start; i < Math.min(actions.length, start + ACTIONS_PER_PAGE); i++) {
            ControllerAction action = actions[i];
            Component label = Component.translatable("screen.saintscontrolbuddy.binding",
                    Component.translatable("controller.saintscontrolbuddy." + action.name().toLowerCase(java.util.Locale.ROOT)),
                    service.actionLabel(action));
            Button button = Button.builder(label, ignored -> {
                waitingFor = action;
                waitForRelease = true;
                firstCombinationInput = ControllerBindings.NO_MODIFIER;
                rebuildWidgets();
            }).bounds(x, 54 + (i - start) * 22, 240, 20).build();
            button.active = waitingFor == null;
            addRenderableWidget(button);
        }
        Button previous = Button.builder(Component.translatable("screen.saintscontrolbuddy.previous"), button -> {
            changePage(-1);
        }).bounds(x, 166, 75, 20).build();
        Button next = Button.builder(Component.translatable("screen.saintscontrolbuddy.next"), button -> {
            changePage(1);
        }).bounds(x + 80, 166, 75, 20).build();
        Button mode = Button.builder(Component.translatable(combinationMode
                ? "screen.saintscontrolbuddy.mode_combo" : "screen.saintscontrolbuddy.mode_single"), button -> {
            combinationMode = !combinationMode;
            rebuildWidgets();
        }).bounds(x + 160, 166, 80, 20).build();
        previous.active = waitingFor == null;
        next.active = waitingFor == null;
        addRenderableWidget(previous);
        addRenderableWidget(next);
        mode.active = waitingFor == null;
        addRenderableWidget(mode);
    }

    private void cycleController() {
        List<ControllerService.Device> devices = service.devices();
        int selected = service.selectedId();
        if (selected == -1) {
            service.select(devices.isEmpty() ? -1 : devices.get(0).id());
        } else {
            int index = -1;
            for (int i = 0; i < devices.size(); i++) {
                if (devices.get(i).id() == selected) {
                    index = i;
                    break;
                }
            }
            service.select(index >= 0 && index + 1 < devices.size() ? devices.get(index + 1).id() : -1);
        }
        rebuildWidgets();
    }

    private Component selectedName() {
        if (service.selectedId() == -1) {
            List<ControllerService.Device> devices = service.devices();
            return devices.isEmpty() ? Component.translatable("screen.saintscontrolbuddy.auto")
                    : Component.translatable("screen.saintscontrolbuddy.auto_device", deviceName(devices.get(0)));
        }
        return service.devices().stream()
                .filter(device -> device.id() == service.selectedId())
                .findFirst()
                .map(this::deviceName)
                .orElse(Component.translatable("screen.saintscontrolbuddy.disconnected"));
    }

    private Component deviceName(ControllerService.Device device) {
        String type = SDLGamepad.SDL_GetGamepadStringForType(device.type());
        return Component.literal(type == null ? device.name() : device.name() + " (" + type + ")");
    }

    public boolean waitingForInput() {
        return waitingFor != null;
    }

    public void changeSection(int direction) {
        if (waitingFor != null) {
            return;
        }
        int section = mappingPage ? 2 : devicePage ? 0 : 1;
        section = (section + direction + 3) % 3;
        devicePage = section == 0;
        mappingPage = section == 2;
        page = 0;
        rebuildWidgets();
    }

    public void changePage(int direction) {
        if (waitingFor != null) {
            return;
        }
        if (mappingPage) {
            int pages = (ControllerAction.values().length + ACTIONS_PER_PAGE - 1) / ACTIONS_PER_PAGE;
            page = Math.floorMod(page + direction, pages);
        } else if (!devicePage) {
            settingsPage = Math.max(0, Math.min(1, settingsPage + direction));
        } else {
            return;
        }
        rebuildWidgets();
    }

    private Component onOff(boolean enabled) {
        return Component.translatable(enabled ? "options.on" : "options.off");
    }

    public static Button.Builder rainbowOutlineButton(ControllerService service) {
        return Button.builder(rainbowOutlineLabel(service), button -> {
            service.setRainbowBlockOutline(!service.rainbowBlockOutline());
            button.setMessage(rainbowOutlineLabel(service));
        });
    }

    private static Component rainbowOutlineLabel(ControllerService service) {
        return Component.translatable("screen.saintscontrolbuddy.rainbow_block_outline",
                Component.translatable(service.rainbowBlockOutline() ? "options.on" : "options.off"));
    }

    @Override
    public void tick() {
        super.tick();
        if (waitingFor == null) {
            return;
        }
        Set<Integer> pressed = service.inputs();
        if (waitForRelease) {
            if (pressed.isEmpty()) {
                waitForRelease = false;
            }
            return;
        }
        pressed.stream().min(Comparator.naturalOrder()).ifPresent(input -> {
            if (combinationMode && firstCombinationInput == ControllerBindings.NO_MODIFIER) {
                firstCombinationInput = input;
                waitForRelease = true;
            } else if (combinationMode && firstCombinationInput == input) {
                waitForRelease = true;
            } else {
                service.bind(waitingFor, input, firstCombinationInput);
                waitingFor = null;
            }
            rebuildWidgets();
        });
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        graphics.text(font, title, 12, 12, 0xFFFFFFFF, true);
        Component status = null;
        int color = 0xFFFFFFFF;
        if (waitingFor != null) {
            status = Component.translatable(combinationMode
                    ? firstCombinationInput == ControllerBindings.NO_MODIFIER
                            ? "screen.saintscontrolbuddy.press_combo_first" : "screen.saintscontrolbuddy.press_combo_second"
                    : "screen.saintscontrolbuddy.press_button");
            color = 0xFFFFFF55;
        } else if (!service.error().isEmpty()) {
            status = Component.translatable("screen.saintscontrolbuddy.error", service.error());
            color = 0xFFFF5555;
        } else if (service.controllerConnected()) {
            if (mappingPage || !devicePage) {
                status = Component.translatable("screen.saintscontrolbuddy.hint.sections_pages",
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_SHOULDER),
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER),
                        service.buttonLabel(ControllerBindings.LEFT_TRIGGER),
                        service.buttonLabel(ControllerBindings.RIGHT_TRIGGER));
            } else {
                status = Component.translatable("screen.saintscontrolbuddy.hint.sections",
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_SHOULDER),
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER));
            }
        }
        List<FormattedCharSequence> lines = status == null ? List.of() : font.split(status, Math.max(1, width - 24));
        if (devicePage && !mappingPage && service.hasGamepad()) {
            int imageHeight = ControllerImageLayout.height(width, height, lines.size());
            if (imageHeight >= 16) {
                int imageWidth = imageHeight * 16 / 9;
                Identifier texture = Identifier.fromNamespaceAndPath("saintscontrolbuddy",
                        "textures/gui/controller_" + ControllerFamily.name(service.gamepadType()) + ".png");
                graphics.blit(texture, width / 2 - imageWidth / 2, 136,
                        width / 2 + imageWidth / 2, 136 + imageHeight, 0, 1, 0, 1);
            }
        }
        if (!lines.isEmpty()) {
            for (int i = 0; i < lines.size(); i++) {
                graphics.text(font, lines.get(i), 12, height - 42 - (lines.size() - 1 - i) * 9, color, true);
            }
        }
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
