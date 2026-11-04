# IDEA 0.2.1 verification — 2026-11-04

Marketplace reported five Internal API usages in 0.2.0. All five are removed from the production plugin:

- `AppLifecycleListener.appStarted()` and its descriptor registration removed. The existing `EditorFactoryListener.editorCreated()` initializes/attaches the service when an editor opens. Dynamic plugin loading still initializes existing editors.
- `EditorImpl.getView()`, the `EditorView` type, `getCaretHeight()` and `getTopOverhang()` replaced with standard `JComponent.getFontMetrics()` height and public editor line height. Odd and negative line spacing preserve native integer rounding.
- The unannotated `EditorImpl.getScale()` remains to match native bar width under zoom; it is not an Internal API finding in the checked SDK. No reflective API access is used in production.

## Evidence

Plugin Verifier 1.411 against IntelliJ IDEA IU-262.10968.63 (2026.2.3): **Compatible, zero Internal API usages**, one Experimental API usage: `Editor.getStickyLinesPanelHeight()` for viewport clipping. Experimental does not mean stable; compatibility remains restricted to 262.* and needs rechecking on future releases. This result does not claim marketplace approval or verification on 2026.2.4.

- `python3 scripts/build.py --test`: 12 core tests passed.
- `python3 scripts/smoke.py`: actual isolated IDEA runtime passed editor attachment without explicit test attachment or appStarted; 96 geometry comparisons across 12/16.5/24 font sizes, .8/1/1.35/1.8 spacing, short/full-height cursors, DEFAULT/BAR/BLOCK/UNDERSCORE shapes. Includes zoom and hidden-geometry preservation.
- Existing actual-editor six-effect drawing/tail, steady appearance, idle timer, focus/IME, reduced motion, multi-caret and IdeaVim color-inheritance boundary regressions passed. This does not load the complete IdeaVim plugin into the test runtime.
- `scripts/verify.py` rejected original 0.2.0 with five Internal API usages (exit 1), and accepted 0.2.1 (exit 0). It fails closed on missing verdicts, verifier errors, incompatibility or any Internal API usage. Per-run cache/report directories isolate verifier processes.
- Test-only native geometry oracles still access platform internals; these classes and test entrypoints are excluded from the distributable.

## Repeat the release gate

After building, supply an official JetBrains Plugin Verifier CLI JAR:

```sh
python3 scripts/verify.py --verifier /path/to/verifier-cli.jar
```

Use `--package` to check an explicit ZIP and `--idea-home` to check another installed IDE. Reports are preserved under `build/plugin-verifier-*/reports`.

SHA-256 (`lune-glide-jetbrains-0.2.1.zip`): `c4ab015cb1c9e18f1ac3506df54f335dc097782cbe29ed2c44c6196bdd33e324`.
