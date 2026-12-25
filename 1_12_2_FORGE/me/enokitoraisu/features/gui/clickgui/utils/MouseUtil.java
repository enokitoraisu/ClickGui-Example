package me.enokitoraisu.features.gui.clickgui.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Mouse;

public class MouseUtil {
    public static boolean bounding(float mouseX, float mouseY, float x, float y, float width, float height) {
        return mouseX > x && mouseX <= x + width && mouseY > y && mouseY <= y + height;
    }

    /** GUIスケールで丸める前のマウス位置。スライダーの値を細かく選べるように、ドラッグ中はこちらを使う。 */
    public static float preciseX() {
        return (float) Mouse.getX() / new ScaledResolution(Minecraft.getMinecraft()).getScaleFactor();
    }

    public static float preciseY() {
        Minecraft mc = Minecraft.getMinecraft();
        return (float) (mc.displayHeight - Mouse.getY() - 1) / new ScaledResolution(mc).getScaleFactor();
    }
}
