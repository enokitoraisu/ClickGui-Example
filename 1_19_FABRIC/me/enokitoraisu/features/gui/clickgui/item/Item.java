package me.enokitoraisu.features.gui.clickgui.item;

import me.enokitoraisu.features.gui.clickgui.utils.MouseUtil;
import me.enokitoraisu.features.gui.clickgui.utils.RenderUtil;
import me.enokitoraisu.features.gui.clickgui.utils.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

import java.util.Collections;
import java.util.List;

public class Item<T> {
    private final T object;
    private final int rowHeight;
    private List<String> labelLines = Collections.singletonList("");
    private int valueLine;
    public int x, width, height;
    public final int y;
    public int offset;
    public MinecraftClient mc = MinecraftClient.getInstance();

    public Item(T object, int x, int y, int width, int height) {
        this.object = object;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.rowHeight = height;
    }

    public void setBounds(int x, int width) {
        this.x = x;
        this.width = width;

        int fullWidth = right() - left();
        int besideValue = fullWidth - getValueWidth();
        List<String> valueOnTop = RenderUtil.wrap(getLabel(), besideValue, fullWidth, fullWidth);
        List<String> valueOnBottom = RenderUtil.wrap(getLabel(), fullWidth, fullWidth, besideValue);
        boolean top = valueOnTop.size() <= valueOnBottom.size();
        this.labelLines = top ? valueOnTop : valueOnBottom;
        this.valueLine = top ? 0 : labelLines.size() - 1;
        this.height = rowHeight + RenderUtil.LINE_HEIGHT * (labelLines.size() - 1);
    }

    protected String getLabel() {
        return "";
    }

    protected int getValueWidth() {
        return 0;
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
        return y + offset + RenderUtil.textOffset(rowHeight);
    }

    protected int valueY() {
        return textY() + RenderUtil.LINE_HEIGHT * valueLine;
    }

    protected int lastLineY() {
        return textY() + RenderUtil.LINE_HEIGHT * (labelLines.size() - 1);
    }

    protected void drawBackground(MatrixStack matrices, int mouseX, int mouseY, int rowHeight) {
        RenderUtil.rect(matrices, x, y + offset, width, rowHeight, Theme.SETTING);
        RenderUtil.rect(matrices, x, y + offset, 1, rowHeight, Theme.ACCENT);
        if (bounding(mouseX, mouseY)) RenderUtil.rect(matrices, x + 2, y + offset + 0.5F, width - 2, height - 0.5F, Theme.HOVER);
    }

    protected void drawFill(MatrixStack matrices, float amount, float opacity) {
        RenderUtil.rect(matrices, x + 2, y + offset + 0.5F, (width - 2) * amount, height - 0.5F, RenderUtil.fade(Theme.ACCENT, 0.5F * opacity));
    }

    protected void drawLabel(MatrixStack matrices, int color) {
        for (int i = 0; i < labelLines.size(); i++)
            RenderUtil.text(matrices, labelLines.get(i), left(), textY() + RenderUtil.LINE_HEIGHT * i, color);
    }

    protected void drawValue(MatrixStack matrices, String value, int color) {
        String line = labelLines.get(valueLine);
        int labelWidth = line.isEmpty() ? 0 : mc.textRenderer.getWidth(line) + 4;
        String text = RenderUtil.fit(value, right() - left() - labelWidth);
        RenderUtil.text(matrices, text, right() - mc.textRenderer.getWidth(text) + 1, valueY(), color);
    }

    protected void drawSlider(MatrixStack matrices, String value, float progress) {
        float amount = MathHelper.clamp(progress, 0F, 1F);
        drawFill(matrices, amount, 1F);
        RenderUtil.rect(matrices, x + 1 + (width - 2) * amount, y + offset + 0.5F, 1, height - 0.5F, Theme.ACCENT);
        drawLabel(matrices, Theme.TEXT);
        drawValue(matrices, value, Theme.TEXT);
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
