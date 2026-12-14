# FrameTune privacy

**FrameTune does not collect any data, store it outside your headset, or send it anywhere.**

- No accounts, ads, analytics or trackers.
- It only connects to the debugging service (ADB) of **your own headset**: `127.0.0.1` or the headset's address on your network, which the library checks belongs to the headset itself. Never to the internet or other devices.
- Android requires the `INTERNET` permission to open any connection, including local ones; FrameTune does not use it to reach the internet.
- Your profiles, options and statistics are stored only on the headset. The backup and the bug report are files in the Downloads folder that **you** choose whether to share.
- The bug report includes: app version, headset model and system version, your options and active profile, and the app's own latest log messages. It contains no data from other apps.

Questions: nyrexx_ on Discord.
