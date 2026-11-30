package com.saintscontrolbuddy.input;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

final class GameplayBindings {
    private static final int CHORD_DELAY_TICKS = 4;
    private final Map<ControllerAction, Integer> heldTicks = new EnumMap<>(ControllerAction.class);
    private final Set<ControllerAction> suppressed = EnumSet.noneOf(ControllerAction.class);
    private final Set<ControllerAction> previousPhysical = EnumSet.noneOf(ControllerAction.class);

    Set<ControllerAction> resolve(ControllerBindings bindings, Set<Integer> inputs) {
        Set<ControllerAction> active = EnumSet.noneOf(ControllerAction.class);
        Set<Integer> chordInputs = new java.util.HashSet<>();
        for (ControllerAction action : ControllerAction.values()) {
            if (bindings.modifier(action) != ControllerBindings.NO_MODIFIER && bindings.pressed(action, inputs)) {
                active.add(action);
                chordInputs.add(bindings.get(action));
                chordInputs.add(bindings.modifier(action));
            }
        }
        for (ControllerAction action : ControllerAction.values()) {
            if (bindings.modifier(action) != ControllerBindings.NO_MODIFIER) {
                continue;
            }
            int button = bindings.get(action);
            boolean pressed = inputs.contains(button);
            boolean wasPressed = previousPhysical.contains(action);
            if (pressed) {
                previousPhysical.add(action);
                if (chordInputs.contains(button)) {
                    suppressed.add(action);
                }
                int ticks = heldTicks.merge(action, 1, Integer::sum);
                if (!suppressed.contains(action)
                        && (!participatesInChord(bindings, button) || ticks > CHORD_DELAY_TICKS)) {
                    active.add(action);
                }
            } else {
                if (wasPressed && !suppressed.contains(action)
                        && participatesInChord(bindings, button)
                        && heldTicks.getOrDefault(action, 0) <= CHORD_DELAY_TICKS) {
                    active.add(action);
                }
                previousPhysical.remove(action);
                heldTicks.remove(action);
                suppressed.remove(action);
            }
        }
        return active;
    }

    private boolean participatesInChord(ControllerBindings bindings, int button) {
        for (ControllerAction action : ControllerAction.values()) {
            if (bindings.modifier(action) != ControllerBindings.NO_MODIFIER
                    && (bindings.get(action) == button || bindings.modifier(action) == button)) {
                return true;
            }
        }
        return false;
    }

    void clear() {
        heldTicks.clear();
        suppressed.clear();
        previousPhysical.clear();
    }
}
