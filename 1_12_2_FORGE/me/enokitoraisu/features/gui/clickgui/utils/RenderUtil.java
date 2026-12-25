package me.enokitoraisu.features.gui.clickgui.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * 矩形と文字は溜めておき、flushでまとめて描く。
 * 1つずつ描くと、モジュールが多いときに描画命令が1フレームで何百回にもなる。
 */
public class RenderUtil {
    private static final Tessellator QUADS = new Tessellator(0x8000);
    private static final List<Runnable> TEXTS = new ArrayList<>();
    private static final Deque<int[]> CLIPS = new ArrayDeque<>();
    private static boolean building;

    public static void rect(float x, float y, float width, float height, int color) {
        gradient(x, y, width, height, color, color, color, color);
    }

    /** 四隅の色を別々に指定できる矩形。間の色はGPUが補間する。 */
    public static void gradient(float x, float y, float width, float height, int topLeft, int topRight, int bottomRight, int bottomLeft) {
        // 全部が透明なら描かない
        if ((topLeft | topRight | bottomRight | bottomLeft) >>> 24 == 0) return;

        BufferBuilder bufferbuilder = QUADS.getBuffer();
        if (!building) {
            bufferbuilder.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
            building = true;
        }
        vertex(bufferbuilder, x, y + height, bottomLeft);
        vertex(bufferbuilder, x + width, y + height, bottomRight);
        vertex(bufferbuilder, x + width, y, topRight);
        vertex(bufferbuilder, x, y, topLeft);
    }

    private static void vertex(BufferBuilder bufferbuilder, float x, float y, int color) {
        bufferbuilder.pos(x, y, 0.0D).color(color >> 16 & 255, color >> 8 & 255, color & 255, color >> 24 & 255).endVertex();
    }

    /** 0.5pxの細い枠線。 */
    public static void outline(float x, float y, float width, float height, int color) {
        rect(x, y, width, 0.5F, color);
        rect(x, y + height - 0.5F, width, 0.5F, color);
        rect(x, y + 0.5F, 0.5F, height - 1F, color);
        rect(x + width - 0.5F, y + 0.5F, 0.5F, height - 1F, color);
    }

    /** 5x5の枠に収まる矢印。開いているときは下、閉じているときは右を向く。 */
    public static void arrow(float x, float y, boolean open, int color) {
        for (int i = 0; i < 5; i++) {
            int depth = 3 - Math.abs(i - 2);
            if (open) rect(x + i, y + depth, 1, 1, color);
            else rect(x + depth, y + i, 1, 1, color);
        }
    }

    public static void text(String text, float x, float y, int color) {
        TEXTS.add(() -> Minecraft.getMinecraft().fontRenderer.drawString(text, x, y, color, false));
    }

    /** 溜めた矩形を描き、その上に文字を重ねる。自前の描画を挟むときは、先にこれを呼ぶ。 */
    public static void flush() {
        if (building) {
            building = false;
            GlStateManager.enableBlend();
            GlStateManager.disableTexture2D();
            // アルファテストが有効だと、不透明度10%以下の色が描かれない
            GlStateManager.disableAlpha();
            GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
            GlStateManager.shadeModel(GL11.GL_SMOOTH);
            QUADS.draw();
            GlStateManager.shadeModel(GL11.GL_FLAT);
            GlStateManager.enableAlpha();
            GlStateManager.enableTexture2D();
            GlStateManager.disableBlend();
        }
        TEXTS.forEach(Runnable::run);
        TEXTS.clear();
    }

    /** 高さ7pxの文字を、行の中央に置くための上からの距離。 */
    public static int textOffset(int height) {
        return (height - 6) / 2;
    }

    /** 幅に収まらない文字列を「...」で切る。 */
    public static String fit(String text, int width) {
        FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;
        if (fontRenderer.getStringWidth(text) <= width) return text;
        return fontRenderer.trimStringToWidth(text, Math.max(0, width - fontRenderer.getStringWidth("..."))) + "...";
    }

    /** 不透明度を掛ける。 */
    public static int fade(int color, float opacity) {
        return Math.round((color >>> 24) * opacity) << 24 | color & 0xFFFFFF;
    }

    public static int mix(int from, int to, float amount) {
        int mixed = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int a = from >>> shift & 255;
            int b = to >>> shift & 255;
            mixed |= Math.round(a + (b - a) * amount) << shift;
        }
        return mixed;
    }

    /** この範囲の外には描かない。入れ子にしたときは重なった部分だけが残る。 */
    public static void clip(float x, float y, float width, float height) {
        flush();
        int scale = new ScaledResolution(Minecraft.getMinecraft()).getScaleFactor();
        int[] area = {Math.round(x * scale), Math.round(y * scale), Math.round((x + width) * scale), Math.round((y + height) * scale)};
        int[] outer = CLIPS.peek();
        if (outer != null) {
            area[0] = Math.max(area[0], outer[0]);
            area[1] = Math.max(area[1], outer[1]);
            area[2] = Math.min(area[2], outer[2]);
            area[3] = Math.min(area[3], outer[3]);
        }
        CLIPS.push(area);
        applyClip();
    }

    public static void clipEnd() {
        flush();
        CLIPS.pop();
        applyClip();
    }

    private static void applyClip() {
        int[] area = CLIPS.peek();
        if (area == null) {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
            return;
        }
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        // glScissorは画面の左下が原点
        GL11.glScissor(area[0], Minecraft.getMinecraft().displayHeight - area[3], Math.max(0, area[2] - area[0]), Math.max(0, area[3] - area[1]));
    }
}
