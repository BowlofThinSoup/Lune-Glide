# Changelog

## 0.2.1 — IntelliJ IDEA (2026-11-04)

- Removed five Internal API usages reported by JetBrains Marketplace: the app-started callback and EditorView caret metrics.
- Initialize through editor creation and dynamic plugin loading; calculate short-caret height and positioning using standard font metrics.
- Added 96 native geometry comparisons across font sizes and line spacing, plus automatic editor attachment coverage.
- Added `jetbrains-neovide-cursor/scripts/verify.py` to reject incompatible builds and Internal API usage before submission.
- VS Code remains at 0.2.0.

## 0.2.0 — unreleased

- Ported all six Neovide 0.16.2 cursor effects to both plugins: Railgun, Torpedo, Pixiedust, Sonic Boom, Ripple and Wireframe.
- Added effect combinations, opacity, lifetime, density, speed, phase and curl controls; effects remain disabled by default as in Neovide.
- Kept particle/highlight animation alive independently of the spring, with a shared per-editor particle budget and no animation loop after settling.
- Added steady cursor appearance to VS Code; retained IDEA no-blink and IdeaVim color fixes.

## 0.1.5 — IntelliJ IDEA (unreleased)

- Fixed invisible cursors after enabling IdeaVim or switching modes. Native caret suppression now preserves its color so IdeaVim cannot inherit an injected transparent color.
- Added real-platform regression coverage for IdeaVim 2.34.0's color-preserving shape updates, including theme colors and custom colors.

## 0.1.4 — IntelliJ IDEA (unreleased)

- Added **Steady cursor**, enabled by default: the same color and opacity while moving and at rest, without blinking or fading.
- Removed the animation-to-native brightness jump in steady mode while retaining readable text beneath block carets.
- Kept the animation timer stopped at rest. Restored native rendering on focus loss, IME composition, reduced motion, disabling, and disposal.
- Retained the native blinking behavior as an opt-out in settings without changing global editor preferences. The VS Code edition remains at 0.1.3.

## 0.1.3 — 2026-11-02

First public release of **Lune Glide**, formerly Neovide Cursor.

- Unified the VS Code and IntelliJ IDEA plugin names, settings labels, commands, and original cursor-trail icons.
- Preserved plugin IDs, command IDs, and configuration keys so existing installations keep their settings.
- Included the IDEA native-caret geometry fix: animated height, vertical offset, and zoom-scaled bar width match the resting caret.
- Added public source, support, and license links.

### Installation

- **VS Code:** install `lune-glide-vscode-0.1.3.vsix`, run **Lune Glide: Enable**, and reload the window. This experimental desktop extension uses reversible workbench injection. Run **Disable (Restore Native Cursor)** before uninstalling. Tested baseline: VS Code 1.143.0 on macOS; other versions and operating systems are not fully validated.
- **IntelliJ IDEA 2026.2.x:** use **Settings → Plugins → Install Plugin from Disk…** with `lune-glide-jetbrains-0.1.3.zip`, then restart IDEA if requested. Configure **Settings → Editor → Lune Glide**. Compatibility is limited to build 262.*.

If IDEA still displays **Neovide Cursor**, check the installed version and restart after upgrading. The old internal ID `dev.lune.neovide-cursor` and installation directory are retained for upgrade compatibility; they are not the display name.

This release provides Neovide-inspired four-corner spring motion, not pixel-identical reproduction of every Neovide effect. Marketplace availability is separate from GitHub Release availability.
