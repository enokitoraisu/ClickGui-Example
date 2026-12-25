package me.enokitoraisu.features.gui.clickgui.utils;

/** オン・オフや開閉の切り替わりを0から1でつなぐ。 */
public class Fade {
    private static final float DURATION = 120F;

    private float value;
    private long lastUpdate;

    public Fade(boolean on) {
        this.value = on ? 1F : 0F;
    }

    /** 描画のたびに今の状態を渡すと、その方向に進めた値が返る。 */
    public float update(boolean on) {
        long now = System.currentTimeMillis();
        float step = (now - lastUpdate) / DURATION;
        lastUpdate = now;
        value = Math.max(0F, Math.min(1F, value + (on ? step : -step)));
        return value * value * (3F - 2F * value);
    }
}
