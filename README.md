# FrameTune

Performance and graphics tuning for Meta Quest headsets, right inside the headset: per-game profiles, refresh rate, resolution, foveation, sharpness, color tone, automatic battery saver and heat guard.

> FrameTune is not a Meta app and is not affiliated with Meta. "Meta Quest" is only used to say which headsets it works with.

## What it does
- **Profiles**: Saver, Balanced, Competitive and Quality, plus your own. Each game can have its own profile, applied when the game opens.
- **Automatic**: switches to Saver on low battery and steps down a level if the chip gets hot.
- **Statistics**: play time and battery drain per hour for each game (stored only on your headset).
- **Expert**: every `debug.oculus.*` system key, with a warning.
- **Languages**: English, Español, Português, Français and Deutsch (button at the bottom of the sidebar).
- **Styles**: FrameTune, Dark blue and Black.

It only changes `debug.oculus.*` properties, which are cleared on restart if you pause the app. It never touches Guardian or system partitions.

## Tested headsets
| Headset | Status |
|---|---|
| Quest 3S | Tested and calibrated |
| Quest 2 | Tested (Competitive runs at 90 Hz: it can't hold 120 in demanding games) |
| Quest 3 / Pro | Not tested |

## Installation
You need a PC **only once**, and developer mode turned on for the headset.

1. Download `FrameTune-<version>-installer.zip` from Releases and unzip it.
2. Connect the headset over USB and double-click `install-frametune.bat`.
3. Inside the headset, accept "Allow USB debugging?" with **Always allow**.

The installer installs the app, grants its permission and turns on wireless debugging. After that, the app reconnects by itself after every restart.

Already using SideQuest? Install the APK with SideQuest and run the two commands shown in the app's **Connection** screen.

## Bugs
In the app: **Connection → Something wrong? → Create report**, and send it to **nyrexx_** on Discord.

## License
Apache 2.0 (see `LICENSE`). Uses libadb-android (Apache 2.0), Conscrypt (Apache 2.0), Bouncy Castle (MIT license), Jetpack Compose and kotlinx (Apache 2.0).

Use at your own risk: it changes hidden system settings. If anything goes wrong, **Factory reset** on the Home screen removes them all.
