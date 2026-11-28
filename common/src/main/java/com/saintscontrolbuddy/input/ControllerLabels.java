package com.saintscontrolbuddy.input;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;
import org.lwjgl.sdl.SDLGamepad;

public final class ControllerLabels {
    private static final FontDescription ICON_FONT =
            new FontDescription.Resource(Identifier.fromNamespaceAndPath("saintscontrolbuddy", "controller_icons"));

    private ControllerLabels() {
    }

    public static Component button(int binding, int type) {
        int icon = ControllerIcons.index(binding, type);
        if (icon >= 0) {
            return icon(icon);
        }
        String family = ControllerFamily.name(type);
        if (binding >= ControllerBindings.RAW_BUTTON_BASE) {
            return Component.translatable("screen.saintscontrolbuddy.raw_button", binding - ControllerBindings.RAW_BUTTON_BASE + 1);
        }
        String key = switch (binding) {
            case SDLGamepad.SDL_GAMEPAD_BUTTON_SOUTH -> "south";
            case SDLGamepad.SDL_GAMEPAD_BUTTON_EAST -> "east";
            case SDLGamepad.SDL_GAMEPAD_BUTTON_WEST -> "west";
            case SDLGamepad.SDL_GAMEPAD_BUTTON_NORTH -> "north";
            case SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_SHOULDER -> "left_shoulder";
            case SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER -> "right_shoulder";
            case SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_STICK -> "left_stick_click";
            case SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_STICK -> "right_stick_click";
            case SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_UP -> "dpad_up";
            case SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_DOWN -> "dpad_down";
            case SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_LEFT -> "dpad_left";
            case SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_RIGHT -> "dpad_right";
            case SDLGamepad.SDL_GAMEPAD_BUTTON_START -> "start";
            case SDLGamepad.SDL_GAMEPAD_BUTTON_BACK -> "back";
            case ControllerBindings.RIGHT_TRIGGER -> "right_trigger";
            case ControllerBindings.LEFT_TRIGGER -> "left_trigger";
            default -> null;
        };
        if (key == null) {
            String sdlName = SDLGamepad.SDL_GetGamepadStringForButton(binding);
            return Component.literal(sdlName == null ? Integer.toString(binding) : sdlName.replace('_', ' '));
        }
        if (key.startsWith("dpad_")) {
            return Component.translatable("controller.saintscontrolbuddy.label." + key);
        }
        return Component.translatable("controller.saintscontrolbuddy.label." + family + "." + key);
    }

    public static Component icon(int index) {
        return Component.literal(ControllerIcons.glyph(index))
                .withStyle(style -> style.withFont(ICON_FONT).withColor(0xFFFFFF));
    }
}
