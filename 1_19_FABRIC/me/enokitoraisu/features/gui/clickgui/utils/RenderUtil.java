package me.enokitoraisu.features.gui.clickgui.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawableHelper;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

/**
 * 矩形と文字は溜めておき、flushでまとめて描く。
 * 1つずつ描くと、モジュールが多いときに描画命令が1フレームで何百回にもなる。
 */
public class RenderUtil {
    private static final Tessellator QUADS = new Tessellator(0x8000);
    private static final VertexConsumerProvider.Immediate TEXTS = VertexConsumerProvider.immediate(new BufferBuilder(0x8000));
    private static boolean building;

    public static void rect(MatrixStack matrices, float x, float y, float width, float height, int color) {
        gradient(matrices, x, y, width, height, color, color, color, color);
    }

    /** 四隅の色を別々に指定できる矩形。間の色はGPUが補間する。 */
    public static void gradient(MatrixStack matrices, float x, float y, float width, float height, int topLeft, int topRight, int bottomRight, int bottomLeft) {
        // 全部が透明なら描かない
        if ((topLeft | topRight | bottomRight | bottomLeft) >>> 24 == 0) return;

        Matrix4f matrix4f = matrices.peek().getPositionMatrix();
        BufferBuilder bufferBuilder = QUADS.getBuffer();
        if (!building) {
            bufferBuilder.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);
            building = true;
        }
        bufferBuilder.vertex(matrix4f, x, y, 0f).color(topLeft).next();
        bufferBuilder.vertex(matrix4f, x, y + height, 0f).color(bottomLeft).next();
        bufferBuilder.vertex(matrix4f, x + width, y + height, 0f).color(bottomRight).next();
        bufferBuilder.vertex(matrix4f, x + width, y, 0f).color(topRight).next();
    }

    /** 0.5pxの細い枠線。 */
    public static void outline(MatrixStack matrices, float x, float y, float width, float height, int color) {
        rect(matrices, x, y, width, 0.5F, color);
        rect(matrices, x, y + height - 0.5F, width, 0.5F, color);
        rect(matrices, x, y + 0.5F, 0.5F, height - 1F, color);
        rect(matrices, x + width - 0.5F, y + 0.5F, 0.5F, height - 1F, color);
    }

    /** 5x5の枠に収まる矢印。開いているときは下、閉じているときは右を向く。 */
    public static void arrow(MatrixStack matrices, float x, float y, boolean open, int color) {
        for (int i = 0; i < 5; i++) {
            int depth = 3 - Math.abs(i - 2);
            if (open) rect(matrices, x + i, y + depth, 1, 1, color);
            else rect(matrices, x + depth, y + i, 1, 1, color);
        }
    }

    public static void text(MatrixStack matrices, String text, float x, float y, int color) {
        MinecraftClient.getInstance().textRenderer.draw(text, x, y, color, false, matrices.peek().getPositionMatrix(), TEXTS, TextRenderer.TextLayerType.NORMAL, 0, LightmapTextureManager.MAX_LIGHT_COORDINATE);
    }

    /** 溜めた矩形を描き、その上に文字を重ねる。自前の描画を挟むときは、先にこれを呼ぶ。 */
    public static void flush() {
        if (building) {
            building = false;
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(GameRenderer::getPositionColorProgram);
            QUADS.draw();
            RenderSystem.disableBlend();
        }
        TEXTS.draw();
    }

    /** 高さ7pxの文字を、行の中央に置くための上からの距離。 */
    public static int textOffset(int height) {
        return (height - 6) / 2;
    }

    /** 幅に収まらない文字列を「...」で切る。 */
    public static String fit(String text, int width) {
        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
        if (textRenderer.getWidth(text) <= width) return text;
        return textRenderer.trimToWidth(text, Math.max(0, width - textRenderer.getWidth("..."))) + "...";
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
    public static void clip(int x, int y, int width, int height) {
        flush();
        DrawableHelper.enableScissor(x, y, x + width, y + height);
    }

    public static void clipEnd() {
        flush();
        DrawableHelper.disableScissor();
    }
}
