package me.enokitoraisu.features.gui.clickgui.item.items;

import me.enokitoraisu.features.gui.clickgui.item.Item;
import net.minecraft.client.util.math.MatrixStack;

public class ItemFloat extends Item<FloatSetting> {
    private final int places;
    private boolean isSlide;

    public ItemFloat(FloatSetting floatSetting, int x, int y, int width, int height) {
        super(floatSetting, x, y, width, height);
        this.places = decimalPlaces(getObject().getStep());
    }

    @Override
    protected String getLabel() {
        return getObject().getName();
    }

    @Override
    protected int getValueWidth() {
        String format = "%." + places + "f";
        return Math.max(mc.textRenderer.getWidth(String.format(format, getObject().getMin())), mc.textRenderer.getWidth(String.format(format, getObject().getMax()))) + 4;
    }

    @Override
    public int drawScreen(MatrixStack matrices, int mouseX, int mouseY, float partialTicks, int offset) {
        if (!getObject().isVisible()) return 0;
        this.offset = offset;

        float min = getObject().getMin();
        float max = getObject().getMax();
        if (this.isSlide) {
            float step = getObject().getStep();
            float value = min + (max - min) * sliderProgress();
            getObject().setValue((float) round(Math.round(value / step) * step, places));
        }

        drawBackground(matrices, mouseX, mouseY, height);
        drawSlider(matrices, String.valueOf(getObject().getValue()), (getObject().getValue() - min) / (max - min));

        return height;
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if (!getObject().isVisible()) return;
        if (bounding(mouseX, mouseY) && mouseButton == 0) {
            this.isSlide = true;
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int state) {
        this.isSlide = false;
    }

    /**
     * <a href="https://github.com/kami-blue/commons/blob/master/org/kamiblue/commons/utils/MathUtils.kt#L23">KamiBlue MathUtils.round</a>
     */
    public static double round(float value, int places) {
        double scale = Math.pow(10.0, places);
        return Math.round(value * scale) / scale;
    }

    /**
     * <a href="https://github.com/kami-blue/commons/blob/master/org/kamiblue/commons/utils/MathUtils.kt#L35">KamiBlue MathUtils.decimalPlaces</a>
     */
    public static int decimalPlaces(float value) {
        return Float.toString(value).split("\\.")[1].length();
    }
}
