# Lune Glide — IntelliJ IDEA

**流光 · 让光标如流光般滑行。**

Neovide 风格的四角弹簧光标动画，支持柔和拖尾、多光标和可调节动画。默认保持恒定外观、不闪烁，移动和静止时颜色、透明度一致。

## 安装

1. 从 [GitHub Releases](https://github.com/BowlofThinSoup/Lune-Glide/releases) 下载已发布的安装包，或使用本地构建的 `build/distributions/lune-glide-jetbrains-0.2.0.zip`。
2. 在 **Settings → Plugins → Install Plugin from Disk…** 中选择 ZIP，无需解压。
3. 按提示重启 IDEA。

适用于 **IntelliJ IDEA 2026.2.x（build 262.*）**，已在 2026.2.3 验证。升级后请按提示重启 IDEA。

## 使用

打开 **Settings → Editor → Lune Glide**，调整动画速度、拖尾强度、输入动画和方块光标；勾选六种特效可自由组合，并调节粒子参数；开启 **Reduce motion** 可恢复原生光标。

**Steady cursor / 恒定外观，不闪烁** 默认开启；关闭后恢复停止时的原生闪烁。恒定模式静止时不运行动画计时器，不修改 IDEA 的全局闪烁设置。

通过 **Lune Glide: Toggle Animation** 随时开关。插件可正常禁用或卸载。

[更新记录](../CHANGELOG.md) · [开发文档](../docs/development.md) · [问题反馈](https://github.com/BowlofThinSoup/Lune-Glide/issues) · [隐私说明](../PRIVACY.md)

MIT License。来源与许可见 [第三方声明](../THIRD_PARTY_NOTICES.md)。
