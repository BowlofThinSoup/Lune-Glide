# 0.2.0 六种光标特效验证

本机 Apple M5、32 GiB、macOS arm64，Chrome 156.0.8078.74、IDEA 2026.2.3 / build 262.10968.63。数据为短时基准，不能代表整个 IDE、GPU、窗口服务器或日常能耗；与 0.1.1 的不同浏览器版本数据不可直接比较。

## VS Code 渲染器

完整生产渲染器运行于独立 Chrome 的 Monaco 结构测试页面。1200×700 CSS px、DPR 2，60 次/秒交替长距离跳转，默认参数；每组 2 秒，交替启停顺序重复 2 次，表中为中位数。主线程任务占用来自 CDP TaskDuration / 实际时长，并非操作系统的进程 CPU 采样。

| 场景 | 关闭时主线程占用 | 开启时主线程占用 | 配对增量（百分点） | rAF P95 |
|---|---:|---:|---:|---:|
| idle | 0.86% | 0.98% | +0.13 | 16.8 ms |
| moving-1 | 3.37% | 4.74% | +1.37 | 16.7 ms |
| moving-20 | 3.28% | 7.18% | +3.89 | 16.7 ms |
| railgun-1 | 2.75% | 5.93% | +3.18 | 16.8 ms |
| torpedo-1 | 2.75% | 8.56% | +5.81 | 16.8 ms |
| pixiedust-1 | 2.34% | 8.13% | +5.79 | 16.8 ms |
| sonicboom-1 | 1.92% | 4.97% | +3.05 | 16.8 ms |
| ripple-1 | 2.15% | 5.24% | +3.09 | 16.8 ms |
| wireframe-1 | 3.15% | 5.53% | +2.38 | 16.8 ms |
| combined-20 | 4.53% | 10.69% | +6.15 | 16.8 ms |

静止期间插件动画帧增量为 0；停止移动、粒子结束后，所有场景的动画帧计数均停止增长。基准无原生闪烁；另有浏览器回归覆盖原生 expand 闪烁。60 次注入/释放后节点数均为 28、文档数为 1，GC 后 JS 堆各批次均为 1,433,876 字节，未观察到增长。单个 Canvas 像素缓冲约 **12.82 MiB**，不含合成器副本；此内存静止时保留，分屏编辑器会增加 Canvas 数量。

## IDEA 核心绘制

生产 Motion、Vfx、CursorPainter 在 1200×700 逻辑尺寸 / 2× Java2D 离屏图像上运行。每帧清屏，默认参数、256 粒子上限；预热 300 帧，以下场景各测 300 帧并重复 2 次。CPU 列由绘图线程 CPU 时间推算以 60 FPS 持续运行的单核占用，100% 表示占满一个核心。它排除原生编辑器重绘、glass-pane 合成、GPU 和窗口服务器，不能和浏览器列直接比较。P95 取两轮中较大值。

| 模式 | 光标数 | 每帧 CPU | P95 绘制耗时 | 推算单核占用 |
|---|---:|---:|---:|---:|
| none | 1 | 0.312 ms | 0.666 ms | 1.87% |
| none | 20 | 2.176 ms | 4.061 ms | 13.05% |
| railgun | 1 | 1.811 ms | 3.010 ms | 10.87% |
| railgun | 20 | 3.020 ms | 4.036 ms | 18.12% |
| torpedo | 1 | 1.379 ms | 1.556 ms | 8.28% |
| torpedo | 20 | 2.905 ms | 3.079 ms | 17.43% |
| pixiedust | 1 | 0.297 ms | 0.313 ms | 1.78% |
| pixiedust | 20 | 1.904 ms | 1.988 ms | 11.43% |
| sonicboom | 1 | 0.249 ms | 0.273 ms | 1.49% |
| sonicboom | 20 | 1.831 ms | 1.910 ms | 10.98% |
| ripple | 1 | 0.244 ms | 0.263 ms | 1.46% |
| ripple | 20 | 1.827 ms | 1.878 ms | 10.96% |
| wireframe | 1 | 0.245 ms | 0.266 ms | 1.47% |
| wireframe | 20 | 1.840 ms | 1.939 ms | 11.04% |
| combined | 1 | 0.996 ms | 1.061 ms | 5.97% |
| combined | 20 | 2.633 ms | 2.761 ms | 15.79% |

20 光标全部模式另测 120 FPS；多模式共享粒子上限，因此组合负载不等于各模式之和，后来的粒子可能淘汰较早模式的粒子。高亮另有 256 个的编辑器上限。20 光标下描边粒子的绘制成本明显，建议通常选择一种粒子模式，并按需要降低粒子数量。离屏绘制结果不代表完整 IDEA 窗口 CPU，也没有测得插件独立 RSS。

## 回归与兼容性

- 19 项 TypeScript 单元测试、20 项浏览器集成测试、12 项 Java 核心测试通过。
- 真实 IDEA 无界面平台回归通过：六种特效实际绘制、尾迹独立寿命、静止计时器停止、paint-before-event 只发射一次、IdeaVim 颜色继承边界、缩放、多光标、失焦、输入法、禁用/减少动态效果恢复。
- 独立审查提出的两处问题均已先复现后修复：关闭输入动画不再吞掉形状变化特效；VS Code 原生 expand 闪烁不再将光标缩放识别为位置变化或移除光标。
- Plugin Verifier：对 IU-262.10968.63 兼容；仍有 5 处内部 API、2 处实验 API 使用，不表示其他 IDEA 版本兼容或市场审核通过。
- Canvas 六种模式的实际截图已检查。Java2D/Canvas 与原版 Skia 的抗锯齿和颜色合成存在差异，不承诺逐像素一致。

## 复现

```sh
npm test
npm run package
CHROMIUM_PATH='/Applications/Google Chrome.app/Contents/MacOS/Google Chrome' npm run test:browser
CHROMIUM_PATH='/Applications/Google Chrome.app/Contents/MacOS/Google Chrome' BENCH_SECONDS=2 BENCH_REPEATS=2 npm run benchmark
python3 jetbrains-neovide-cursor/scripts/build.py --test
python3 jetbrains-neovide-cursor/scripts/smoke.py
'/Applications/IntelliJ IDEA.app/Contents/jbr/Contents/Home/bin/java' -Djava.awt.headless=true -cp jetbrains-neovide-cursor/build/test-classes:jetbrains-neovide-cursor/build/classes dev.lune.cursor.VfxPerformanceTest docs/performance/idea-vfx.json
```

原始数据：[浏览器](renderer-vfx.json)、[Java2D](idea-vfx.json)。字体连字、Emoji/字体回退和平滑滚动使用编辑器原生能力；见[使用说明](../usage.md)。
