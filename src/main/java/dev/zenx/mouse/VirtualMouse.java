package dev.zenx.mouse;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import org.lwjgl.glfw.GLFW;

public final class VirtualMouse implements ClientModInitializer {
    private static boolean enabled;
    private static boolean lastY;
    private static double cursorX, cursorY;
    private static final int STEP = 8;
    private static final int BUTTON = 18;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            long handle = client.getWindow().handle();
            boolean pressed = GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_Y) == GLFW.GLFW_PRESS;
            if (pressed && !lastY && client.screen != null) {
                enabled = !enabled;
                cursorX = client.screen.width / 2.0;
                cursorY = client.screen.height / 2.0;
            }
            lastY = pressed;
            if (client.screen == null) enabled = false;
            if (client.screen != null) {
                cursorX = clamp(cursorX, 0, client.screen.width - 1);
                cursorY = clamp(cursorY, 0, client.screen.height - 1);
            }
        });

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            ScreenMouseEvents.allowMouseClick(screen).register((s, event) -> {
                if (!enabled) return true;
                double tx = event.x(), ty = event.y();
                int direction = arrowAt(s, tx, ty);
                if (direction != 0) {
                    move(direction, s);
                    return false;
                }
                s.mouseClicked(new MouseButtonEvent(cursorX, cursorY, event.buttonInfo()), false);
                return false;
            });
            ScreenMouseEvents.allowMouseRelease(screen).register((s, event) -> {
                if (!enabled) return true;
                s.mouseReleased(new MouseButtonEvent(cursorX, cursorY, event.buttonInfo()));
                return false;
            });
            ScreenEvents.afterRender(screen).register((s, graphics, mouseX, mouseY, tickDelta) -> {
                if (enabled) render(client, s, graphics);
            });
        });
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    // Direction: 1 left, 2 right, 3 up, 4 down.
    private static int arrowAt(Screen screen, double x, double y) {
        int cx = screen.width - 58;
        int cy = screen.height - 58;
        if (inside(x, y, cx - 22, cy)) return 1;
        if (inside(x, y, cx + 22, cy)) return 2;
        if (inside(x, y, cx, cy - 22)) return 3;
        if (inside(x, y, cx, cy + 22)) return 4;
        return 0;
    }

    private static boolean inside(double x, double y, int cx, int cy) {
        return Math.abs(x - cx) <= BUTTON && Math.abs(y - cy) <= BUTTON;
    }

    private static void move(int direction, Screen screen) {
        switch (direction) {
            case 1 -> cursorX -= STEP;
            case 2 -> cursorX += STEP;
            case 3 -> cursorY -= STEP;
            case 4 -> cursorY += STEP;
        }
        cursorX = clamp(cursorX, 0, screen.width - 1);
        cursorY = clamp(cursorY, 0, screen.height - 1);
    }

    private static void render(Minecraft client, Screen screen, GuiGraphics g) {
        int cx = screen.width - 58;
        int cy = screen.height - 58;
        drawButton(client, g, cx - 22, cy, "<");
        drawButton(client, g, cx + 22, cy, ">");
        drawButton(client, g, cx, cy - 22, "^");
        drawButton(client, g, cx, cy + 22, "v");
        int x = (int) cursorX, y = (int) cursorY;
        g.fill(x - 6, y, x + 7, y + 2, 0xFFFFFFFF);
        g.fill(x, y - 6, x + 2, y + 7, 0xFFFFFFFF);
        g.drawString(client.font, "ZENX MOUSE", 6, 6, 0xFFE0C4FF, true);
    }

    private static void drawButton(Minecraft client, GuiGraphics g, int x, int y, String label) {
        g.fill(x - BUTTON, y - BUTTON, x + BUTTON, y + BUTTON, 0xD0201630);
        g.fill(x - BUTTON, y - BUTTON, x + BUTTON, y + BUTTON, 0xFF9B59D0);
        g.drawString(client.font, label, x - 3, y - 4, 0xFFFFFFFF, false);
    }
}
