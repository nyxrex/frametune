# How the app gets a shell on its own headset (Quest 3S, firmware 4183210024500610)

## Licenses
- libadb-android 3.1.1 (JitPack): GPL-3.0-or-later **or** Apache-2.0, at your choice, so the app can ship under Apache-2.0. It pulls in an LGPL dependency (spake2).
- Conscrypt: Apache-2.0. BouncyCastle (bcpkix/bcprov jdk15to18): MIT.
- sun-security-android was dropped: it does not build with JDK 25 (package sun.security.x509 is not exported).

## What does NOT work on Horizon OS
- Settings intents (`android.settings.*`), even by explicit component, are redirected to Meta's settings.
- `Settings$DevelopmentSettingsDashboardActivity` cannot be opened (it resolves to `DevelopmentSettingsDisabledActivity`).
- `InstalledAppDetailsTop` opens Android's App info, but with no back stack.
- So Android's "Pair device with pairing code" dialog cannot be reached on the headset. Setup needs another device running adb once.

## What works (tested)
1. The app declares `WRITE_SECURE_SETTINGS`; it is granted once with `adb shell pm grant app.frametune android.permission.WRITE_SECURE_SETTINGS`.
2. With that permission the app writes `Settings.Global adb_wifi_enabled=1`. Meta shows `com.oculus.os.vrusb/.WifiDebuggingAlertActivity` ("Always allow on this network") and adbd opens a TLS port (found by mDNS; `service.adb.tls.port` stays empty).
3. Authorizing the app's key: after `adb tcpip 5555` from the PC, the app connects to 127.0.0.1:5555 (classic ADB), the headset asks "Allow USB debugging?", and "Always allow" stores the key in adb_keys.
4. An authorized key connects over TLS (wireless debugging) **without a pairing code**.

## Resulting flow
- One-time setup (PC, or any device running adb): `pm grant … WRITE_SECURE_SETTINGS` + `adb tcpip 5555` + accept the prompt in the headset.
- After a restart: the app sets `adb_wifi_enabled=1` and connects over TLS (mDNS). No Android settings screens involved.
