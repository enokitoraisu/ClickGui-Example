package me.enokitoraisu.features.gui.clickgui.utils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Window;

public class MouseUtil {
    public static boolean bounding(double mouseX, double mouseY, float x, float y, float width, float height) {
        return mouseX > x && mouseX <= x + width && mouseY > y && mouseY <= y + height;
    }

    public static float preciseX() {
        MinecraftClient mc = MinecraftClient.getInstance();
        Window window = mc.getWindow();
        return (float) (mc.mouse.getX() * window.getFramebufferWidth() / window.getWidth() / window.getScaleFactor());
    }

    public static float preciseY() {
        MinecraftClient mc = MinecraftClient.getInstance();
        Window window = mc.getWindow();
        return (float) (mc.mouse.getY() * window.getFramebufferHeight() / window.getHeight() / window.getScaleFactor());
    }
}
