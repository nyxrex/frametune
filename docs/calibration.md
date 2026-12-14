# Calibration

## Quest 3S (panther), firmware 4183210024500610, 2026-12-13
- **Display:** 3664×1920, panel "boe eos 4k 90", default mode 90 Hz. Modes: 72, 80, 90, 96, 100, 120.
  `debug.oculus.refreshRate` changes `mActiveRenderFrameRate` live.
- **Temperature:** `/sys/class/thermal` is not readable from shell; `dumpsys thermalservice` is.
  Chip: `soc-usr`; GPU: `gpuss-0..n`; battery: `battery`. The heat guard reads `soc-usr` through the app's shell.
- **Battery:** `ACTION_BATTERY_CHANGED` (no ADB needed).

### In-game (Gorilla Tag)
Method: setprop, restart the game, compare what the player sees plus `adb exec-out screencap` shots of the same spot.

| Key | Result | In the app |
|---|---|---|
| brightnessScale, desaturationFactor, forceAdaptiveNightDisplay | no visible effect | Expert only |
| colorScale | applies on launch; takes `R,G,B` (`1.0,1.0,0.5` warm, `0.5` cold/greenish) | "Color tone": Warm / Very warm / Cold |
| textureWidth/Height | 1000×1050 very blurry; 2112×2208 sharper, 115-120 FPS, GPU ~74 % | options 1440-2112 × 1536-2208 |
| forceSpaceWarp (and adaptive) | VrApi `SP=N/N/N`, no change | Expert only |
| taa.sharpening 1 | slightly sharper, on launch | kept, needsLaunch |
| msaaLevel 4 | blurrier, noisy edges at mid distance | kept, with a warning |
| foveation.level 0 vs 3 | no difference in shots or FPS: the game sets its own | kept, "depends on the game" |
| forceBicubic | no difference in shots | Expert only |

Temperature: the "Cached temperatures" section of `dumpsys thermalservice` is frozen; use "Current temperatures from HAL". 30 min at 120 Hz: GPU average 64.6 °C, max 72.9 °C; the system throttles at 89/92/95 °C. App threshold: 80 °C (60-88).

## Quest 2 (hollywood, Android 14), 2026-12-13
- Hz: the Display only reports 90, but `debug.oculus.refreshRate` accepts 72/80/90/120 (measured with `mActiveRenderFrameRate`). The app uses `HeadsetModel.rates`.
- Temperature: no `soc-usr`; there are `cpuss-*-usr` and `gpuss-*-usr` (throttle at 95 °C). The app takes the hottest.
- Gorilla Tag at 120 Hz, ~5 min on cable: chip 62 → 72.8 °C, GPU max 66.7 °C, battery 97 → 94 %, no throttling. 85-105 FPS, never 120, so Competitive runs at 90 Hz on Quest 2.
