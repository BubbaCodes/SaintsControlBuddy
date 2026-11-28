package com.saintscontrolbuddy.input;

import com.saintscontrolbuddy.mixin.RecipeBookAccessor;
import com.saintscontrolbuddy.mixin.RecipeBookPageAccessor;
import com.saintscontrolbuddy.mixin.RecipeBookScreenAccessor;
import com.saintscontrolbuddy.mixin.RecipeOverlayAccessor;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.OverlayRecipeComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeBookTabButton;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class RecipeBookControls {
    private static final Logger LOG = LoggerFactory.getLogger("SaintsControlBuddy");

    private RecipeBookControls() {
    }

    public static boolean visible(AbstractRecipeBookScreen<?> screen) {
        return book(screen).isVisible();
    }

    public static void toggle(AbstractRecipeBookScreen<?> screen) {
        ScreenPosition position = ((RecipeBookScreenAccessor) screen).saintscontrolbuddy$recipeBookButtonPosition();
        for (var child : screen.children()) {
            if (child instanceof ImageButton button && button.getX() == position.x() && button.getY() == position.y()) {
                button.onPress(new MouseButtonEvent(position.x() + 10, position.y() + 9, new MouseButtonInfo(1, 0)));
                return;
            }
        }
        LOG.error("Could not find the recipe book button on {}", screen.getClass().getName());
    }

    public static void move(Minecraft client, AbstractRecipeBookScreen<?> screen, VirtualCursor cursor, int dx, int dy) {
        RecipeBookPageAccessor page = page(screen);
        OverlayRecipeComponent overlay = page.saintscontrolbuddy$overlay();
        List<? extends AbstractWidget> widgets = overlay.isVisible()
                ? ((RecipeOverlayAccessor) overlay).saintscontrolbuddy$buttons() : page.saintscontrolbuddy$buttons();
        List<SlotNavigator.Point> points = widgets.stream().filter(widget -> widget.visible && widget.active)
                .map(widget -> new SlotNavigator.Point(widget.getX() + widget.getWidth() / 2,
                        widget.getY() + widget.getHeight() / 2)).toList();
        cursor.snapToPoints(client, screen, points, dx, dy);
    }

    public static void category(Minecraft client, AbstractRecipeBookScreen<?> screen, VirtualCursor cursor, int direction) {
        RecipeBookAccessor book = (RecipeBookAccessor) book(screen);
        List<RecipeBookTabButton> tabs = book.saintscontrolbuddy$tabs().stream()
                .filter(tab -> tab.visible && tab.active).toList();
        if (tabs.isEmpty()) {
            return;
        }
        int current = tabs.indexOf(book.saintscontrolbuddy$selectedTab());
        int next = SlotNavigator.cyclicIndex(current, tabs.size(), direction);
        closeOverlay(screen);
        click(screen, tabs.get(next));
        move(client, screen, cursor, 0, 0);
    }

    public static void page(Minecraft client, AbstractRecipeBookScreen<?> screen, VirtualCursor cursor, int direction) {
        RecipeBookPageAccessor page = page(screen);
        AbstractWidget button = direction < 0 ? page.saintscontrolbuddy$back() : page.saintscontrolbuddy$forward();
        if (button != null && button.visible && button.active) {
            closeOverlay(screen);
            click(screen, button);
            move(client, screen, cursor, 0, 0);
        }
    }

    public static void filter(Minecraft client, AbstractRecipeBookScreen<?> screen, VirtualCursor cursor) {
        closeOverlay(screen);
        click(screen, ((RecipeBookAccessor) book(screen)).saintscontrolbuddy$filter());
        move(client, screen, cursor, 0, 0);
    }

    public static boolean closeOverlay(AbstractRecipeBookScreen<?> screen) {
        OverlayRecipeComponent overlay = page(screen).saintscontrolbuddy$overlay();
        if (!overlay.isVisible()) {
            return false;
        }
        overlay.setVisible(false);
        return true;
    }

    private static void click(AbstractRecipeBookScreen<?> screen, AbstractWidget widget) {
        if (widget != null && widget.visible && widget.active) {
            MouseButtonEvent event = new MouseButtonEvent(widget.getX() + widget.getWidth() / 2.0,
                    widget.getY() + widget.getHeight() / 2.0, new MouseButtonInfo(1, 0));
            book(screen).mouseClicked(event, false);
        }
    }

    private static RecipeBookComponent<?> book(AbstractRecipeBookScreen<?> screen) {
        return ((RecipeBookScreenAccessor) screen).saintscontrolbuddy$recipeBook();
    }

    private static RecipeBookPageAccessor page(AbstractRecipeBookScreen<?> screen) {
        return (RecipeBookPageAccessor) ((RecipeBookAccessor) book(screen)).saintscontrolbuddy$page();
    }
}
