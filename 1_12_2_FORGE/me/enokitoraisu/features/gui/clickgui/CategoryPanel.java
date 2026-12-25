package me.enokitoraisu.features.gui.clickgui;

import me.enokitoraisu.features.gui.clickgui.utils.Fade;
import me.enokitoraisu.features.gui.clickgui.utils.MouseUtil;
import me.enokitoraisu.features.gui.clickgui.utils.RenderUtil;
import me.enokitoraisu.features.gui.clickgui.utils.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

public class CategoryPanel {
    private final Category category;
    private int x;
    private final int y;
    private int width;
    private final int height;
    private final Minecraft mc;
    private final List<ModuleButton> moduleButtons = new ArrayList<>();
    private final Fade openFade = new Fade(true);
    private String title = "";
    private boolean open = true;
    private int contentHeight;
    private int scroll;

    public CategoryPanel(Category category, int x, int y, int width, int height, Minecraft mc) {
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

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        RenderUtil.rect(x, y, width, height, Theme.ACCENT);
        if (bounding(mouseX, mouseY)) RenderUtil.rect(x, y, width, height, Theme.HOVER);
        RenderUtil.text(title, x + 4, y + RenderUtil.textOffset(height), Theme.TEXT);

        if (moduleButtons.isEmpty()) return;

        // 開いていれば「-」、閉じていれば「+」
        int middle = y + height / 2;
        RenderUtil.rect(x + width - 8, middle, 5, 1, Theme.TEXT);
        if (!this.open) {
            RenderUtil.rect(x + width - 6, middle - 2, 1, 2, Theme.TEXT);
            RenderUtil.rect(x + width - 6, middle + 1, 1, 2, Theme.TEXT);
        }

        float shown = openFade.update(this.open);
        if (shown == 0) return;

        int visibleHeight = Math.min(contentHeight, maxContentHeight());
        scroll = MathHelper.clamp(scroll, 0, contentHeight - visibleHeight);
        boolean clipped = shown < 1 || contentHeight > visibleHeight;

        if (clipped) RenderUtil.clip(x, y + height, width, Math.round(visibleHeight * shown));
        int offset = height - scroll;
        for (ModuleButton moduleButton : this.moduleButtons) {
            offset += moduleButton.drawScreen(mouseX, mouseY, partialTicks, offset);
        }
        contentHeight = offset + scroll - height;
        if (clipped) RenderUtil.clipEnd();

        // 下に続きがあるときだけ、今の位置を右端に細く出す
        if (shown == 1 && contentHeight > visibleHeight) {
            float barHeight = (float) visibleHeight * visibleHeight / contentHeight;
            float barY = (float) scroll * visibleHeight / contentHeight;
            RenderUtil.rect(x + width - 1, y + height + barY, 1, barHeight, Theme.LABEL);
        }
    }

    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (this.open) {
            // スクロールで隠れている行には当てない。枠外のクリックとして渡せば、入力中の文字は確定する
            boolean inside = MouseUtil.bounding(mouseX, mouseY, x, y + height, width, maxContentHeight());
            int rowX = inside ? mouseX : -1;
            int rowY = inside ? mouseY : -1;
            moduleButtons.forEach(moduleButton -> moduleButton.mouseClicked(rowX, rowY, mouseButton));
        }

        if (bounding(mouseX, mouseY) && mouseButton <= 1) this.open = !this.open;
    }

    /** ホイール1目盛りで3行分送る。画面に収まっているパネルは動かない。 */
    public void mouseScrolled(int mouseX, int mouseY, int direction) {
        if (this.open && MouseUtil.bounding(mouseX, mouseY, x, y, width, height + maxContentHeight()))
            scroll -= direction * Theme.ROW_HEIGHT * 3;
    }

    /** 入力欄やキー設定がこのキーを使ったらtrue。 */
    public boolean keyTyped(char typedChar, int keyCode) {
        boolean used = false;
        if (this.open) {
            for (ModuleButton moduleButton : this.moduleButtons)
                used |= moduleButton.keyTyped(typedChar, keyCode);
        }
        return used;
    }

    public void mouseReleased(int mouseX, int mouseY, int state) {
        if (this.open)
            moduleButtons.forEach(moduleButton -> moduleButton.mouseReleased(mouseX, mouseY, state));
    }

    public boolean bounding(int mouseX, int mouseY) {
        return MouseUtil.bounding(mouseX, mouseY, this.x, this.y, this.width, this.height);
    }

    /** ヘッダーの下から画面の下端までに使える高さ。 */
    private int maxContentHeight() {
        return new ScaledResolution(mc).getScaledHeight() - y - height - 4;
    }
}
