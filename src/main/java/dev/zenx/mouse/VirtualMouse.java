package dev.zenx.mouse;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;

public final class VirtualMouse implements ClientModInitializer {
    private boolean enabled, lastY, lastLeft;
    private double x, y;
    private int width, height;

    @Override public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            long window = mc.getWindow().getWindow();
            boolean key = GLFW.glfwGetKey(window, GLFW.GLFW_KEY_Y) == GLFW.GLFW_PRESS;
            if (key && !lastY && mc.screen != null) {
                enabled = !enabled;
                x = mc.screen.width / 2.0;
                y = mc.screen.height / 2.0;
            }
            lastY = key;
            if (mc.screen == null) { enabled = false; lastLeft = false; return; }
            if (!enabled) return;
            width = mc.screen.width; height = mc.screen.height;
            double[] mx = new double[1], my = new double[1];
            GLFW.glfwGetCursorPos(window, mx, my);
            int[] ww = new int[1], hh = new int[1];
            GLFW.glfwGetWindowSize(window, ww, hh);
            if (ww[0] <= 0 || hh[0] <= 0) return;
            double px = mx[0] * width / ww[0], py = my[0] * height / hh[0];
            boolean left = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
            if (left) {
                int dx = 0, dy = 0;
                if (inside(px, py, 20, height-45)) dx = -1;
                if (inside(px, py, 60, height-45)) dx = 1;
                if (inside(px, py, 40, height-65)) dy = -1;
                if (inside(px, py, 40, height-25)) dy = 1;
                if (dx != 0 || dy != 0) {
                    x = Math.max(0, Math.min(width-1, x + dx*5));
                    y = Math.max(0, Math.min(height-1, y + dy*5));
                }
            }
            lastLeft = left;
        });
        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) ->
            ScreenEvents.afterRender(screen).register((s, g, mx, my, delta) -> {
                if (enabled) draw(mc, s, g);
            }));
    }

    private boolean inside(double x, double y, int cx, int cy) {
        return Math.abs(x-cx) <= 10 && Math.abs(y-cy) <= 10;
    }
    private void draw(Minecraft mc, Screen s, GuiGraphics g) {
        button(mc,g,20,s.height-45,"<"); button(mc,g,60,s.height-45,">");
        button(mc,g,40,s.height-65,"^"); button(mc,g,40,s.height-25,"v");
        int a=(int)x, b=(int)y;
        g.fill(a-5,b,a+6,b+1,0xFFFFFFFF);
        g.fill(a,b-5,a+1,b+6,0xFFFFFFFF);
    }
    private void button(Minecraft mc, GuiGraphics g, int x, int y, String text) {
        g.fill(x-10,y-10,x+10,y+10,0xCC30204A);
        g.drawString(mc.font,text,x-3,y-4,0xFFFFFFFF);
    }
}
