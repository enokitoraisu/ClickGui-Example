# 使い方

```java
import net.minecraft.client.MinecraftClient;

private final ClickGuiMain clickGui = new ClickGuiMain();

public void onEnable() {
    MinecraftClient.getInstance().setScreenAndRender(clickGui);
    this.disable();
}
```

Modを有効にした際にScreenを表示させるのが一番シンプルで簡単です。

同じ`clickGui`を使い回すと、開いていた設定やスクロール位置が次に開いたときも残ります。

# How to use

```java
import net.minecraft.client.MinecraftClient;

private final ClickGuiMain clickGui = new ClickGuiMain();

public void onEnable() {
    MinecraftClient.getInstance().setScreenAndRender(clickGui);
    this.disable();
}
```

The simplest and easiest way is to display the screen when the mod is enabled.

Reusing the same `clickGui` keeps open settings and the scroll position until the next time you open it.
