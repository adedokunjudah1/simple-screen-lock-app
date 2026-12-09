# Simple Screen Lock

A very small Android app that does one job: **lock the screen instantly**.

No custom lock screen. No PIN. No pattern. No wallpaper. No ads. No extra UI.

When you lock with this app, your phone shows **its own system lock screen**. You
unlock with the Fingerprint, Face, PIN or Pattern that you already set in your
phone settings.

- Language: Kotlin
- Min SDK: 24 (Android 7.0)
- Target SDK: 34 (Android 14)
- Built 100% by GitHub Actions. No Android Studio needed.

---

## Features

| Feature | How it works |
| --- | --- |
| One tap to lock | Tap the app icon. The screen locks and the app closes itself. |
| Home screen widget | Small 1x1 widget with a lock icon. One tap locks. No need to open the app. |
| Quick Settings tile | Tile named **Lock Screen** with a lock icon. Tap it to lock. |
| Notification | Silent, low-priority notification: Tap to Lock Screen, with a **Lock Now** button. Can be turned off. |
| Long-press shortcuts | **Lock Screen**, **Lock with Vibration**, **Open Settings**. |
| Accessibility Button | In **Settings > Accessibility > Accessibility button**, choose **Simple Screen Lock**. Tap the button to lock. This uses the official Android accessibility button API. |
| Double-Tap to Wake | Guide only. A button opens your phone Display settings. The app does not fake it. |
| Fingerprint / Face unlock | Done by your phone system lock screen, not by the app. |

### Settings screen

Open it with the long-press shortcut **Open Settings**. It has these toggles:

- Lock on App Icon Tap: ON
- Show Notification: ON
- Show Quick Settings Tile: ON
- Vibrate on Lock: OFF
- Play Lock Sound: OFF

It also has **How to Uninstall**, **About**, and the **Double-Tap to Wake** guide.

---

## 1 Permission Only

The only special permission is **Accessibility**. The app uses it for one action:
turning the screen off (`GLOBAL_ACTION_LOCK_SCREEN`).

- It does **not** read screen content (`canRetrieveWindowContent="false"`).
- It does **not** collect data, and it has **NO internet permission**.
- No Device Admin. No Draw Over Apps. No Camera. No Storage.

The manifest also declares two normal Android permissions that the optional
features need. Neither one asks for your data:

- `VIBRATE` for the optional **Vibrate on Lock** toggle.
- `POST_NOTIFICATIONS`: Android 13+ needs this to show the optional
  Tap to Lock Screen notification. The app asks once, on the first launch,
  when the notification toggle is on.

**Locking needs Android 9 (API 28) or newer**, because that is when Android added
the lock-screen action for apps. On older phones the app tells you so.

---

## 2 Double-Tap to Wake Guide

Double-tap to wake is a **system feature, not an app feature**. A sleeping
screen does not send touch to apps, so no normal app can add this. It needs
support in the phone hardware. This app does not fake it, and it does not keep
the touch sensor on.

In **Settings > Double-Tap to Wake Screen**, tap **Open Display Settings**.

Where to look:

- **itel / Tecno / Infinix**: Settings > **Smart assistance > Smart motion**, or
  Settings > Display
- **Samsung**: Settings > Display > Double tap to turn on screen
- **Xiaomi / Redmi**: Settings > Display > Double tap to wake
- Any phone: type **double tap** in the search box at the top of Settings

The itel A50C and most Android Go phones do not have this option. If you do not
see it, your phone model does not support it, and no app can add it. Use the
home screen widget instead: one tap locks, and waking is not needed.

---

## 3 Download the APK from GitHub Actions

1. Open the **Actions** tab of this repository.
2. Tap the newest **Build APK** run with a green check mark.
3. Scroll to **Artifacts** at the bottom of the run page.
4. Download **simple-screen-lock-apk**.
5. Unzip it. Inside is `app-debug.apk`.
6. Copy the APK to your phone and install it. Allow install unknown apps for
   your browser or file manager when the phone asks.

You can also start a new build yourself: **Actions > Build APK > Run workflow**.

---

## 4 Enable Accessibility (first run)

1. Open **Simple Screen Lock**.
2. You see **One Permission Needed**. Tap **Enable Accessibility**.
3. In the phone settings list, find **Simple Screen Lock** and turn it on.
4. Confirm with **Allow**. Then press back.
5. A message says Accessibility is on. Tap the app icon to lock the screen.

On itel, Tecno and Infinix phones (itelOS / HiOS / XOS), the path is:
**Settings > Accessibility > Downloaded apps > Simple Screen Lock**.

### Restricted setting: Android 13 and newer

Android blocks Accessibility for apps that are not installed from Play Store.
The switch may show **Restricted setting: For your security, this setting is
currently unavailable.** That is why nothing locks: the notification, the
shortcuts, the tile and the widget all need Accessibility.

Fix it once:

1. **Settings > Apps > Simple Screen Lock**.
2. Tap the **three dots** at the top right of the **App info** screen.
3. Tap **Allow restricted settings**.
4. Go back to **Accessibility** and turn **Simple Screen Lock** on.

If the three dots are not there, open the **App info** screen from the app icon
(long-press the icon > App info), then look for the three dots again.

After you tap **Enable Accessibility**, the app tells you this step when it sees
that Accessibility is still off. The setup screen also has the button
**Allow Restricted Settings**, which opens the App info screen.

---

## 5 Add the Quick Settings Tile

1. Swipe down twice to open the full Quick Settings panel.
2. Tap the **pencil / edit** button.
3. Find **Lock Screen** in the list of tiles.
4. Drag it into your active tiles and tap Done.
5. Tap **Lock Screen** to lock the phone.

If you turn **Show Quick Settings Tile** off in Settings, the tile shows as
unavailable.

---

## 6 Add the Home Screen Widget

1. Long-press an empty space on your home screen.
2. Tap **Widgets**.
3. Find **Simple Screen Lock** in the list.
4. Drag the lock icon to your home screen. It uses one small square (1x1).
5. Tap the widget to lock the screen.

On itel, Tecno and Infinix phones, the widget list may be in the
home screen **edit mode**. Tap **Widgets** there.

Android 9 or newer is needed to lock from the widget. The widget works when
Accessibility is on. If Accessibility is off, a tap opens the setup screen.

A tap does not open the app window. The widget starts an invisible activity,
locks, and closes. That is why it also works after a phone restart.

---

## 7 How to Use Shortcuts

1. Long-press the **Simple Screen Lock** icon on your home screen or app drawer.
2. Choose one:
   - **Lock Screen**: locks now.
   - **Lock with Vibration**: locks and vibrates.
   - **Open Settings**: opens the settings screen. This is the only way in.

Shortcuts need Accessibility too. If nothing happens, do the restricted-setting
fix in section 4.

---

## 8 How to Uninstall

Android blocks uninstalling an app while its Accessibility service is on.

1. **Settings > Accessibility > Downloaded apps > Simple Screen Lock** and turn it off.
   (Itel / Tecno / Infinix: Settings > Accessibility.)
2. **Settings > Apps > Simple Screen Lock**.
3. Tap **Uninstall**.

---

## 9 Battery

- No foreground service.
- No timers, no loops, no location, no internet.
- No WakeLock and no touch sensor kept on.
- The app wakes for about one second to ask Android to lock, then it sleeps.
- The widget has no update timer (`updatePeriodMillis="0"`), so it does not wake the phone.
- The APK is a small debug build, well under 5 MB.

---

## 10 Build It Yourself

```bash
./gradlew assembleDebug
```

The APK is at `app/build/outputs/apk/debug/app-debug.apk`.

The workflow file is `.github/workflows/build.yml`. It runs on every push to
`main`, and you can start it by hand with **workflow_dispatch**. It uses
Ubuntu, JDK 17, the Android SDK (platform 34, build-tools 34.0.0) and uploads
the APK as the artifact **simple-screen-lock-apk**.

Note: this repository stores no binary files. `gradlew` and `gradlew.bat` are
small launchers that download Gradle 8.7 (as named in
`gradle/wrapper/gradle-wrapper.properties`) once and then run it, so the build
works the same on a laptop and in GitHub Actions.

---

## Project files

```
app/src/main/java/com/simplescreenlock/app/
  MainActivity.kt            one-tap lock, setup screen, restricted-setting help
  LockAccessibilityService.kt the only service; also holds ScreenLocker
  LockTileService.kt         Quick Settings tile Lock Screen
  LockWidgetProvider.kt      1x1 home screen widget
  LockActivity.kt            invisible lock for the widget (no UI)
  LockNotificationHelper.kt  the silent notification
  SettingsActivity.kt        toggles, double-tap guide, About, Uninstall
  Prefs.kt                   the five saved toggles

app/src/main/res/layout/widget_lock.xml
app/src/main/res/xml/lock_widget_info.xml
```

---

## Tested device

Built and written for a 32-bit Android Go phone, for example **itel A50C
(A669L)**, Android 14, Unisoc T603. The APK supports both 32-bit and 64-bit phones.
