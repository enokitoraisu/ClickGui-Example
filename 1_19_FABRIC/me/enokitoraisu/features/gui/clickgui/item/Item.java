package me.enokitoraisu.features.gui.clickgui.item;

import me.enokitoraisu.features.gui.clickgui.utils.MouseUtil;
import me.enokitoraisu.features.gui.clickgui.utils.RenderUtil;
import me.enokitoraisu.features.gui.clickgui.utils.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

public class Item<T> {
    private final T object;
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
    /** このキーを使ったらtrue。trueの間はEscを押しても画面が閉じない。 */
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) { return false; }
    public void charTyped(char chr, int modifiers) { }

    /** 項目名の左端。 */
    protected int left() {
        return x + 6;
    }

    /** 値の右端。 */
    protected int right() {
        return x + width - 3;
    }

    protected int textY() {
        return y + offset + RenderUtil.textOffset(height);
    }

    /** 設定欄の地。左の線で、どのモジュールの設定かを示す。 */
    protected void drawBackground(MatrixStack matrices, int mouseX, int mouseY, int rowHeight) {
        RenderUtil.rect(matrices, x, y + offset, width, rowHeight, Theme.SETTING);
        RenderUtil.rect(matrices, x, y + offset, 1, rowHeight, Theme.ACCENT);
        if (bounding(mouseX, mouseY)) RenderUtil.rect(matrices, x + 2, y + offset + 0.5F, width - 2, height - 0.5F, Theme.HOVER);
    }

    /** 行を左からamount（0から1）の分だけ塗る。オンの項目は全部、スライダーは値の分だけ。 */
    protected void drawFill(MatrixStack matrices, float amount, float opacity) {
        RenderUtil.rect(matrices, x + 2, y + offset + 0.5F, (width - 2) * amount, height - 0.5F, RenderUtil.fade(Theme.ACCENT, 0.5F * opacity));
    }

    protected void drawLabel(MatrixStack matrices, String label, int color) {
        RenderUtil.text(matrices, RenderUtil.fit(label, right() - left()), left(), textY(), color);
    }

    /** 値を右端に揃えて描く。項目名とぶつかる長さなら切り詰める。 */
    protected void drawValue(MatrixStack matrices, String label, String value, int color) {
        String text = RenderUtil.fit(value, right() - left() - mc.textRenderer.getWidth(label) - 4);
        // 文字幅には右隣との1pxの隙間が含まれるので、その分だけ右に寄せる
        RenderUtil.text(matrices, text, right() - mc.textRenderer.getWidth(text) + 1, textY(), color);
    }

    protected void drawSlider(MatrixStack matrices, String label, String value, float progress) {
        float amount = MathHelper.clamp(progress, 0F, 1F);
        drawFill(matrices, amount, 1F);
        RenderUtil.rect(matrices, x + 1 + (width - 2) * amount, y + offset + 0.5F, 1, height - 0.5F, Theme.ACCENT);
        drawLabel(matrices, label, Theme.TEXT);
        drawValue(matrices, label, value, Theme.TEXT);
    }

    /** ドラッグ中のマウスが行のどこにあるかを0から1で返す。 */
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
