package me.enokitoraisu.features.gui.clickgui.item.items;

import me.enokitoraisu.features.gui.clickgui.utils.MouseUtil;
import me.enokitoraisu.features.gui.clickgui.utils.RenderUtil;
import me.enokitoraisu.features.gui.clickgui.utils.Theme;
import me.enokitoraisu.features.gui.clickgui.item.Item;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

import java.awt.Color;

public class ItemColor extends Item<ColorSetting> {
    private static final int PICKER_HEIGHT = 40;
    private static final int HUE_WIDTH = 6;

    private float settingHue, settingSaturation, settingBrightness;
    private boolean movingPicker;
    private boolean isSlideHue;
    private boolean open;

    public ItemColor(ColorSetting colorSetting, int x, int y, int width, int height) {
        super(colorSetting, x, y, width, height);
        float[] hsb = Color.RGBtoHSB(getObject().getValue().getRed(), getObject().getValue().getGreen(), getObject().getValue().getBlue(), new float[3]);
        this.settingHue = hsb[0];
        this.settingSaturation = hsb[1];
        this.settingBrightness = hsb[2];
        this.open = false;
    }

    @Override
    protected String getLabel() {
        return getObject().getName();
    }

    @Override
    protected int getValueWidth() {
        return 14;
    }

    @Override
    public int drawScreen(MatrixStack matrices, int mouseX, int mouseY, float partialTicks, int offset) {
        if (!getObject().isVisible()) return 0;
        this.offset = offset;

        if (movingPicker) {
            settingSaturation = MathHelper.clamp((MouseUtil.preciseX() - left()) / pickerWidth(), 0F, 1F);
            settingBrightness = 1 - MathHelper.clamp((MouseUtil.preciseY() - pickerY()) / PICKER_HEIGHT, 0F, 1F);
            getObject().setValue(Color.getHSBColor(settingHue, settingSaturation, settingBrightness));
        } else if (isSlideHue) {
            settingHue = MathHelper.clamp((MouseUtil.preciseY() - pickerY()) / PICKER_HEIGHT, 0F, 1F);
            getObject().setValue(Color.getHSBColor(settingHue, settingSaturation, settingBrightness));
        }

        int rowHeight = open ? height + PICKER_HEIGHT + 3 : height;
        drawBackground(matrices, mouseX, mouseY, rowHeight);
        drawLabel(matrices, open ? Theme.TEXT : Theme.LABEL);
        RenderUtil.rect(matrices, right() - 10, valueY(), 10, 7, getObject().getValue().getRGB());
        if (open) {
            drawPicker(matrices);
            drawHue(matrices);
        }
        return rowHeight;
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if (!getObject().isVisible()) return;
        if (bounding(mouseX, mouseY)) {
            open = !open;
        } else if (open && mouseButton == 0) {
            if (bounding(mouseX, mouseY, left(), pickerY(), pickerWidth(), PICKER_HEIGHT))
                movingPicker = true;
            else if (bounding(mouseX, mouseY, right() - HUE_WIDTH - 1, pickerY(), HUE_WIDTH + 4, PICKER_HEIGHT))
                isSlideHue = true;
        }
    }

    @Override
    public void mouseReleased(double mouseX, double mouseY, int state) {
        movingPicker = false;
        isSlideHue = false;
    }

    private void drawPicker(MatrixStack matrices) {
        int width = pickerWidth();
        int pure = Color.HSBtoRGB(settingHue, 1F, 1F);
        RenderUtil.gradient(matrices, left(), pickerY(), width, PICKER_HEIGHT, 0xFFFFFFFF, pure, pure, 0xFFFFFFFF);
        RenderUtil.gradient(matrices, left(), pickerY(), width, PICKER_HEIGHT, 0x00000000, 0x00000000, 0xFF000000, 0xFF000000);

        float markX = left() + width * settingSaturation;
        float markY = pickerY() + PICKER_HEIGHT * (1 - settingBrightness);
        RenderUtil.outline(matrices, markX - 3, markY - 3, 6, 6, 0xFF000000);
        RenderUtil.outline(matrices, markX - 2.5F, markY - 2.5F, 5, 5, 0xFFFFFFFF);
    }

    private void drawHue(MatrixStack matrices) {
        int hueX = right() - HUE_WIDTH;
        float part = PICKER_HEIGHT / 6F;
        for (int i = 0; i < 6; i++) {
            int from = Color.HSBtoRGB(i / 6F, 1F, 1F);
            int to = Color.HSBtoRGB((i + 1) / 6F, 1F, 1F);
            RenderUtil.gradient(matrices, hueX, pickerY() + part * i, HUE_WIDTH, part, from, from, to, to);
        }
        float markY = pickerY() + PICKER_HEIGHT * settingHue;
        RenderUtil.rect(matrices, hueX - 1, markY - 1, HUE_WIDTH + 2, 2, 0xFF000000);
        RenderUtil.rect(matrices, hueX - 1, markY - 0.5F, HUE_WIDTH + 2, 1, 0xFFFFFFFF);
    }

    private int pickerY() {
        return y + offset + height + 1;
    }

    private int pickerWidth() {
        return right() - left() - HUE_WIDTH - 2;
    }
}
