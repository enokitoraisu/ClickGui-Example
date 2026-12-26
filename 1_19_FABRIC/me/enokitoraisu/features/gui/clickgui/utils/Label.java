package me.enokitoraisu.features.gui.clickgui.utils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;

public class Label {
    private static final float SPEED = 0.04F;
    private static final float WAIT = 300F;

    private String text = "";
    private String shortText = "";
    private int width;
    private int overflow;
    private long hoverStart;

    public void draw(MatrixStack matrices, String text, int x, int y, int width, int color, boolean hovered) {
        if (width != this.width || !text.equals(this.text)) {
            this.text = text;
            this.width = width;
            this.shortText = RenderUtil.fit(text, width);
            this.overflow = MinecraftClient.getInstance().textRenderer.getWidth(text) - width;
        }

        if (!hovered) hoverStart = 0;
        else if (hoverStart == 0) hoverStart = System.currentTimeMillis();

        if (overflow <= 0) RenderUtil.text(matrices, text, x, y, color);
        else if (!hovered) RenderUtil.text(matrices, shortText, x, y, color);
        else {
            RenderUtil.clip(x, y - 1, width, 10);
            RenderUtil.text(matrices, text, x - scroll(), y, color);
            RenderUtil.clipEnd();
        }
    }

    private int scroll() {
        float travel = overflow / SPEED;
        float cycle = travel + WAIT * 2;
        float time = cycle - Math.abs((System.currentTimeMillis() - hoverStart) % (cycle * 2) - cycle);
        return Math.round(overflow * Math.max(0F, Math.min(1F, (time - WAIT) / travel)));
    }
}
