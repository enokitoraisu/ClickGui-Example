package me.enokitoraisu.features.gui.clickgui;

import me.enokitoraisu.features.gui.clickgui.utils.RenderUtil;
import me.enokitoraisu.features.gui.clickgui.utils.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class ClickGuiMain extends Screen {
    private static final int GAP = 4;

    public List<CategoryPanel> panels = new ArrayList<>();

    public ClickGuiMain() {
        super(Text.of("ClickGui Example"));
    }

    @Override
    public void init() {
        if (this.panels.isEmpty()) {
            for (Category category : Category.values())
                panels.add(new CategoryPanel(category, 0, GAP, 0, Theme.HEADER_HEIGHT, MinecraftClient.getInstance()));
        }

        // 画面が狭くて並びきらないときは、全部入る幅まで細くする
        int panelWidth = Math.min(Theme.PANEL_WIDTH, (this.width - GAP) / panels.size() - GAP);
        int x = GAP;
        for (CategoryPanel panel : this.panels) {
            panel.setBounds(x, panelWidth);
            x += panelWidth + GAP;
        }
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        this.panels.forEach(panel -> panel.render(matrices, mouseX, mouseY, delta));
        RenderUtil.flush();
        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
        this.panels.forEach(panel -> panel.mouseClicked(mouseX, mouseY, mouseButton));
        return super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int state) {
        this.panels.forEach(panel -> panel.mouseReleased(mouseX, mouseY, state));
        return super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        this.panels.forEach(panel -> panel.mouseScrolled(mouseX, mouseY, amount));
        return super.mouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean used = false;
        for (CategoryPanel panel : this.panels)
            used |= panel.keyPressed(keyCode, scanCode, modifiers);

        // 入力中のEscは入力を終えるだけにして、画面は閉じない
        return used || super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        this.panels.forEach(panel -> panel.charTyped(chr, modifiers));
        return super.charTyped(chr, modifiers);
    }
}
