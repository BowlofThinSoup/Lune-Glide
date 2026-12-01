# Lune Glide

![Lune Glide](assets/icon.png)

**流光 · 让光标如流光般滑行。**

为 **IntelliJ IDEA** 和 **VS Code** 带来 Neovide 风格的流畅光标动画：四角弹簧拖尾、多光标同步、恒定外观不闪烁，以及 Railgun、Torpedo、Pixiedust、Sonic Boom、Ripple、Wireframe 六种可自由组合的视觉特效。

## 核心特性

- **四角弹簧拖尾**：移植自 Neovide 的四角独立弹簧算法，支持自定义动画时长、短移动时长与前后缘拖尾强度。
- **六种可组合特效**：默认关闭（与 Neovide 一致），可按需自由勾选或数组组合，粒子与高亮独立收尾。
- **恒定外观不闪烁（Steady Cursor）**：默认开启，移动与静止时保持一致的光标颜色与透明度，消除切换闪烁感；静止后自动停止动画刷新，无空闲性能开销。
- **多光标与输入体验**：原生支持多光标编辑、窗口缩放与分屏；输入法（IME）组合输入及失焦时自动回退原生光标。

## 安装与快速上手

安装包可在 [GitHub Releases](https://github.com/BowlofThinSoup/Lune-Glide/releases) 下载。

### IntelliJ IDEA（2026.2.x）

1. 下载 JetBrains 版安装包 `lune-glide-jetbrains-<version>.zip`（无需解压）。
2. 打开 **Settings → Plugins → ⚙️ → Install Plugin from Disk…** 选择该 ZIP 文件。
3. 按提示重启 IDEA 即可生效。

- **配置入口**：**Settings → Editor → Lune Glide**
- **快捷开关**：菜单栏 **View → Lune Glide: Toggle Animation**，或通过 Find Action（`⌘⇧A` / `Ctrl+Shift+A`）搜索同名动作一键开关。
- 更多 IDEA 专属细节见 [IntelliJ IDEA 使用与配置指南](jetbrains-neovide-cursor/README.md)。

### VS Code

1. 下载 `lune-glide-vscode-<version>.vsix`。
2. 在扩展视图右上角菜单中选择 **Install from VSIX…** 安装。
3. 打开命令面板运行 **Lune Glide: Enable**，确认后重载窗口。

- **配置入口**：命令面板运行 **Lune Glide: Settings**（或在 User Settings 中配置 `neovideCursor.*`），修改后运行 **Lune Glide: Apply Settings** 并重载窗口。
- **升级与卸载提醒**：VS Code 版通过可逆方式注入本机工作台文件，可能触发安装完整性提示。升级 VS Code 后请运行 **Lune Glide: Repair After VS Code Update**；**卸载扩展前请务必先执行 `Lune Glide: Disable (Restore Native Cursor)` 并重载窗口**。详见 [VS Code 使用与恢复说明](docs/usage.md)。

## 配置说明

### 1. 基础与动画参数

| 配置项（IDEA 设置项 / VS Code 键名） | 默认值 | 范围 | 说明 |
| --- | --- | --- | --- |
| 启用光标动画（IDEA 专属） | 开启 | 开关 | 控制是否启用 Lune Glide 光标动画 |
| 恒定外观，不闪烁 / `neovideCursor.steadyCursor` | 开启 | 开关 | 静止与移动保持一致外观，不运行空闲计时器；关闭后恢复原生闪烁 |
| 输入时启用短动画 / `neovideCursor.animateTyping` | 开启 | 开关 | 连续打字或相邻字符移动时是否播放短动画 |
| 减少动态效果 / `neovideCursor.respectReducedMotion` | IDEA 默认关闭<br>VS Code 默认开启 | 开关 | 开启后使用原生光标（VS Code 跟随系统“减少动态效果”设置） |
| 动画使用方块光标（IDEA 专属） | 关闭 | 开关 | 移动动画期间以方块形式渲染光标（VS Code 可配合 `"editor.cursorStyle": "block"`） |
| 动画时长 / `neovideCursor.animationLength` | `0.15` | `0–1` 秒 | 长距离光标移动的弹簧动画时长，与 Neovide 默认一致 |
| 短移动时长 / `neovideCursor.shortAnimationLength` | `0.04` | `0–1` 秒 | 同行相邻字符等短距离移动的动画时长 |
| 拖尾强度 / `neovideCursor.trailSize` | `1.0` | `0–1` | 前后缘差速比例；`1` 为 Neovide 默认拉伸拖尾，`0` 为四角同步移动 |

### 2. 视觉特效（默认关闭，支持自由组合）

在 IDEA 中可直接多选勾选；在 VS Code 中通过 `neovideCursor.vfx` 设置单个名称或数组（如 `["railgun", "ripple"]`）：

| 特效名称 | 配置值 | 类型 | 视觉风格 |
| --- | --- | --- | --- |
| **Railgun / 螺旋** | `railgun` | 粒子 | 沿移动轨迹喷射螺旋旋转粒子束 |
| **Torpedo / 鱼雷** | `torpedo` | 粒子 | 沿轨迹发射方向性推进粒子 |
| **Pixiedust / 星尘** | `pixiedust` | 粒子 | 轻盈散落的星尘微粒 |
| **Sonic Boom / 冲击波** | `sonicboom` | 高亮 | 落点向外扩散的冲击波高亮 |
| **Ripple / 涟漪** | `ripple` | 高亮 | 落点柔和扩散的水波涟漪 |
| **Wireframe / 线框** | `wireframe` | 高亮 | 落点扩散的几何线框轮廓 |

### 3. 特效与粒子参数

| 配置项（IDEA 设置项 / VS Code 键名） | 默认值 | 范围 | 说明 |
| --- | --- | --- | --- |
| 特效透明度 / `neovideCursor.vfxOpacity` | `200` | `0–255` | 控制粒子与高亮的透明度，不影响光标本体 |
| 粒子寿命 / `neovideCursor.particleLifetime` | `0.5` | `0.05–2` 秒 | 粒子存续时长，光标停下后会自然消散 |
| 高亮寿命 / `neovideCursor.highlightLifetime` | `0.2` | `0–2` 秒 | Sonic Boom / Ripple / Wireframe 持续时长；设为 `0` 关闭高亮 |
| 粒子密度 / `neovideCursor.particleDensity` | `0.7` | `0–100` | 光标每移动一个行高产生的粒子数量（按每种粒子特效计算） |
| 粒子速度 / `neovideCursor.particleSpeed` | `10` | `0–200` | 粒子扩散或运动速度 |
| 螺旋相位 / `neovideCursor.particlePhase` | `1.5` | `0–20` | Railgun 螺旋轨迹相位参数 |
| 旋转强度 / `neovideCursor.particleCurl` | `1.0` | `0–20` | 粒子速度旋转弯曲倍率 |
| 每个编辑器粒子上限 / `neovideCursor.particleCount` | `256` | `0–256` | 单个编辑器内所有光标与特效共享的最大存活粒子数 |

### 推荐配置组合

- **清爽流光（默认）**：关闭所有特效，`animationLength = 0.15`，`trailSize = 1.0`，开启恒定外观，专注流畅拖尾。
- **柔和星尘**：开启 `Pixiedust + Ripple`，`vfxOpacity = 160`，`particleDensity = 0.6`，`particleLifetime = 0.45`。
- **敏捷极简**：关闭所有特效，`animationLength = 0.10`，`shortAnimationLength = 0.03`，`trailSize = 0.7`，响应更利落。

> **提示**：VS Code 推荐在 User Settings 中配置 `"editor.cursorStyle": "block"`，四角拖尾观感更明显；两个编辑器均不替换原生文字和滚动渲染，可按需开启编辑器自带的字体连字（Ligatures）与平滑滚动（Smooth Scrolling）。

## 兼容性与支持范围

- **实机验证环境**：macOS、IntelliJ IDEA 2026.2.3、VS Code 1.143.0。
- **IntelliJ IDEA**：当前版本限定兼容 `build 262.*`（2026.2.x），不修改 IDE 安装文件，支持正常禁用与卸载，兼容 IdeaVim 模式切换与光标配色。
- **暂不支持**：VS Code Web、内置终端及 Notebook 单元格。

## 相关文档

[IntelliJ IDEA 指南](jetbrains-neovide-cursor/README.md) · [VS Code 使用与恢复](docs/usage.md) · [更新记录](CHANGELOG.md) · [开发与验证](docs/development.md) · [隐私说明](PRIVACY.md) · [问题反馈](https://github.com/BowlofThinSoup/Lune-Glide/issues)

MIT License。动画算法来源与许可见 [第三方声明](THIRD_PARTY_NOTICES.md)。
