package com.saintscontrolbuddy.mixin;

import com.saintscontrolbuddy.input.ControllerAction;
import com.saintscontrolbuddy.input.ControllerService;
import com.saintscontrolbuddy.input.ControllerIcons;
import com.saintscontrolbuddy.input.ControllerLabels;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.client.gui.components.toasts.TutorialToast;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TutorialToast.class)
public abstract class TutorialToastMixin {
    @Shadow @Final private List<FormattedCharSequence> lines;
    @Unique private Component saintscontrolbuddy$title;
    @Unique private Component saintscontrolbuddy$message;
    @Unique private String saintscontrolbuddy$lastText;
    @Unique private boolean saintscontrolbuddy$controllerPrompt;

    @Inject(method = "<init>(Lnet/minecraft/client/gui/Font;Lnet/minecraft/client/gui/components/toasts/TutorialToast$Icons;Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/Component;ZI)V", at = @At("TAIL"))
    private void saintscontrolbuddy$rememberText(Font font, TutorialToast.Icons icon, Component title,
                                                  Component message, boolean progressable, int duration, CallbackInfo ci) {
        saintscontrolbuddy$title = title;
        saintscontrolbuddy$message = message;
    }

    @Inject(method = "update", at = @At("HEAD"))
    private void saintscontrolbuddy$updateText(ToastManager manager, long elapsed, CallbackInfo ci) {
        ControllerService service = ControllerService.current();
        Component title = saintscontrolbuddy$title;
        Component message = saintscontrolbuddy$message;
        saintscontrolbuddy$controllerPrompt = false;
        if (service != null && service.controllerConnected() && title.getContents() instanceof TranslatableContents contents) {
            switch (contents.getKey()) {
                case "tutorial.move.title" -> {
                    title = Component.translatable("tutorial.saintscontrolbuddy.move.title");
                    message = Component.translatable("tutorial.saintscontrolbuddy.move.description", service.actionLabel(ControllerAction.JUMP));
                    saintscontrolbuddy$controllerPrompt = true;
                }
                case "tutorial.look.title" -> {
                    title = Component.translatable("tutorial.saintscontrolbuddy.look.title");
                    message = Component.translatable("tutorial.saintscontrolbuddy.look.description");
                    saintscontrolbuddy$controllerPrompt = true;
                }
                case "tutorial.open_inventory.title" ->
                        message = Component.translatable("tutorial.saintscontrolbuddy.inventory", service.actionLabel(ControllerAction.INVENTORY));
                case "tutorial.punch_tree.title" ->
                        message = Component.translatable("tutorial.saintscontrolbuddy.attack", service.actionLabel(ControllerAction.ATTACK));
                default -> { }
            }
        }
        String text = title.getString() + "\n" + (message == null ? "" : message.getString());
        if (!text.equals(saintscontrolbuddy$lastText)) {
            Font font = Minecraft.getInstance().font;
            lines.clear();
            lines.addAll(font.split(title.copy().withColor(-11534256), 126));
            if (message != null) {
                lines.addAll(font.split(message, 126));
            }
            saintscontrolbuddy$lastText = text;
        }
    }

    @Redirect(method = "extractRenderState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/toasts/TutorialToast$Icons;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V"))
    private void saintscontrolbuddy$controllerIcon(TutorialToast.Icons icon, GuiGraphicsExtractor graphics, int x, int y) {
        if (saintscontrolbuddy$controllerPrompt) {
            int stick = icon == TutorialToast.Icons.MOVEMENT_KEYS ? ControllerIcons.LEFT_STICK : ControllerIcons.RIGHT_STICK;
            graphics.text(Minecraft.getInstance().font, ControllerLabels.icon(stick), x + 3, y + 6, 0xFFFFFFFF, false);
        } else {
            icon.extractRenderState(graphics, x, y);
        }
    }
}
