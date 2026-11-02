# Lune Glide

![Lune Glide](assets/icon.png)

**流光 · 让光标如流光般滑行。**

为 VS Code 和 IntelliJ IDEA 带来 Neovide 风格的流畅光标动画：四角弹簧、柔和拖尾、多光标，以及 Railgun、Torpedo、Pixiedust、Sonic Boom、Ripple、Wireframe 六种可组合特效。

## 安装与使用

安装包见 [GitHub Releases](https://github.com/BowlofThinSoup/Lune-Glide/releases)。

- **VS Code**：通过 **Install from VSIX…** 安装 `.vsix`，运行 **Lune Glide: Enable** 并重载窗口。通过 **Lune Glide: Settings** 调整效果。
- **IntelliJ IDEA 2026.2.x**：通过 **Settings → Plugins → Install Plugin from Disk…** 安装 JetBrains `.zip`，按提示重启。在 **Settings → Editor → Lune Glide** 中调整效果。

特效默认关闭，与 Neovide 一致。在 Lune Glide 设置中选择特效；粒子可调节密度、速度、寿命、透明度和旋转强度。光标停下后，特效自然消散，结束后停止动画刷新。

## 使用提示

VS Code 版会修改本机工作台文件，可能出现安装完整性提示。升级 VS Code 后运行 **Lune Glide: Repair After VS Code Update**；卸载前先执行 **Lune Glide: Disable (Restore Native Cursor)** 并重载窗口。[详细使用与恢复说明](docs/usage.md)。

两个版本均默认开启 **Steady cursor / 恒定外观，不闪烁**，保持移动与静止的光标颜色一致；关闭此选项可恢复原生闪烁。IDEA 版可正常禁用或卸载，升级后按提示重启。

当前实机验证环境为 macOS、VS Code 1.143.0 和 IntelliJ IDEA 2026.2.3；IDEA 版限定 build 262.*。VS Code Web、终端和 Notebook 暂不支持。

[更新记录](CHANGELOG.md) · [问题反馈](https://github.com/BowlofThinSoup/Lune-Glide/issues) · [隐私说明](PRIVACY.md) · [开发文档](docs/development.md)

MIT License。动画算法来源与许可见 [第三方声明](THIRD_PARTY_NOTICES.md)。
