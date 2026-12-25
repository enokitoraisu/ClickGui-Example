package me.enokitoraisu.features.gui.clickgui.item.items;

import me.enokitoraisu.features.gui.clickgui.utils.RenderUtil;
import me.enokitoraisu.features.gui.clickgui.utils.Theme;
import me.enokitoraisu.features.gui.clickgui.item.Item;
import org.lwjgl.input.Keyboard;

public class ItemKeyBind extends Item<Module> {
    private boolean pendingKey;

    public ItemKeyBind(Module module, int x, int y, int width, int height) {
        super(module, x, y, width, height);
    }

    @Override
    protected String getLabel() {
        return "Bind";
    }

    @Override
    public int drawScreen(int mouseX, int mouseY, float partialTicks, int offset) {
        this.offset = offset;

        drawBackground(mouseX, mouseY, height);
        if (pendingKey) {
            drawFill(1F, 1F);
            RenderUtil.text(RenderUtil.fit("Press a key", right() - left()), left(), textY(), Theme.TEXT);
        } else {
            boolean bound = getObject().keybind != Keyboard.KEY_NONE;
            drawLabel(Theme.LABEL);
            drawValue(Keyboard.getKeyName(getObject().keybind), bound ? Theme.TEXT : Theme.LABEL);
        }

        return height;
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (bounding(mouseX, mouseY)) {
            if (mouseButton == 0)
                pendingKey = !pendingKey;
        } else
            pendingKey = false;
    }

    @Override
    public boolean keyTyped(char typedChar, int keyCode) {
        if (!pendingKey) return false;
        if (keyCode == Keyboard.KEY_DELETE)
            getObject().keybind = Keyboard.KEY_NONE;
        else if (keyCode != Keyboard.KEY_ESCAPE)
            getObject().keybind = keyCode;
        pendingKey = false;
        return true;
    }
}
