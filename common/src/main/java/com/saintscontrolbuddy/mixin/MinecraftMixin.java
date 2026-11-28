package com.saintscontrolbuddy.mixin;

import com.saintscontrolbuddy.ui.ControllerScreen;
import com.saintscontrolbuddy.input.ControllerService;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import java.nio.ByteBuffer;
import org.lwjgl.sdl.SDLKeyboard;
import org.lwjgl.sdl.SDLScancode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Unique
    private boolean saintscontrolbuddy$menuKeyDown;

    @Inject(method = "tick", at = @At("HEAD"))
    private void saintscontrolbuddy$pollController(CallbackInfo ci) {
        Minecraft client = (Minecraft) (Object) this;
        ControllerService.get(client).tick(client);
    }

    @Inject(method = "runTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/MouseHandler;handleAccumulatedMovement()V", shift = At.Shift.AFTER))
    private void saintscontrolbuddy$updateLook(boolean advanceGameTime, CallbackInfo ci) {
        ControllerService service = ControllerService.current();
        if (service != null) {
            service.updateLook((Minecraft) (Object) this);
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void saintscontrolbuddy$openMenu(CallbackInfo ci) {
        Minecraft client = (Minecraft) (Object) this;
        ByteBuffer keys = SDLKeyboard.SDL_GetKeyboardState();
        boolean pressed = keys != null && keys.limit() > SDLScancode.SDL_SCANCODE_F8
                && keys.get(SDLScancode.SDL_SCANCODE_F8) != 0;
        if (client.isWindowActive() && pressed && !saintscontrolbuddy$menuKeyDown) {
            Screen current = client.gui.screen();
            if (!(current instanceof ControllerScreen)) {
                client.gui.setScreen(new ControllerScreen(current));
            }
        }
        saintscontrolbuddy$menuKeyDown = pressed;
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void saintscontrolbuddy$shutdown(CallbackInfo ci) {
        ControllerService service = ControllerService.current();
        if (service != null) {
            service.close();
        }
    }
}
