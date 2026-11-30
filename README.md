# Saint's Control Buddy

An independent, early-development controller mod for Minecraft Java 26.3 on
Fabric and NeoForge. The initial layout is inspired by Bedrock controller
controls. It does not depend on Controlify.

## Controller setup

Connect an SDL-recognized gamepad and press **F8** to open the settings screen.
When an enabled controller is connected, Minecraft's **Options > Controls**
opens controller settings instead; the controller menu includes a **Keyboard
and mouse settings** button to keep the original controls accessible. Without
an enabled controller, Minecraft's Controls menu remains unchanged.
The screen selects a connected controller or the first available controller
automatically, and adjusts controller enablement, stick deadzone, look
sensitivity and vertical inversion. The shoulder buttons switch between the
Controller, Input Settings and Button Mappings sections. On Input Settings
and Button Mappings, the left and right triggers select the previous and next
page. Open **Button mappings** and select an
action, release all buttons, then press the desired button or trigger. Select
**Combo** on the mappings page to bind two buttons: press and release the
first, then press the second. Select **Single** for one-button bindings.
Stick clicks (L3 and R3) can also be mapped. When a button is part of a
combination, its individual action waits briefly to allow the combination;
a quick tap still triggers the individual action. The
settings and bindings are shared across controllers and stored in
`config/saintscontrolbuddy.properties`. Controller selection is session-only.
The Controller section shows an illustration for the currently active SDL
controller family (or a generic gamepad when its family is unknown). It does not
identify the exact controller model; illustrations can be regenerated with
`java tools/GenerateControllerImages.java`.

In **Input Settings**, movement sensitivity and virtual cursor speed can be
adjusted independently from 25% to 200% in 25% steps; both default to 100%.
Movement sensitivity scales the left stick after the deadzone, capped at full
movement. It does not change keyboard movement or menu navigation. Cursor
speed affects both sticks when they move the virtual cursor; D-pad slot
snapping is unchanged. Look sensitivity remains a separate setting.
Right-stick look is updated per rendered frame and uses elapsed time; at the
default look sensitivity of 8, full stick deflection turns approximately 144
degrees per second. Increase or decrease look sensitivity to adjust that rate.

The initial gameplay bindings use physical positions rather than printed
letters, so the bottom face button is Xbox A, PlayStation Cross or Switch B:

| Action | Default |
| --- | --- |
| Move / look | Left / right stick |
| Jump / sneak | Bottom / right face button |
| Inventory | Top face button |
| Attack / use | Right / left trigger |
| Sprint | Left stick click |
| Previous / next hotbar slot | Left / right shoulder |
| Perspective / drop / chat | D-pad up / down / right |
| VoxelMap world map (when installed) | D-pad left |
| Xaero's World Map (when installed) | View / Share / Minus |
| Pause | Start / Menu |

The second **Input Settings** page includes Minecraft's Sneak, Sprint,
Attack/Destroy and Use Item/Place Block Hold/Toggle options. These settings are
shared with keyboard and mouse controls and apply to controller bindings too.
Toggled controller attack and use are released when a screen opens, the window
loses focus, or the controller is disconnected or disabled. The settings screen displays SDL's
controller type and face-button labels where available. Supported Xbox,
PlayStation, Switch and other gamepads depend on SDL's device mappings and the
operating system.

The optional **Rainbow block outline** in Minecraft's Accessibility Settings
and the second controller Input Settings page adds a multicolored rainbow
that moves around the targeted block's outline over eight seconds. It is off by default and
works with keyboard and mouse as well as a controller. Minecraft's high-contrast
outline backing remains available.

Independently reported extra buttons can be bound using the raw-button input.
A paddle that duplicates another button cannot be distinguished by the mod.
For example, the Nacon Revolution X Unlimited's PC software can assign keyboard
keys to shortcuts; those can be assigned through Minecraft's keyboard controls.
Availability depends on the controller, firmware, connection mode and driver.

## Inventory and screen controls

- In inventories and containers, use the D-pad to move between visible slots,
  or either stick to move the cursor freely.
- On other screens, the right stick moves the virtual cursor; the D-pad and
  left stick continue to navigate focused controls.
- On the Create New World screen, the left and right shoulder buttons switch
  between the Game, World and More tabs.
- The bottom face button (Xbox A / PlayStation Cross / Switch B) clicks or
  holds the left mouse button. The left face button (X / Square / Y) clicks or
  holds the right mouse button. In inventories, the top face button (Y /
  Triangle / X) quick-moves a stack. Hold a click while moving to drag.
- The right face button (B / Circle / A) or Start closes or goes back. Moving,
  clicking, or scrolling a physical mouse returns control to the mouse.

The virtual cursor appears as a crosshair. These screen controls currently use
fixed physical button positions and are separate from gameplay remapping.
Controller input hides the system mouse cursor in menus, including when
navigating focused buttons. Keyboard presses or physical mouse movement,
clicks, or scrolling restore the system cursor and hide the controller
crosshair. Using the controller again switches back. During gameplay,
Minecraft keeps its normal captured-mouse behavior.
Laptop trackpad movement, taps/clicks and scrolling are handled as mouse input
when reported by the operating system.

With VoxelMap Updated or Xaero's World Map installed for Minecraft 26.3,
their separate world map bindings open their respective maps and can be
changed in Button Mappings. On either world map, use the left stick to pan
and hold the left shoulder while moving the right stick up or down to zoom.
On VoxelMap, the triggers also zoom. Use the right stick alone to move the
cursor. Use the bottom and left face buttons to click and open map context
menus; the right face button goes back. The D-pad navigates screen controls.
VoxelMap panning uses Minecraft's current movement key bindings, which must be
keyboard keys. Xaero's map pans by dragging from the center with the cursor.
Waypoint names and coordinate entry still require a keyboard. If a
default map shortcut conflicts with an existing custom binding, rebind it.

In VoxelMap Options, the shoulder buttons switch categories and the D-pad
moves among the selected category's options, scrolling as needed. Use the
bottom face button to activate an option; use left or right to adjust a
focused slider. Key-binding capture and text fields still require
a keyboard.

In Xaero's Minimap and World Map settings, the shoulder buttons change pages and the D-pad
moves among controls. Use the bottom face button to activate a control or cycle
a profile selector, and left or right to adjust a focused slider. The virtual
cursor remains available for other screens; searching and text entry require
a keyboard.

In the inventory, crafting table and other vanilla recipe-book screens, press
View / Share / Minus (the controller's back button) to open or close the recipe
book. While it is open, the D-pad navigates recipes, the bottom face button
selects one, and the left face button opens recipe variants where available.
Shoulders switch categories, triggers turn pages, and left stick click toggles
the craftable filter. The right face button closes a variant list or the recipe
book; close the book to resume D-pad inventory-slot navigation. The virtual
cursor remains available. Searching still requires a keyboard.

Menu and tutorial prompts use button icons for the detected Xbox, PlayStation
or Switch controller family; unknown types and unmapped extra buttons use text
labels. Button mappings also show the detected family's icons. Icon artwork is
original and can be regenerated with `java tools/GenerateControllerIcons.java`
from the project root. On the title and pause screens, the top face
button opens Options. In Options, the left face button opens controller settings.
Inventory prompts show the available item actions. Minecraft's movement, look,
inventory and attack tutorial messages show controller instructions and respect
the current gameplay bindings while a controller is connected.

## Current limitations

- This is a preview, not full Bedrock parity. Stick directions and menu
  navigation cannot yet be remapped, and there is no per-controller profile.
- Prompts cover the title, pause, options and inventory screens, and the movement,
  look, inventory and attack tutorials; they do not cover every Minecraft or
  modded screen. There is no on-screen keyboard, so text still requires one.
  Some modded screens may not handle simulated mouse or keyboard events.
- Only SDL-recognized gamepads are selectable. SDL-exposed raw buttons on those
  gamepads can be mapped, but raw-only joysticks are not supported.
- A manually selected device must be selected again after reconnecting.
- Controller gameplay and inventory interactions on physical devices, USB and
  wireless connections have not yet been validated. Test on a copy of a world
  before relying on the mod.

## Building and tests

Install JDK 25 and set `JAVA_HOME`, then run:

```shell
./gradlew :common:test :fabric:build :neoforge:build
```

On Windows, use `gradlew.bat` instead of `./gradlew`. The loader-specific JARs
are generated under `fabric/build/libs` and `neoforge/build/libs`.

The build is based on the CC0-licensed
[MultiLoader Template](https://github.com/jaredlll08/MultiLoader-Template)
for Minecraft 26.3. `TEMPLATE-LICENSE` contains the template's CC0 dedication.
No distribution license has been selected for the new project's original code.
