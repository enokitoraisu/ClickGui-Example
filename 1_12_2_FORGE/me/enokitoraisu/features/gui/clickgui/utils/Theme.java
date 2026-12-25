package me.enokitoraisu.features.gui.clickgui.utils;

/** ClickGuiの大きさと色。見た目を変えたいときはここだけ直せばいい。 */
public class Theme {
    /** カテゴリ名の高さと、モジュール・設定1行の高さ。文字は行の中央に置かれる。 */
    public static final int HEADER_HEIGHT = 15;
    public static final int ROW_HEIGHT = 12;
    /** パネルの幅。画面に並びきらないときは自動で細くなる。 */
    public static final int PANEL_WIDTH = 88;

    /** ヘッダー、オンの行、スライダーの値。 */
    public static final int ACCENT = 0xFF2B71F3;
    /** モジュールの行。 */
    public static final int ROW = 0xD20A0E16;
    /** 開いた設定欄。行より一段暗くして、どこまでが設定か分かるようにする。 */
    public static final int SETTING = 0xEB06090F;
    /** マウスが乗っている行に重ねる。 */
    public static final int HOVER = 0x18FFFFFF;
    /** マウスが乗っていない行の、設定を開く矢印。 */
    public static final int ARROW = 0x66FFFFFF;

    public static final int TEXT = 0xFFFFFFFF;
    public static final int TEXT_OFF = 0xFFC3CBD8;
    public static final int LABEL = 0xFFAEB8C7;
}
