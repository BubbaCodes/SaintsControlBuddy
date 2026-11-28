package com.saintscontrolbuddy.neoforge.mixin;

import com.saintscontrolbuddy.input.ControllerService;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.ToggleKeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ToggleKeyMapping.class)
public abstract class ToggleKeyMappingMixin extends KeyMapping {
    protected ToggleKeyMappingMixin(String name, int key, KeyMapping.Category category) {
        super(name, key, category);
    }

    @Inject(method = "isDown", at = @At("RETURN"), cancellable = true)
    private void saintscontrolbuddy$controllerDown(CallbackInfoReturnable<Boolean> result) {
        ControllerService service = ControllerService.current();
        if (service != null && service.down(getName())) {
            result.setReturnValue(true);
        }
    }
}
