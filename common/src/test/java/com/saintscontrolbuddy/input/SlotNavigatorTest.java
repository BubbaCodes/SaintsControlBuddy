package com.saintscontrolbuddy.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class SlotNavigatorTest {
    private static final SlotNavigator.Point TOP_LEFT = new SlotNavigator.Point(20, 20);
    private static final SlotNavigator.Point TOP_RIGHT = new SlotNavigator.Point(38, 20);
    private static final SlotNavigator.Point BOTTOM_LEFT = new SlotNavigator.Point(20, 38);
    private static final SlotNavigator.Point BOTTOM_RIGHT = new SlotNavigator.Point(38, 38);
    private static final List<SlotNavigator.Point> GRID = List.of(TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT);

    @Test
    void selectsNearestSlotWhenCursorIsOutsideTheGrid() {
        assertEquals(TOP_LEFT, SlotNavigator.next(GRID, 0, 0, 1, 0));
        assertEquals(BOTTOM_RIGHT, SlotNavigator.next(GRID, 80, 80, -1, 0));
    }

    @Test
    void movesInTheRequestedDirectionAndStaysAtAnEdge() {
        assertEquals(TOP_RIGHT, SlotNavigator.next(GRID, 20, 20, 1, 0));
        assertEquals(BOTTOM_LEFT, SlotNavigator.next(GRID, 20, 20, 0, 1));
        assertEquals(TOP_LEFT, SlotNavigator.next(GRID, 38, 20, -1, 0));
        assertNull(SlotNavigator.next(GRID, 20, 20, -1, 0));
        assertNull(SlotNavigator.next(List.of(), 20, 20, 1, 0));
    }

    @Test
    void favorsAlignedSlotsAndHandlesIrregularLayouts() {
        List<SlotNavigator.Point> irregular = List.of(
                new SlotNavigator.Point(20, 20),
                new SlotNavigator.Point(38, 38),
                new SlotNavigator.Point(56, 20));
        assertEquals(new SlotNavigator.Point(56, 20), SlotNavigator.next(irregular, 20, 20, 1, 0));
        assertEquals(new SlotNavigator.Point(38, 38), SlotNavigator.next(irregular, 20, 20, 0, 1));
    }

    @Test
    void cyclesRecipeTabsAndHandlesHiddenSelection() {
        assertEquals(1, SlotNavigator.cyclicIndex(0, 3, 1));
        assertEquals(0, SlotNavigator.cyclicIndex(2, 3, 1));
        assertEquals(2, SlotNavigator.cyclicIndex(0, 3, -1));
        assertEquals(0, SlotNavigator.cyclicIndex(-1, 3, 1));
        assertEquals(2, SlotNavigator.cyclicIndex(-1, 3, -1));
        assertThrows(IllegalArgumentException.class, () -> SlotNavigator.cyclicIndex(0, 0, 1));
    }

    @Test
    void navigatesSparseRecipeGridAndVariantOverlay() {
        List<SlotNavigator.Point> recipes = List.of(
                new SlotNavigator.Point(12, 12), new SlotNavigator.Point(37, 12),
                new SlotNavigator.Point(62, 12), new SlotNavigator.Point(12, 37));
        assertEquals(recipes.get(1), SlotNavigator.next(recipes, 12, 12, 1, 0));
        assertEquals(recipes.get(3), SlotNavigator.next(recipes, 12, 12, 0, 1));
        assertNull(SlotNavigator.next(recipes, 62, 12, 1, 0));
        assertEquals(recipes.get(0), SlotNavigator.next(recipes, 0, 0, 0, 0));
    }
}
