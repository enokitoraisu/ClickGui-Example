package me.enokitoraisu.features.gui.clickgui.item.items;

import me.enokitoraisu.features.gui.clickgui.utils.Label;
import me.enokitoraisu.features.gui.clickgui.utils.RenderUtil;
import me.enokitoraisu.features.gui.clickgui.utils.Theme;
import me.enokitoraisu.features.gui.clickgui.item.Item;

import java.util.ArrayList;
import java.util.List;

public class ItemMode extends Item<ModeSetting> {
    private static final int ARROW_WIDTH = 7;
    private static final int INDENT = 9;
    private static final int MIN_VALUE_WIDTH = 20;

    private final List<Label> modeLabels = new ArrayList<>();
    private boolean open;

    public ItemMode(ModeSetting modeSetting, int x, int y, int width, int height) {
        super(modeSetting, x, y, width, height);
    }

    @Override
    public int drawScreen(int mouseX, int mouseY, float partialTicks, int offset) {
        if (!getObject().isVisible()) return 0;
        this.offset = offset;

        List<String> modes = getObject().getModes();
        int rowHeight = open ? height * (modes.size() + 1) : height;
        int valueWidth = open ? 0 : valueWidth();
        boolean hovered = bounding(mouseX, mouseY);

        drawBackground(mouseX, mouseY, rowHeight);
        RenderUtil.arrow(super.right() - 5, textY() + 1, open, open || hovered ? Theme.TEXT : Theme.ARROW);
        drawLabel(getObject().getName(), open ? Theme.TEXT : Theme.LABEL, valueWidth, hovered);
        if (valueWidth > 0) drawValue(getObject().getValue(), Theme.TEXT, valueWidth, hovered);
        if (open) {
            for (int i = 0; i < modes.size(); i++) drawMode(modes.get(i), i, boundingMode(mouseX, mouseY, i));
        }

        return rowHeight;
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (!getObject().isVisible()) return;
        if (bounding(mouseX, mouseY)) {
            open = !open;
        } else if (open && mouseButton == 0) {
            List<String> modes = getObject().getModes();
            for (int i = 0; i < modes.size(); i++) {
                if (!boundingMode(mouseX, mouseY, i)) continue;
                getObject().setValue(modes.get(i));
                open = false;
            }
        }
    }

    @Override
    protected int right() {
        return super.right() - ARROW_WIDTH;
    }

    private void drawMode(String mode, int index, boolean hovered) {
        boolean selected = mode.equals(getObject().getValue());
        int modeX = x + INDENT;
        int modeY = modeY(index);
        int modeWidth = width - INDENT;

        if (selected) RenderUtil.rect(modeX, modeY + 0.5F, modeWidth, height - 0.5F, RenderUtil.fade(Theme.ACCENT, 0.5F));
        if (hovered) RenderUtil.rect(modeX, modeY + 0.5F, modeWidth, height - 0.5F, Theme.HOVER);
        if (modeLabels.size() == index) modeLabels.add(new Label());
        modeLabels.get(index).draw(mode, modeX + 3, modeY + RenderUtil.textOffset(height), modeWidth - 6, selected ? Theme.TEXT : Theme.LABEL, hovered);
    }

    private int valueWidth() {
        int room = right() - left() - mc.fontRenderer.getStringWidth(getObject().getName()) - 4;
        int needed = mc.fontRenderer.getStringWidth(getObject().getValue());
        return room < Math.min(needed, MIN_VALUE_WIDTH) ? 0 : mc.fontRenderer.getStringWidth(RenderUtil.fit(getObject().getValue(), room));
    }

    private boolean boundingMode(int mouseX, int mouseY, int index) {
        return bounding(mouseX, mouseY, x, modeY(index), width, height);
    }

    private int modeY(int index) {
        return y + offset + height * (index + 1);
    }
}
