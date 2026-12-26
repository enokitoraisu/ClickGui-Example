package me.enokitoraisu.features.gui.clickgui.item;

import me.enokitoraisu.features.gui.clickgui.utils.Label;
import me.enokitoraisu.features.gui.clickgui.utils.MouseUtil;
import me.enokitoraisu.features.gui.clickgui.utils.RenderUtil;
import me.enokitoraisu.features.gui.clickgui.utils.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.MathHelper;

public class Item<T> {
    private final T object;
    private final Label label = new Label();
    private final Label valueLabel = new Label();
    public int x, width;
    public final int y, height;
    public int offset;
    public Minecraft mc = Minecraft.getMinecraft();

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

    public int drawScreen(int mouseX, int mouseY, float partialTicks, int offset) { return 0; }
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) { }
    public void mouseReleased(int mouseX, int mouseY, int state) { }
    public boolean keyTyped(char typedChar, int keyCode) { return false; }

    protected int left() {
        return x + 6;
    }

    protected int right() {
        return x + width - 3;
    }

    protected int textY() {
        return y + offset + RenderUtil.textOffset(height);
    }

    protected void drawBackground(int mouseX, int mouseY, int rowHeight) {
        RenderUtil.rect(x, y + offset, width, rowHeight, Theme.SETTING);
        RenderUtil.rect(x, y + offset, 1, rowHeight, Theme.ACCENT);
        if (bounding(mouseX, mouseY)) RenderUtil.rect(x + 2, y + offset + 0.5F, width - 2, height - 0.5F, Theme.HOVER);
    }

    protected void drawFill(float amount, float opacity) {
        RenderUtil.rect(x + 2, y + offset + 0.5F, (width - 2) * amount, height - 0.5F, RenderUtil.fade(Theme.ACCENT, 0.5F * opacity));
    }

    protected void drawLabel(String name, int color, int valueWidth, boolean hovered) {
        int space = valueWidth == 0 ? 0 : valueWidth + 4;
        label.draw(name, left(), textY(), right() - left() - space, color, hovered);
    }

    protected void drawValue(String value, int color, int valueWidth, boolean hovered) {
        valueLabel.draw(value, right() - valueWidth + 1, textY(), valueWidth, color, hovered);
    }

    protected void drawPair(String name, String value, int valueColor, boolean hovered) {
        int full = right() - left();
        int room = Math.max(full / 2, full - mc.fontRenderer.getStringWidth(name) - 4);
        int valueWidth = mc.fontRenderer.getStringWidth(RenderUtil.fit(value, room));
        drawLabel(name, Theme.LABEL, valueWidth, hovered);
        drawValue(value, valueColor, valueWidth, hovered);
    }

    protected void drawSlider(String name, String value, float progress, boolean hovered) {
        float amount = MathHelper.clamp(progress, 0F, 1F);
        drawFill(amount, 1F);
        RenderUtil.rect(x + 1 + (width - 2) * amount, y + offset + 0.5F, 1, height - 0.5F, Theme.ACCENT);
        int valueWidth = Math.min(mc.fontRenderer.getStringWidth(value), right() - left());
        drawLabel(name, Theme.TEXT, valueWidth, hovered);
        drawValue(value, Theme.TEXT, valueWidth, hovered);
    }

    protected float sliderProgress() {
        return MathHelper.clamp((MouseUtil.preciseX() - x - 2) / (width - 2), 0F, 1F);
    }

    public boolean bounding(int mouseX, int mouseY) {
        return MouseUtil.bounding(mouseX, mouseY, this.x, this.y + this.offset, this.width, this.height);
    }

    public boolean bounding(int mouseX, int mouseY, int x, int y, int width, int height) {
        return MouseUtil.bounding(mouseX, mouseY, x, y, width, height);
    }

    public T getObject() {
        return object;
    }
}
