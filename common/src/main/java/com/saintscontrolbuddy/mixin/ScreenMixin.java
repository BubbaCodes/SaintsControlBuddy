package com.saintscontrolbuddy.mixin;

import com.saintscontrolbuddy.input.ControllerService;
import com.saintscontrolbuddy.input.ControllerIcons;
import com.saintscontrolbuddy.input.ControllerLabels;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import com.saintscontrolbuddy.input.RecipeBookControls;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.lwjgl.sdl.SDLGamepad;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("TAIL"))
    private void saintscontrolbuddy$renderCursor(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
                                                  float delta, CallbackInfo ci) {
        ControllerService service = ControllerService.current();
        Screen screen = (Screen) (Object) this;
        if (service != null && service.controllerConnected() && !(screen instanceof com.saintscontrolbuddy.ui.ControllerScreen)) {
            Component hint = null;
            if (screen instanceof TitleScreen || screen instanceof PauseScreen) {
                hint = Component.translatable("screen.saintscontrolbuddy.hint.options",
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_NORTH));
            } else if (screen instanceof OptionsScreen) {
                hint = Component.translatable("screen.saintscontrolbuddy.hint.controls",
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_WEST));
            } else if (screen instanceof AbstractRecipeBookScreen<?> recipeScreen && RecipeBookControls.visible(recipeScreen)) {
                hint = Component.translatable("screen.saintscontrolbuddy.hint.recipes",
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_SHOULDER),
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER),
                        service.buttonLabel(com.saintscontrolbuddy.input.ControllerBindings.LEFT_TRIGGER),
                        service.buttonLabel(com.saintscontrolbuddy.input.ControllerBindings.RIGHT_TRIGGER),
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_LEFT_STICK),
                        ControllerLabels.icon(ControllerIcons.DPAD),
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_SOUTH),
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_WEST),
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_EAST));
            } else if (screen instanceof AbstractRecipeBookScreen<?>) {
                hint = Component.translatable("screen.saintscontrolbuddy.hint.crafting",
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_BACK),
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_SOUTH),
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_WEST),
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_NORTH),
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_EAST));
            } else if (screen instanceof AbstractContainerScreen<?>) {
                hint = Component.translatable("screen.saintscontrolbuddy.hint.inventory",
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_SOUTH),
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_WEST),
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_NORTH),
                        service.buttonLabel(SDLGamepad.SDL_GAMEPAD_BUTTON_EAST));
            }
            if (hint != null) {
                Font font = Minecraft.getInstance().font;
                List<FormattedCharSequence> lines = font.split(hint, Math.max(1, screen.width - 12));
                int hintWidth = lines.stream().mapToInt(font::width).max().orElse(0);
                graphics.nextStratum();
                graphics.fill(2, 2, Math.min(screen.width - 2, hintWidth + 10), 7 + lines.size() * 9, 0xC0000000);
                for (int i = 0; i < lines.size(); i++) {
                    graphics.text(font, lines.get(i), 6, 5 + i * 9, 0xFFFFFFFF, true);
                }
            }
        }
        if (service != null && service.virtualCursorVisible(screen)) {
            graphics.nextStratum();
            graphics.fill(mouseX - 1, mouseY - 5, mouseX + 2, mouseY + 6, 0xFF000000);
            graphics.fill(mouseX - 5, mouseY - 1, mouseX + 6, mouseY + 2, 0xFF000000);
            graphics.fill(mouseX, mouseY - 4, mouseX + 1, mouseY + 5, 0xFFFFFFFF);
            graphics.fill(mouseX - 4, mouseY, mouseX + 5, mouseY + 1, 0xFFFFFFFF);
        }
    }
}
