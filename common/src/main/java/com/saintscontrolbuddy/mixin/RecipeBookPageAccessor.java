package com.saintscontrolbuddy.mixin;

import java.util.List;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraft.client.gui.screens.recipebook.RecipeButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RecipeBookPage.class)
public interface RecipeBookPageAccessor {
    @Accessor("buttons")
    List<RecipeButton> saintscontrolbuddy$buttons();

    @Accessor("forwardButton")
    ImageButton saintscontrolbuddy$forward();

    @Accessor("backButton")
    ImageButton saintscontrolbuddy$back();

    @Accessor("overlay")
    OverlayRecipeComponent saintscontrolbuddy$overlay();
}
