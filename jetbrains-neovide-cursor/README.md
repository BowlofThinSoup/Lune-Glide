# Lune Glide — IntelliJ IDEA

**流光 · 让光标如流光般滑行。**

为 IntelliJ IDEA 打造的原生 Neovide 风格光标动画插件：四角弹簧柔和拖尾、多光标同步、恒定外观不闪烁，以及六种可自由组合的粒子与高亮特效。完全基于 IntelliJ 平台扩展机制实现，**无需修改 IDE 安装文件**，可随时正常禁用或卸载。

## 核心特性

- **Neovide 四角弹簧拖尾**：还原 Neovide 的四角独立弹簧动效，支持自定义长短移动时长与拖尾强度。
- **恒定外观不闪烁（Steady Cursor）**：默认开启，移动与静止时保持一致的光标颜色和透明度；光标静止后自动停止动画计时器，且不改动 IDEA 全局闪烁设置。
- **六种可组合视觉特效**：内置 Railgun、Torpedo、Pixiedust、Sonic Boom、Ripple、Wireframe，默认关闭，支持任意多选组合并独立完成收尾动画。
- **原生体验与高兼容性**：自动贴合原生光标高度、位置与编辑器缩放；支持多光标、IdeaVim 模式切换（保留主题与自定义光标颜色）、输入法（IME）组合及失焦自动恢复。

## 安装与升级

> **兼容版本**：适用于 **IntelliJ IDEA 2026.2.x（`build 262.*`）**，已在 IntelliJ IDEA 2026.2.3 实机验证。

1. 从 [GitHub Releases](https://github.com/BowlofThinSoup/Lune-Glide/releases) 下载已发布的安装包，或使用本地构建产物 `build/distributions/lune-glide-jetbrains-0.2.1.zip`。
2. 打开 **Settings → Plugins → ⚙️ → Install Plugin from Disk…**，直接选择 ZIP 文件（无需解压）。
3. 按提示重启 IDEA。

**升级与卸载**：升级新版本后请按提示重启 IDEA；如需停用或移除，直接在插件列表中禁用或卸载即可，不会残留任何 IDE 文件修改。

## 快捷开关

- **菜单栏**：**View → Lune Glide: Toggle Animation**
- **快捷动作**：按 `⌘⇧A`（macOS）或 `Ctrl+Shift+A`（Windows/Linux）打开 Find Action，搜索 `Lune Glide: Toggle Animation` 即可一键开启或关闭动画。
- 如需快捷键，可在 **Settings → Keymap** 中搜索 `Lune Glide: Toggle Animation` 自行绑定。

## 配置说明

打开 **Settings → Editor → Lune Glide** 调整所有参数，点击 **Apply / OK** 后立即生效。

### 1. 基础与动画设置

| 设置项 | 默认值 | 范围 | 说明 |
| --- | --- | --- | --- |
| **Enable Lune Glide cursor animation / 启用光标动画** | 开启 | 开关 | 插件动画总开关 |
| **Steady cursor (no blinking or fading) / 恒定外观，不闪烁** | 开启 | 开关 | 移动与静止保持一致外观、不闪烁且静止时不运行计时器；取消勾选恢复停止时的原生闪烁 |
| **Animate typing and short moves / 输入时启用短动画** | 开启 | 开关 | 连续打字或同行短距离移动时是否启用短动画 |
| **Reduce motion (use native cursor) / 减少动态效果** | 关闭 | 开关 | 开启后立即回退为 IDEA 原生光标 |
| **Use a block for animation / 动画使用方块光标** | 关闭 | 开关 | 仅在光标移动动画期间使用方块形态，拖尾更醒目 |
| **Animation length (seconds) / 动画时长** | `0.15` | `0–1` 秒 | 长距离跳转的弹簧动画时长（Neovide 默认值） |
| **Short movement (seconds) / 短移动时长** | `0.04` | `0–1` 秒 | 相邻字符等短距离移动的动画时长 |
| **Trail size (0–1) / 拖尾强度** | `1.0` | `0–1` | 前后缘差速强度；`1` 最接近 Neovide 默认拉伸感，`0` 为四角同步移动 |

### 2. 特效选择（可自由组合）

特效默认全部关闭，与 Neovide 保持一致。勾选以下任意一项或多项即可组合生效：

- **粒子类**：
  - **Railgun / 螺旋**：沿移动轨迹产生螺旋旋转粒子束
  - **Torpedo / 鱼雷**：沿移动方向喷射推进粒子
  - **Pixiedust / 星尘**：轻盈散落的星尘微粒
- **高亮扩散类**：
  - **Sonic Boom / 冲击波**：落点向外扩散的冲击波光效
  - **Ripple / 涟漪**：落点柔和扩散的水波涟漪
  - **Wireframe / 线框**：落点扩散的几何线框轮廓

### 3. 特效与粒子参数

| 设置项 | 默认值 | 范围 | 说明 |
| --- | --- | --- | --- |
| **Effect opacity (0–255) / 特效透明度** | `200` | `0–255` | 粒子与高亮的透明度，不影响光标本体颜色 |
| **Particle lifetime (s) / 粒子寿命** | `0.5` | `0.05–2` 秒 | 粒子存活时间，光标停下后自然消散 |
| **Highlight lifetime (s, 0 = off) / 高亮寿命** | `0.2` | `0–2` 秒 | Sonic Boom / Ripple / Wireframe 持续时长；设为 `0` 关闭高亮 |
| **Particle density / 粒子密度** | `0.7` | `0–100` | 光标每移动一个行高生成的粒子数（每种粒子特效单独计算） |
| **Particle speed / 粒子速度** | `10` | `0–200` | 粒子运动速度 |
| **Railgun phase / 螺旋相位** | `1.5` | `0–20` | 仅作用于 Railgun 的螺旋相位参数 |
| **Particle curl / 旋转强度** | `1.0` | `0–20` | 粒子速度方向的旋转弯曲强度 |
| **Particles per editor / 每个编辑器粒子上限** | `256` | `0–256` | 单个编辑器内所有光标与特效共享的存活粒子总数上限 |

### 推荐搭配方案

- **清爽原生流光（默认）**：不勾选特效，`动画时长 0.15`，`短移动时长 0.04`，`拖尾强度 1.0`，开启 **恒定外观**。
- **微光星尘**：勾选 **Pixiedust / 星尘** + **Ripple / 涟漪**，`特效透明度 160`，`粒子密度 0.6`，`粒子寿命 0.45`。
- **高能螺旋**：勾选 **Railgun / 螺旋** + **Sonic Boom / 冲击波**，开启 **动画使用方块光标**，保持默认粒子参数。
- **极速干脆**：不勾选特效，`动画时长 0.10`，`短移动时长 0.03`，`拖尾强度 0.7`。

> **视觉体验建议**：可在 IDEA 的 **Settings → Editor → Font** 中开启 **Enable ligatures**（字体连字），并在 **Settings → Editor → General** 中调整 **Smooth scrolling**（平滑滚动），与光标动画搭配使用。

## 常见问题

- **静止时会消耗 CPU 吗？**
  不会。无论是恒定模式还是原生闪烁模式，光标与特效完成收尾后都会立即停止动画计时器。
- **是否兼容 IdeaVim？**
  兼容。插件在隐藏原生光标绘制期间会保留原有颜色信息，避免 IdeaVim 切换 Normal / Insert 等模式时出现光标颜色丢失或不可见的问题。
- **使用中文输入法或窗口失焦时表现如何？**
  输入法组合输入（IME）以及编辑器失焦时会自动恢复原生光标渲染，确保候选词定位与视觉反馈正常。
- **配置保存在哪里？**
  配置由 IntelliJ 平台持久化保存在 IDEA 配置目录下的 `neovide-cursor.xml` 中，升级插件不会丢失已有设置。

## 相关链接

[项目主页](../README.md) · [更新记录](../CHANGELOG.md) · [开发与验证](../docs/development.md) · [问题反馈](https://github.com/BowlofThinSoup/Lune-Glide/issues) · [隐私说明](../PRIVACY.md)

MIT License。来源与许可见 [第三方声明](../THIRD_PARTY_NOTICES.md)。
