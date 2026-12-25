# 使い方

```java
import net.minecraft.client.Minecraft;

private final ClickGuiMain clickGui = new ClickGuiMain();

public void onEnable() {
    Minecraft.getMinecraft().displayGuiScreen(clickGui);
    this.disable();
}
```

Modを有効にした際にGuiScreenを表示させるのが一番シンプルで簡単です。

同じ`clickGui`を使い回すと、開いていた設定やスクロール位置が次に開いたときも残ります。

# How to use

```java
import net.minecraft.client.Minecraft;

private final ClickGuiMain clickGui = new ClickGuiMain();

public void onEnable() {
    Minecraft.getMinecraft().displayGuiScreen(clickGui);
    this.disable();
}
```

The simplest and easiest way is to display the GuiScreen when the mod is enabled.

Reusing the same `clickGui` keeps open settings and the scroll position until the next time you open it.
