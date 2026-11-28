package com.saintscontrolbuddy.mixin;

import java.util.List;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookPage;
import net.minecraft.client.gui.screens.recipebook.RecipeBookTabButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RecipeBookComponent.class)
public interface RecipeBookAccessor {
    @Accessor("tabButtons")
    List<RecipeBookTabButton> saintscontrolbuddy$tabs();

    @Accessor("selectedTab")
    RecipeBookTabButton saintscontrolbuddy$selectedTab();

    @Accessor("filterButton")
    CycleButton<Boolean> saintscontrolbuddy$filter();

    @Accessor("recipeBookPage")
    RecipeBookPage saintscontrolbuddy$page();
}
