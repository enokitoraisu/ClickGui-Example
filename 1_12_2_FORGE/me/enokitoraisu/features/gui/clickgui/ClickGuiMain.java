package me.enokitoraisu.features.gui.clickgui;

import me.enokitoraisu.features.gui.clickgui.utils.RenderUtil;
import me.enokitoraisu.features.gui.clickgui.utils.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ClickGuiMain extends GuiScreen {
    private static final int GAP = 4;

    public List<CategoryPanel> panels = new ArrayList<>();

    @Override
    public void initGui() {
        // 文字入力欄でBackspaceや矢印を押しっぱなしにできるようにする
        Keyboard.enableRepeatEvents(true);

        if (this.panels.isEmpty()) {
            for (Category category : Category.values())
                panels.add(new CategoryPanel(category, 0, GAP, 0, Theme.HEADER_HEIGHT, Minecraft.getMinecraft()));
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
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.panels.forEach(panel -> panel.drawScreen(mouseX, mouseY, partialTicks));
        RenderUtil.flush();
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        this.panels.forEach(panel -> panel.mouseClicked(mouseX, mouseY, mouseButton));
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int state) {
        this.panels.forEach(panel -> panel.mouseReleased(mouseX, mouseY, state));
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            int mouseX = Mouse.getEventX() * this.width / this.mc.displayWidth;
            int mouseY = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;
            this.panels.forEach(panel -> panel.mouseScrolled(mouseX, mouseY, Integer.signum(wheel)));
        }
    }

    @Override
    public void keyTyped(char typedChar, int keyCode) throws IOException {
        boolean used = false;
        for (CategoryPanel panel : this.panels)
            used |= panel.keyTyped(typedChar, keyCode);

        // 入力中のEscは入力を終えるだけにして、画面は閉じない
        if (!used) super.keyTyped(typedChar, keyCode);
    }
}
