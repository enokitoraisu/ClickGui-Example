package me.enokitoraisu.features.gui.clickgui;

import me.enokitoraisu.features.gui.clickgui.utils.Fade;
import me.enokitoraisu.features.gui.clickgui.utils.MouseUtil;
import me.enokitoraisu.features.gui.clickgui.utils.RenderUtil;
import me.enokitoraisu.features.gui.clickgui.utils.Theme;
import me.enokitoraisu.features.gui.clickgui.item.Item;
import me.enokitoraisu.features.gui.clickgui.item.items.*;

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

        for (Setting<?> setting : module.settings) {
            if (setting instanceof BoolSetting)
                items.add(new ItemBoolean((BoolSetting) setting, x, y, width, Theme.ROW_HEIGHT));
            else if (setting instanceof IntSetting)
                items.add(new ItemInteger((IntSetting) setting, x, y, width, Theme.ROW_HEIGHT));
            else if (setting instanceof FloatSetting)
                items.add(new ItemFloat((FloatSetting) setting, x, y, width, Theme.ROW_HEIGHT));
            else if (setting instanceof ColorSetting)
                items.add(new ItemColor((ColorSetting) setting, x, y, width, Theme.ROW_HEIGHT));
            else if (setting instanceof StrSetting)
                items.add(new ItemString((StrSetting) setting, x, y, width, Theme.ROW_HEIGHT));
        }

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

    public int drawScreen(int mouseX, int mouseY, float partialTicks, int offset) {
        this.offset = offset;
        int y = this.y + offset;
        boolean hovered = bounding(mouseX, mouseY);
        float on = toggleFade.update(this.module.istoggle);

        RenderUtil.rect(x, y, width, height, Theme.ROW);
        RenderUtil.rect(x, y + 0.5F, width, height - 0.5F, RenderUtil.fade(Theme.ACCENT, 0.65F * on));
        if (hovered) RenderUtil.rect(x, y + 0.5F, width, height - 0.5F, Theme.HOVER);
        for (int i = 0; i < nameLines.size(); i++)
            RenderUtil.text(nameLines.get(i), x + 4, y + RenderUtil.textOffset(rowHeight) + RenderUtil.LINE_HEIGHT * i, RenderUtil.mix(Theme.TEXT_OFF, Theme.TEXT, on));
        RenderUtil.arrow(x + width - 8, y + RenderUtil.textOffset(height) + 1, open, open || hovered ? Theme.TEXT : Theme.ARROW);

        float shown = openFade.update(open);
        if (shown == 0) return height;

        if (shown < 1) RenderUtil.clip(x, y + height, width, Math.round(contentHeight * shown));
        int offsets = height;
        for (Item<?> item : items) {
            offsets += item.drawScreen(mouseX, mouseY, partialTicks, offsets + offset);
        }
        contentHeight = offsets - height;
        if (shown < 1) RenderUtil.clipEnd();

        return height + Math.round(contentHeight * shown);
    }

    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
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

    public boolean keyTyped(char typedChar, int keyCode) {
        boolean used = false;
        if (open) {
            for (Item<?> item : items)
                used |= item.keyTyped(typedChar, keyCode);
        }
        return used;
    }

    public void mouseReleased(int mouseX, int mouseY, int state) {
        if (open)
            items.forEach(item -> item.mouseReleased(mouseX, mouseY, state));
    }

    public boolean bounding(int mouseX, int mouseY) {
        return MouseUtil.bounding(mouseX, mouseY, this.x, this.y + this.offset, this.width, this.height);
    }
}
