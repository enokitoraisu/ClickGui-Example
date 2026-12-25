package me.enokitoraisu.features.gui.clickgui;

import me.enokitoraisu.features.gui.clickgui.utils.Fade;
import me.enokitoraisu.features.gui.clickgui.utils.MouseUtil;
import me.enokitoraisu.features.gui.clickgui.utils.RenderUtil;
import me.enokitoraisu.features.gui.clickgui.utils.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

public class CategoryPanel {
    private final Category category;
    private int x;
    private final int y;
    private int width;
    private final int height;
    private final MinecraftClient mc;
    private final List<ModuleButton> moduleButtons = new ArrayList<>();
    private final Fade openFade = new Fade(true);
    private String title = "";
    private boolean open = true;
    private int contentHeight;
    private int scroll;

    public CategoryPanel(Category category, int x, int y, int width, int height, MinecraftClient mc) {
        this.category = category;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.mc = mc;

        for (Module module : ClientName.moduleManager.getModules()) {
            if (module.category == this.category) {
                moduleButtons.add(new ModuleButton(module, x, y, width, Theme.ROW_HEIGHT));
            }
        }
    }

    public void setBounds(int x, int width) {
        this.x = x;
        this.width = width;
        this.title = RenderUtil.fit(category.name(), width - 16);
        moduleButtons.forEach(moduleButton -> moduleButton.setBounds(x, width));
    }

    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        RenderUtil.rect(matrices, x, y, width, height, Theme.ACCENT);
        if (bounding(mouseX, mouseY)) RenderUtil.rect(matrices, x, y, width, height, Theme.HOVER);
        RenderUtil.text(matrices, title, x + 4, y + RenderUtil.textOffset(height), Theme.TEXT);

        if (moduleButtons.isEmpty()) return;

        // 開いていれば「-」、閉じていれば「+」
        int middle = y + height / 2;
        RenderUtil.rect(matrices, x + width - 8, middle, 5, 1, Theme.TEXT);
        if (!this.open) {
            RenderUtil.rect(matrices, x + width - 6, middle - 2, 1, 2, Theme.TEXT);
            RenderUtil.rect(matrices, x + width - 6, middle + 1, 1, 2, Theme.TEXT);
        }

        float shown = openFade.update(this.open);
        if (shown == 0) return;

        int visibleHeight = Math.min(contentHeight, maxContentHeight());
        scroll = MathHelper.clamp(scroll, 0, contentHeight - visibleHeight);
        boolean clipped = shown < 1 || contentHeight > visibleHeight;

        if (clipped) RenderUtil.clip(x, y + height, width, Math.round(visibleHeight * shown));
        int offset = height - scroll;
        for (ModuleButton moduleButton : this.moduleButtons) {
            offset += moduleButton.render(matrices, mouseX, mouseY, delta, offset);
        }
        contentHeight = offset + scroll - height;
        if (clipped) RenderUtil.clipEnd();

        // 下に続きがあるときだけ、今の位置を右端に細く出す
        if (shown == 1 && contentHeight > visibleHeight) {
            float barHeight = (float) visibleHeight * visibleHeight / contentHeight;
            float barY = (float) scroll * visibleHeight / contentHeight;
            RenderUtil.rect(matrices, x + width - 1, y + height + barY, 1, barHeight, Theme.LABEL);
        }
    }

    public void mouseClicked(double mouseX, double mouseY, int mouseButton) {
        if (this.open) {
            // スクロールで隠れている行には当てない。枠外のクリックとして渡せば、入力中の文字は確定する
            boolean inside = MouseUtil.bounding(mouseX, mouseY, x, y + height, width, maxContentHeight());
            double rowX = inside ? mouseX : -1;
            double rowY = inside ? mouseY : -1;
            moduleButtons.forEach(moduleButton -> moduleButton.mouseClicked(rowX, rowY, mouseButton));
        }

        if (bounding(mouseX, mouseY) && mouseButton <= 1) this.open = !this.open;
    }

    /** ホイール1目盛りで3行分送る。画面に収まっているパネルは動かない。 */
    public void mouseScrolled(double mouseX, double mouseY, double amount) {
        if (this.open && MouseUtil.bounding(mouseX, mouseY, x, y, width, height + maxContentHeight()))
            scroll -= (int) Math.round(amount * Theme.ROW_HEIGHT * 3);
    }

    /** 入力欄やキー設定がこのキーを使ったらtrue。 */
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean used = false;
        if (this.open) {
            for (ModuleButton moduleButton : this.moduleButtons)
                used |= moduleButton.keyPressed(keyCode, scanCode, modifiers);
        }
        return used;
    }

    public void charTyped(char chr, int modifiers) {
        if (this.open)
            moduleButtons.forEach(moduleButton -> moduleButton.charTyped(chr, modifiers));
    }

    public void mouseReleased(double mouseX, double mouseY, int state) {
        if (this.open)
            moduleButtons.forEach(moduleButton -> moduleButton.mouseReleased(mouseX, mouseY, state));
    }

    public boolean bounding(double mouseX, double mouseY) {
        return MouseUtil.bounding(mouseX, mouseY, this.x, this.y, this.width, this.height);
    }

    /** ヘッダーの下から画面の下端までに使える高さ。 */
    private int maxContentHeight() {
        return mc.getWindow().getScaledHeight() - y - height - 4;
    }
}
