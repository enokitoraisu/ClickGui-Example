package me.enokitoraisu.features.gui.clickgui.item.items;

import me.enokitoraisu.features.gui.clickgui.utils.Fade;
import me.enokitoraisu.features.gui.clickgui.utils.RenderUtil;
import me.enokitoraisu.features.gui.clickgui.utils.Theme;
import me.enokitoraisu.features.gui.clickgui.item.Item;
import net.minecraft.client.util.math.MatrixStack;

public class ItemBoolean extends Item<BoolSetting> {
    private final Fade fade;

    public ItemBoolean(BoolSetting boolSetting, int x, int y, int width, int height) {
        super(boolSetting, x, y, width, height);
        this.fade = new Fade(boolSetting.getValue());
    }

    @Override
    protected String getLabel() {
        return getObject().getName();
    }

    @Override
    public int drawScreen(MatrixStack matrices, int mouseX, int mouseY, float partialTicks, int offset) {
        if (!getObject().isVisible()) return 0;
        this.offset = offset;
        float on = fade.update(getObject().getValue());

        drawBackground(matrices, mouseX, mouseY, height);
        drawFill(matrices, 1F, on);
        drawLabel(matrices, RenderUtil.mix(Theme.LABEL, Theme.TEXT, on));

        return height;
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if (!getObject().isVisible()) return;
        if (bounding(mouseX, mouseY)) {
            if (mouseButton == 0)
                getObject().setValue(!getObject().getValue());
        }
    }
}
