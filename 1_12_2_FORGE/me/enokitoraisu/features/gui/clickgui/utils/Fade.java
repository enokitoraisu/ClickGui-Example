package me.enokitoraisu.features.gui.clickgui.utils;

public class Fade {
    private static final float DURATION = 120F;

    private float value;
    private long lastUpdate;

    public Fade(boolean on) {
        this.value = on ? 1F : 0F;
    }

    public float update(boolean on) {
        long now = System.currentTimeMillis();
        float step = (now - lastUpdate) / DURATION;
        lastUpdate = now;
        value = Math.max(0F, Math.min(1F, value + (on ? step : -step)));
        return value * value * (3F - 2F * value);
    }
}
