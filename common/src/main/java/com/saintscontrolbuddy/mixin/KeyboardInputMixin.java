package com.saintscontrolbuddy.mixin;

import com.saintscontrolbuddy.input.ControllerService;
import com.saintscontrolbuddy.input.ControllerMath;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends ClientInput {
    @Inject(method = "tick", at = @At("TAIL"))
    private void saintscontrolbuddy$movement(CallbackInfo ci) {
        ControllerService service = ControllerService.current();
        if (service == null || service.moveX() == 0 && service.moveY() == 0) {
            return;
        }
        float[] movement = ControllerMath.movement(moveVector.x, moveVector.y, service.moveX(), service.moveY());
        float left = movement[0];
        float forward = movement[1];
        moveVector = new Vec2(left, forward);
        keyPresses = new Input(forward > 0, forward < 0, left > 0, left < 0,
                keyPresses.jump(), keyPresses.shift(), keyPresses.sprint());
    }
}
