# Initial APK inventory

Source: user-supplied PES_2018_P_com.pes2018.port_V_v1.0-18.12.1414.apk. Inventory only; no runtime testing.

## Observed
- Single classes.dex; arm64-v8a native libraries: libmain100.so, libmain105.so, libarchive-jni.so, libfile_redirect_hook.so, libgsl_alloc_hook.so, libhook_impl.so, libmain_hook.so.
- Assets include assets/spirv/nr_pipeline_recipes.bin, nr_pipeline_recipes_sem_bindless.bin, nr_spirv_seed.bin and language CPK files.
- DEX contains com.pes2018.port.PesActivity, LauncherActivity, ControlsEditorActivity, HudEditorActivity and org.libsdl.app.SDLActivity.
- Both main libraries export JNI symbols for PesActivity nativeSetTouchSpritesExternal, nativeSetHudExternal, nativeReloadTouchLayout, nativeSetTouchOpacity, nativeGetTouchSprites and nativeGetHudStats.

## Integration plan
Preserve original runtime and SDL lifecycle. Investigate Java/JNI signatures and asset formats before replacing UI or controls. Export names alone do not establish argument types, behavior or support for arbitrary layouts. Keep original APK and runtime binaries local; do not commit them without redistribution rights.

## Pending
Decode manifest and DEX method signatures; trace layout loading, control event path and external asset formats. Validate on device before replacing original UI. No standalone renderer SDK has been established.
