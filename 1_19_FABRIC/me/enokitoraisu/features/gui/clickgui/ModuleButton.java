package me.enokitoraisu.features.gui.clickgui;

import me.enokitoraisu.features.gui.clickgui.utils.Fade;
import me.enokitoraisu.features.gui.clickgui.utils.MouseUtil;
import me.enokitoraisu.features.gui.clickgui.utils.RenderUtil;
import me.enokitoraisu.features.gui.clickgui.utils.Theme;
import me.enokitoraisu.features.gui.clickgui.item.Item;
import me.enokitoraisu.features.gui.clickgui.item.items.*;
import net.minecraft.client.util.math.MatrixStack;

import java.util.ArrayList;
import java.util.List;

public class ModuleButton {
    private static final int ARROW_WIDTH = 10;

    private final Module module;
    private int x;
    private final int y;
    private int width;
    private final int rowHeight;
    private int height;
    private final Fade toggleFade;
    private final Fade openFade = new Fade(false);
    private List<String> nameLines = new ArrayList<>();
    private int offset;
    private int contentHeight;
    private boolean open;
    private final List<Item<?>> items = new ArrayList<>();

    public ModuleButton(Module module, int x, int y, int width, int height) {
        this.module = module;
        this.x = x;
        this.y = y;
        this.width = width;
        this.rowHeight = height;
        this.height = height;
        this.toggleFade = new Fade(module.istoggle);

        module.settings.forEach(setting -> {
            if (setting instanceof BoolSetting boolSetting)
                items.add(new ItemBoolean(boolSetting, x, y, width, Theme.ROW_HEIGHT));
            else if (setting instanceof IntSetting intSetting)
                items.add(new ItemInteger(intSetting, x, y, width, Theme.ROW_HEIGHT));
            else if (setting instanceof FloatSetting floatSetting)
                items.add(new ItemFloat(floatSetting, x, y, width, Theme.ROW_HEIGHT));
            else if (setting instanceof ColorSetting colorSetting)
                items.add(new ItemColor(colorSetting, x, y, width, Theme.ROW_HEIGHT));
            else if (setting instanceof StrSetting strSetting)
                items.add(new ItemString(strSetting, x, y, width, Theme.ROW_HEIGHT));
        });

        items.add(new ItemKeyBind(module, x, y, width, Theme.ROW_HEIGHT));
    }

    public void setBounds(int x, int width) {
        this.x = x;
        this.width = width;
        int nameWidth = width - 4 - ARROW_WIDTH;
        this.nameLines = RenderUtil.wrap(module.getName(), nameWidth, nameWidth, nameWidth);
        this.height = rowHeight + RenderUtil.LINE_HEIGHT * (nameLines.size() - 1);
        items.forEach(item -> item.setBounds(x, width));
    }

    public int render(MatrixStack matrices, int mouseX, int mouseY, float partialTicks, int offset) {
        this.offset = offset;
        int y = this.y + offset;
        boolean hovered = bounding(mouseX, mouseY);
        float on = toggleFade.update(this.module.istoggle);

        RenderUtil.rect(matrices, x, y, width, height, Theme.ROW);
        RenderUtil.rect(matrices, x, y + 0.5F, width, height - 0.5F, RenderUtil.fade(Theme.ACCENT, 0.65F * on));
        if (hovered) RenderUtil.rect(matrices, x, y + 0.5F, width, height - 0.5F, Theme.HOVER);
        for (int i = 0; i < nameLines.size(); i++)
            RenderUtil.text(matrices, nameLines.get(i), x + 4, y + RenderUtil.textOffset(rowHeight) + RenderUtil.LINE_HEIGHT * i, RenderUtil.mix(Theme.TEXT_OFF, Theme.TEXT, on));
        RenderUtil.arrow(matrices, x + width - 8, y + RenderUtil.textOffset(height) + 1, open, open || hovered ? Theme.TEXT : Theme.ARROW);

        float shown = openFade.update(open);
        if (shown == 0) return height;

        if (shown < 1) RenderUtil.clip(x, y + height, width, Math.round(contentHeight * shown));
        int offsets = height;
        for (Item<?> item : items) {
            offsets += item.drawScreen(matrices, mouseX, mouseY, partialTicks, offsets + offset);
        }
        contentHeight = offsets - height;
        if (shown < 1) RenderUtil.clipEnd();

        return height + Math.round(contentHeight * shown);
    }

    public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if (open)
            items.forEach(item -> item.mouseClicked(mouseX, mouseY, mouseButton));

        if (bounding(mouseX, mouseY)) {
            boolean onArrow = mouseX > x + width - ARROW_WIDTH;
            if (mouseButton == 1 || mouseButton == 0 && onArrow) {
                this.open = !this.open;
            } else if (mouseButton == 0) {
                this.module.toggle();
            }
        }
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean used = false;
        if (open) {
            for (Item<?> item : items)
                used |= item.keyPressed(keyCode, scanCode, modifiers);
        }
        return used;
    }

    public void charTyped(char chr, int modifiers) {
        if (open)
            items.forEach(item -> item.charTyped(chr, modifiers));
    }

    public void mouseReleased(double mouseX, double mouseY, int state) {
        if (open)
            items.forEach(item -> item.mouseReleased(mouseX, mouseY, state));
    }

    public boolean bounding(double mouseX, double mouseY) {
        return MouseUtil.bounding(mouseX, mouseY, this.x, this.y + this.offset, this.width, this.height);
    }
}
