package me.enokitoraisu.features.gui.clickgui.item.items;

import me.enokitoraisu.features.gui.clickgui.utils.RenderUtil;
import me.enokitoraisu.features.gui.clickgui.utils.Theme;
import me.enokitoraisu.features.gui.clickgui.item.Item;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Keyboard;

public class ItemString extends Item<StrSetting> {
    private String value;
    private boolean typing;
    private int cursor;
    private int select;
    private boolean dragging;
    private int scroll;
    private long lastInput;

    public ItemString(StrSetting strSetting, int x, int y, int width, int height) {
        super(strSetting, x, y, width, height);
        this.value = getObject().getValue();
    }

    @Override
    protected String getLabel() {
        return getObject().getName();
    }

    @Override
    protected int getValueWidth() {
        return 30;
    }

    @Override
    public int drawScreen(int mouseX, int mouseY, float partialTicks, int offset) {
        if (!getObject().getVisible()) return 0;
        this.offset = offset;

        drawBackground(mouseX, mouseY, height);
        if (typing) {
            if (dragging) moveCursor(indexAt(mouseX), true);
            drawField();
        } else {
            drawLabel(Theme.LABEL);
            drawValue(getObject().getValue(), Theme.TEXT);
        }

        return height;
    }

    private void drawField() {
        int textY = lastLineY();
        if (textY != textY()) RenderUtil.text(RenderUtil.fit(getLabel(), right() - left()), left(), textY(), Theme.LABEL);
        String shown = mc.fontRenderer.trimStringToWidth(value.substring(scroll), right() - left());

        RenderUtil.rect(x + 2, y + offset + height - 1, width - 2, 1, Theme.ACCENT);
        if (hasSelect()) {
            int start = MathHelper.clamp(selectStart() - scroll, 0, shown.length());
            int end = MathHelper.clamp(selectEnd() - scroll, 0, shown.length());
            float startX = left() + mc.fontRenderer.getStringWidth(shown.substring(0, start));
            float selectWidth = mc.fontRenderer.getStringWidth(shown.substring(start, end));
            RenderUtil.rect(startX, textY - 1, selectWidth, 9, RenderUtil.fade(Theme.ACCENT, 0.7F));
        }
        RenderUtil.text(shown, left(), textY, Theme.TEXT);
        if ((System.currentTimeMillis() - lastInput) % 1000L < 500L) {
            float cursorX = left() + mc.fontRenderer.getStringWidth(value.substring(scroll, cursor));
            RenderUtil.rect(cursorX - 1, textY - 1, 1, 9, Theme.TEXT);
        }
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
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
    public void mouseReleased(int mouseX, int mouseY, int state) {
        dragging = false;
    }

    @Override
    public boolean keyTyped(char typedChar, int keyCode) {
        if (!typing) return false;

        if (GuiScreen.isKeyComboCtrlA(keyCode)) {
            select = 0;
            moveCursor(value.length(), true);
        } else if (GuiScreen.isKeyComboCtrlC(keyCode)) {
            copy();
        } else if (GuiScreen.isKeyComboCtrlX(keyCode)) {
            copy();
            insert("");
        } else if (GuiScreen.isKeyComboCtrlV(keyCode)) {
            insert(ChatAllowedCharacters.filterAllowedCharacters(GuiScreen.getClipboardString()));
        } else {
            boolean shift = GuiScreen.isShiftKeyDown();
            switch (keyCode) {
                case Keyboard.KEY_LEFT:
                    moveCursor(hasSelect() && !shift ? selectStart() : cursor - 1, shift);
                    break;
                case Keyboard.KEY_RIGHT:
                    moveCursor(hasSelect() && !shift ? selectEnd() : cursor + 1, shift);
                    break;
                case Keyboard.KEY_HOME:
                    moveCursor(0, shift);
                    break;
                case Keyboard.KEY_END:
                    moveCursor(value.length(), shift);
                    break;
                case Keyboard.KEY_BACK:
                    if (!hasSelect()) moveCursor(cursor - 1, true);
                    insert("");
                    break;
                case Keyboard.KEY_DELETE:
                    if (!hasSelect()) moveCursor(cursor + 1, true);
                    insert("");
                    break;
                case Keyboard.KEY_RETURN:
                case Keyboard.KEY_NUMPADENTER:
                case Keyboard.KEY_ESCAPE:
                    finish();
                    break;
                default:
                    if (ChatAllowedCharacters.isAllowedCharacter(typedChar))
                        insert(String.valueOf(typedChar));
                    break;
            }
        }
        return true;
    }

    private void finish() {
        if (!typing) return;
        typing = false;
        dragging = false;
        getObject().setValue(value);
    }

    private void insert(String text) {
        int start = selectStart();
        value = value.substring(0, start) + text + value.substring(selectEnd());
        moveCursor(start + text.length(), false);
    }

    private void copy() {
        if (hasSelect()) GuiScreen.setClipboardString(value.substring(selectStart(), selectEnd()));
    }

    private void moveCursor(int position, boolean selecting) {
        cursor = MathHelper.clamp(position, 0, value.length());
        if (!selecting) select = cursor;
        lastInput = System.currentTimeMillis();
        updateScroll();
    }

    private void updateScroll() {
        int fieldWidth = right() - left();
        scroll = Math.min(scroll, cursor);
        while (mc.fontRenderer.getStringWidth(value.substring(scroll, cursor)) > fieldWidth) scroll++;
        while (scroll > 0 && mc.fontRenderer.getStringWidth(value.substring(scroll - 1)) <= fieldWidth) scroll--;
    }

    private int indexAt(int mouseX) {
        int index = scroll;
        while (index < value.length()) {
            int before = mc.fontRenderer.getStringWidth(value.substring(scroll, index));
            int after = mc.fontRenderer.getStringWidth(value.substring(scroll, index + 1));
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
