package com.saintscontrolbuddy.mixin;

import com.saintscontrolbuddy.input.ControllerService;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
    @Shadow
    public abstract String getName();

    @Inject(method = "isDown", at = @At("RETURN"), cancellable = true)
    private void saintscontrolbuddy$controllerDown(CallbackInfoReturnable<Boolean> result) {
        ControllerService service = ControllerService.current();
        if (service != null && service.down(getName())) {
            result.setReturnValue(true);
        }
    }

    @Inject(method = "consumeClick", at = @At("RETURN"), cancellable = true)
    private void saintscontrolbuddy$controllerClick(CallbackInfoReturnable<Boolean> result) {
        ControllerService service = ControllerService.current();
        if (!result.getReturnValue() && service != null && service.consume(getName())) {
            result.setReturnValue(true);
        }
    }
}
