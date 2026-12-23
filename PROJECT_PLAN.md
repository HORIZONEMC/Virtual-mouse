# ZENX Virtual Mouse

Target: Minecraft Java 1.21.11, Fabric, Java 21.

## Requirements
- Y toggles virtual mouse mode.
- Show a visible cursor over utility mod screens.
- Allow cursor movement, clicking buttons, dragging sliders and scrolling.
- Restore normal gameplay controls when disabled.
- Keep overhead low for Android/Pojav launchers.
- Release input safely when closing a screen or losing focus.

## Implementation notes
Input method (touch drag versus directional keys) needs confirmation. Compatibility with third-party custom screens must be tested; not all screens expose the same input handling.
