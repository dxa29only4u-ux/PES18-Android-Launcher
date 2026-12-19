# DEX method inventory
Source: supplied APK classes.dex, method ID table. Static inspection only; not a runtime test.

Class: com.pes2018.port.PesActivity

```
nativeGetHudStats(float[]) -> int
nativeGetTouchSprites(float[]) -> int
nativeInputLogPending() -> void
nativeMappedPad(int, String, boolean, int, float[]) -> void
nativeReloadTouchLayout() -> void
nativeSetBatteryTemperature(float) -> void
nativeSetColorGrade(float, float, float) -> void
nativeSetHudExternal(boolean) -> void
nativeSetPaused(boolean) -> void
nativeSetTouchOpacity(float) -> void
nativeSetTouchSpritesExternal(boolean) -> void
nativeTacticSteps(int) -> void
nativeTextInputDone(boolean, String) -> void
```

DEX strings include touch_layout.txt, hud.txt, touch_a, touch_b, touch_stick, touch_stick_knob, touch_dpad, touch_lb, touch_rb, touch_lt, touch_rt, touch_start, touch_back, touch_menu, touch_r3, touch_x, touch_y, touch_tactic, touch_none.

These are method prototypes, not verified semantics. Static vs instance, native registration, array layout, file grammar and call order still require inspection. Do not invoke these methods from a new activity until lifecycle and native initialization are understood. Preserve original APK as rollback baseline.
