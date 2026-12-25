package me.enokitoraisu.features.gui.clickgui.item.items;

import me.enokitoraisu.features.gui.clickgui.utils.Theme;
import me.enokitoraisu.features.gui.clickgui.item.Item;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import org.lwjgl.glfw.GLFW;

public class ItemKeyBind extends Item<Module> {
    /** GLFWの「不明なキー」は-1で、未対応のキーを押したときにも飛んでくる。どのキーとも重ならない0を未設定に使う。 */
    private static final int NONE = 0;

    private boolean pendingKey;

    public ItemKeyBind(Module module, int x, int y, int width, int height) {
        super(module, x, y, width, height);
    }

    @Override
    public int drawScreen(MatrixStack matrices, int mouseX, int mouseY, float partialTicks, int offset) {
        this.offset = offset;

        drawBackground(matrices, mouseX, mouseY, height);
        if (pendingKey) {
            drawFill(matrices, 1F, 1F);
            drawLabel(matrices, "Press a key", Theme.TEXT);
        } else {
            boolean bound = getObject().keybind != NONE;
            String key = bound ? InputUtil.fromKeyCode(getObject().keybind, -1).getLocalizedText().getString() : "NONE";
            drawLabel(matrices, "Bind", Theme.LABEL);
            drawValue(matrices, "Bind", key, bound ? Theme.TEXT : Theme.LABEL);
        }

        return height;
    }

    @Override
    public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if (bounding(mouseX, mouseY)) {
            if (mouseButton == 0)
                pendingKey = !pendingKey;
        } else
            pendingKey = false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!pendingKey) return false;
        if (keyCode == GLFW.GLFW_KEY_DELETE)
            getObject().keybind = NONE;
        else if (keyCode != GLFW.GLFW_KEY_ESCAPE)
            getObject().keybind = keyCode;
        pendingKey = false;
        return true;
    }
}
