package com.saintscontrolbuddy.mixin;

import com.saintscontrolbuddy.input.ControllerService;
import com.saintscontrolbuddy.ui.ControllerScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AccessibilityOptionsScreen.class)
public abstract class AccessibilityOptionsMixin {
    @Inject(method = "addOptions", at = @At("TAIL"))
    private void saintscontrolbuddy$addRainbowOutline(CallbackInfo ci) {
        ControllerService service = ControllerService.get(Minecraft.getInstance());
        ((OptionsSubScreenAccessor) this).saintscontrolbuddy$list()
                .addBig(ControllerScreen.rainbowOutlineButton(service).build());
    }
}
