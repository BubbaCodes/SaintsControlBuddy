package com.saintscontrolbuddy.mixin;

import com.saintscontrolbuddy.input.ControllerService;
import com.saintscontrolbuddy.input.RainbowBlockOutline;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelRenderer.class)
public abstract class BlockOutlineMixin {
    @WrapOperation(method = "submitBlockOutline", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;submitHitOutline(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/state/level/BlockOutlineRenderState;IFZ)V",
            ordinal = 1))
    private void saintscontrolbuddy$rainbowOutline(LevelRenderer renderer, PoseStack pose,
            SubmitNodeCollector collector, RenderType type, BlockOutlineRenderState state,
            int color, float width, boolean translucent, Operation<Void> original) {
        ControllerService service = ControllerService.current();
        if (service == null || !service.rainbowBlockOutline() || SharedConstants.DEBUG_SHAPES) {
            original.call(renderer, pose, collector, type, state, color, width, translucent);
            return;
        }
        long timeNanos = System.nanoTime();
        collector.submitCustomGeometry(pose, type,
                (savedPose, vertices) -> RainbowBlockOutline.render(state.shape(), savedPose, vertices, width, timeNanos));
    }
}
