package me.enokitoraisu.features.gui.clickgui.item.items;

import me.enokitoraisu.features.gui.clickgui.utils.RenderUtil;
import me.enokitoraisu.features.gui.clickgui.utils.Theme;
import me.enokitoraisu.features.gui.clickgui.item.Item;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class ItemString extends Item<StrSetting> {
    private String value;
    private boolean typing;
    /** カーソルの位置。selectとの間が選択範囲で、同じ位置なら選択なし。 */
    private int cursor;
    private int select;
    private boolean dragging;
    /** 欄からはみ出す長さのとき、何文字目から見せるか。 */
    private int scroll;
    private long lastInput;

    public ItemString(StrSetting strSetting, int x, int y, int width, int height) {
        super(strSetting, x, y, width, height);
        this.value = getObject().getValue();
    }

    @Override
    public int drawScreen(MatrixStack matrices, int mouseX, int mouseY, float partialTicks, int offset) {
        if (!getObject().getVisible()) return 0;
        this.offset = offset;

        drawBackground(matrices, mouseX, mouseY, height);
        if (typing) {
            if (dragging) moveCursor(indexAt(mouseX), true);
            drawField(matrices);
        } else {
            drawLabel(matrices, getObject().getName(), Theme.LABEL);
            drawValue(matrices, getObject().getName(), getObject().getValue(), Theme.TEXT);
        }

        return height;
    }

    /** 入力中は項目名を隠して、横幅いっぱいを入力欄に使う。 */
    private void drawField(MatrixStack matrices) {
        int textY = textY();
        String shown = mc.textRenderer.trimToWidth(value.substring(scroll), right() - left());

        RenderUtil.rect(matrices, x + 2, y + offset + height - 1, width - 2, 1, Theme.ACCENT);
        if (hasSelect()) {
            int start = MathHelper.clamp(selectStart() - scroll, 0, shown.length());
            int end = MathHelper.clamp(selectEnd() - scroll, 0, shown.length());
            float startX = left() + mc.textRenderer.getWidth(shown.substring(0, start));
            float selectWidth = mc.textRenderer.getWidth(shown.substring(start, end));
            RenderUtil.rect(matrices, startX, textY - 1, selectWidth, 9, RenderUtil.fade(Theme.ACCENT, 0.7F));
        }
        RenderUtil.text(matrices, shown, left(), textY, Theme.TEXT);
        // 打った直後は点いたままにして、手を止めたら点滅させる
        if ((System.currentTimeMillis() - lastInput) % 1000L < 500L) {
            float cursorX = left() + mc.textRenderer.getWidth(value.substring(scroll, cursor));
            RenderUtil.rect(matrices, cursorX - 1, textY - 1, 1, 9, Theme.TEXT);
        }
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if (getObject().getVisible() && bounding(mouseX, mouseY) && mouseButton == 0) {
            if (!typing) {
                typing = true;
                value = getObject().getValue();
                scroll = 0;
            }
            dragging = true;
            moveCursor(indexAt(mouseX), false);
        } else {
            finish();
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int state) {
        dragging = false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!typing) return false;

        if (Screen.isSelectAll(keyCode)) {
            select = 0;
            moveCursor(value.length(), true);
        } else if (Screen.isCopy(keyCode)) {
            copy();
        } else if (Screen.isCut(keyCode)) {
            copy();
            insert("");
        } else if (Screen.isPaste(keyCode)) {
            insert(SharedConstants.stripInvalidChars(mc.keyboard.getClipboard()));
        } else {
            boolean shift = Screen.hasShiftDown();
            switch (keyCode) {
                case GLFW.GLFW_KEY_LEFT -> moveCursor(hasSelect() && !shift ? selectStart() : cursor - 1, shift);
                case GLFW.GLFW_KEY_RIGHT -> moveCursor(hasSelect() && !shift ? selectEnd() : cursor + 1, shift);
                case GLFW.GLFW_KEY_HOME -> moveCursor(0, shift);
                case GLFW.GLFW_KEY_END -> moveCursor(value.length(), shift);
                case GLFW.GLFW_KEY_BACKSPACE -> {
                    if (!hasSelect()) moveCursor(cursor - 1, true);
                    insert("");
                }
                case GLFW.GLFW_KEY_DELETE -> {
                    if (!hasSelect()) moveCursor(cursor + 1, true);
                    insert("");
                }
                case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_ESCAPE -> finish();
            }
        }
        return true;
    }

    @Override
    public void charTyped(char chr, int modifiers) {
        if (typing && SharedConstants.isValidChar(chr))
            insert(String.valueOf(chr));
    }

    /** 入力を終えて設定に書き込む。欄の外をクリックしたときも、打った内容は捨てない。 */
    private void finish() {
        if (!typing) return;
        typing = false;
        dragging = false;
        getObject().setValue(value);
    }

    /** 選択範囲を置き換える。選択がなければカーソルの位置に入れる。 */
    private void insert(String text) {
        int start = selectStart();
        value = value.substring(0, start) + text + value.substring(selectEnd());
        moveCursor(start + text.length(), false);
    }

    private void copy() {
        if (hasSelect()) mc.keyboard.setClipboard(value.substring(selectStart(), selectEnd()));
    }

    private void moveCursor(int position, boolean selecting) {
        cursor = MathHelper.clamp(position, 0, value.length());
        if (!selecting) select = cursor;
        lastInput = System.currentTimeMillis();
        updateScroll();
    }

    /** カーソルが欄の中に見えるように、表示を始める位置をずらす。 */
    private void updateScroll() {
        int fieldWidth = right() - left();
        scroll = Math.min(scroll, cursor);
        while (mc.textRenderer.getWidth(value.substring(scroll, cursor)) > fieldWidth) scroll++;
        while (scroll > 0 && mc.textRenderer.getWidth(value.substring(scroll - 1)) <= fieldWidth) scroll--;
    }

    /** 画面上のx座標に一番近い文字の境目を返す。 */
    private int indexAt(double mouseX) {
        int index = scroll;
        while (index < value.length()) {
            int before = mc.textRenderer.getWidth(value.substring(scroll, index));
            int after = mc.textRenderer.getWidth(value.substring(scroll, index + 1));
            // 見えている文字より先は選ばせない。右端を押しただけで文字列が流れていくのを防ぐ
            if (mouseX - left() < (before + after) / 2F || after > right() - left()) break;
            index++;
        }
        return index;
    }

    private boolean hasSelect() {
        return cursor != select;
    }

    private int selectStart() {
        return Math.min(cursor, select);
    }

    private int selectEnd() {
        return Math.max(cursor, select);
    }
}
