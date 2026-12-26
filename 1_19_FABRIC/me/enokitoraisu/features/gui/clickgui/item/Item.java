package me.enokitoraisu.features.gui.clickgui.item;

import me.enokitoraisu.features.gui.clickgui.utils.Label;
import me.enokitoraisu.features.gui.clickgui.utils.MouseUtil;
import me.enokitoraisu.features.gui.clickgui.utils.RenderUtil;
import me.enokitoraisu.features.gui.clickgui.utils.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

public class Item<T> {
    private final T object;
    private final Label label = new Label();
    private final Label valueLabel = new Label();
    public int x, width;
    public final int y, height;
    public int offset;
    public MinecraftClient mc = MinecraftClient.getInstance();

    public Item(T object, int x, int y, int width, int height) {
        this.object = object;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public void setBounds(int x, int width) {
        this.x = x;
        this.width = width;
    }

    public int drawScreen(MatrixStack matrices, int mouseX, int mouseY, float partialTicks, int offset) { return 0; }
    public void mouseClicked(double mouseX, double mouseY, int mouseButton) { }
    public void mouseReleased(double mouseX, double mouseY, int state) { }
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) { return false; }
    public void charTyped(char chr, int modifiers) { }

    protected int left() {
        return x + 6;
    }

    protected int right() {
        return x + width - 3;
    }

    protected int textY() {
        return y + offset + RenderUtil.textOffset(height);
    }

    protected void drawBackground(MatrixStack matrices, int mouseX, int mouseY, int rowHeight) {
        RenderUtil.rect(matrices, x, y + offset, width, rowHeight, Theme.SETTING);
        RenderUtil.rect(matrices, x, y + offset, 1, rowHeight, Theme.ACCENT);
        if (bounding(mouseX, mouseY)) RenderUtil.rect(matrices, x + 2, y + offset + 0.5F, width - 2, height - 0.5F, Theme.HOVER);
    }

    protected void drawFill(MatrixStack matrices, float amount, float opacity) {
        RenderUtil.rect(matrices, x + 2, y + offset + 0.5F, (width - 2) * amount, height - 0.5F, RenderUtil.fade(Theme.ACCENT, 0.5F * opacity));
    }

    protected void drawLabel(MatrixStack matrices, String name, int color, int valueWidth, boolean hovered) {
        int space = valueWidth == 0 ? 0 : valueWidth + 4;
        label.draw(matrices, name, left(), textY(), right() - left() - space, color, hovered);
    }

    protected void drawValue(MatrixStack matrices, String value, int color, int valueWidth, boolean hovered) {
        valueLabel.draw(matrices, value, right() - valueWidth + 1, textY(), valueWidth, color, hovered);
    }

    protected void drawPair(MatrixStack matrices, String name, String value, int valueColor, boolean hovered) {
        int full = right() - left();
        int room = Math.max(full / 2, full - mc.textRenderer.getWidth(name) - 4);
        int valueWidth = mc.textRenderer.getWidth(RenderUtil.fit(value, room));
        drawLabel(matrices, name, Theme.LABEL, valueWidth, hovered);
        drawValue(matrices, value, valueColor, valueWidth, hovered);
    }

    protected void drawSlider(MatrixStack matrices, String name, String value, float progress, boolean hovered) {
        float amount = MathHelper.clamp(progress, 0F, 1F);
        drawFill(matrices, amount, 1F);
        RenderUtil.rect(matrices, x + 1 + (width - 2) * amount, y + offset + 0.5F, 1, height - 0.5F, Theme.ACCENT);
        int valueWidth = Math.min(mc.textRenderer.getWidth(value), right() - left());
        drawLabel(matrices, name, Theme.TEXT, valueWidth, hovered);
        drawValue(matrices, value, Theme.TEXT, valueWidth, hovered);
    }

    protected float sliderProgress() {
        return MathHelper.clamp((MouseUtil.preciseX() - x - 2) / (width - 2), 0F, 1F);
    }

    public boolean bounding(double mouseX, double mouseY) {
        return MouseUtil.bounding(mouseX, mouseY, this.x, this.y + this.offset, this.width, this.height);
    }

    public boolean bounding(double mouseX, double mouseY, int x, int y, int width, int height) {
        return MouseUtil.bounding(mouseX, mouseY, x, y, width, height);
    }

    public T getObject() {
        return object;
    }
}
