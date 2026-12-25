package me.enokitoraisu.features.gui.clickgui.item.items;

import me.enokitoraisu.features.gui.clickgui.item.Item;

public class ItemInteger extends Item<IntSetting> {
    private boolean isSlide;

    public ItemInteger(IntSetting intSetting, int x, int y, int width, int height) {
        super(intSetting, x, y, width, height);
    }

    @Override
    protected String getLabel() {
        return getObject().getName();
    }

    @Override
    protected int getValueWidth() {
        return Math.max(mc.fontRenderer.getStringWidth(String.valueOf(getObject().getMin())), mc.fontRenderer.getStringWidth(String.valueOf(getObject().getMax()))) + 4;
    }

    @Override
    public int drawScreen(int mouseX, int mouseY, float partialTicks, int offset) {
        if (!getObject().isVisible()) return 0;
        this.offset = offset;

        float min = getObject().getMin();
        float max = getObject().getMax();
        if (this.isSlide) {
            getObject().setValue(Math.round(min + (max - min) * sliderProgress()));
        }

        drawBackground(mouseX, mouseY, height);
        drawSlider(String.valueOf(getObject().getValue()), (getObject().getValue() - min) / (max - min));

        return height;
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (!getObject().isVisible()) return;
        if (bounding(mouseX, mouseY) && mouseButton == 0) {
            this.isSlide = true;
        }
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int state) {
        this.isSlide = false;
    }
}
