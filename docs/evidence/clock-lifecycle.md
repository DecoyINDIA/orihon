# Clock across lock and unlock

## Reproduction

The Android 16 Pixel launcher emulator (`emulator-5558`, 320 × 640 dp) ran
the previous full Edition review APK from `b30df30`. The installed APK SHA-256
was `507836f668b778a5dff8e90d82ae9db130e5c46ff47cc88e6c1624157f6632fa`.
Orihon was live on Home (`FLAG_SYSTEM`) and the Lock screen had a separate
static system wallpaper. The Red-crowned Crane, No. 001, was active with the
Barlow Condensed clock. Each trial turned the display off and on, dismissed
Keyguard, and captured Home without changing the fold or app settings.

Home showed Orihon's paper-only composition in 20 of 20 captures 450 ms after
`wm dismiss-keyguard` and 8 of 8 captures 1.25 seconds after dismissal. Three
of four swipe-to-unlock captures at three seconds also showed the defect.
The folded crane and launcher icons stayed visible. The absent numerals,
lower subject anchor, and bottom fold label matched the shared renderer's
lock-paper role. Android reported the launcher focused with Keyguard hidden.

## Cause and fix

The engine treated a global Keyguard state as a destination. During unlock
Android can make a Home-only engine visible while Keyguard still covers the
display. The old code rendered that Home frame as Lock Paper. Its unlock
broadcast also shared a non-exported registration with the app's private
refresh event. The emulator's broadcast history shows `USER_PRESENT` sent by
System UI (UID 10179) with Orihon absent from the recipient list. With no
unlock redraw, the paper-only frame could stay on Home until the next minute
or an artwork change.

The engine now uses the destination flags for dedicated Home and Lock
surfaces. Preview remains independent and shared or legacy surfaces consult
Keyguard. The protected system broadcasts use a separate receiver to include
System UI, and screen wake requests a frame if the surface is visible. App
refresh remains private. A failed visible surface post gets one short retry.
Immediate invalidation and minute scheduling use separate callbacks so a
refresh during a draw cannot leave two running minute schedules.

The [wallpaper engine API](https://developer.android.com/reference/android/service/wallpaper/WallpaperService.Engine#getWallpaperFlags())
defines per-engine destination flags from API 34. The
[Android broadcast guide](https://developer.android.com/develop/background-work/background-tasks/broadcasts#context-registered-receivers)
documents receivers for privileged framework apps running outside the system
UID. The [Android 16 platform manifest](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/android16-release/core/res/AndroidManifest.xml)
lists the registered system intents as protected broadcasts.

## Isolated comparison build

The full Edition build from `b30df30` plus the service fix and its two unit
tests assembled with JDK 17. The installed diagnostic APK matched the local
APK SHA-256 `ed98ed0e4bbdafa6c181ec0ae8dabe2890c487afcc8c0d72a3d162c06f33d83a`.
Both destination-selection unit tests passed. This build isolates the
wallpaper lifecycle change from changes to artwork, framing and app screens.

After updating in place, the same Home-only setup showed the Orihon clock
in all 20 settled Home captures. Each used the same crane and launcher at
1.25 seconds after Keyguard dismissal. Broadcast history lists Orihon as a
recipient of System UI's `USER_PRESENT` on the fixed build.
[Baseline capture](clock-lifecycle/before-home-after-unlock.png) ·
[Diagnostic fix capture](clock-lifecycle/after-home-after-unlock.png)

Physical OEM testing is a release gate. The emulator verifies one Android
build and launcher. Manufacturers control wallpaper visibility, unlock
transitions, and Lock wallpaper support.

## Integrated Gallery Plate APK

The [delivered APK](../VERIFICATION.md#4-december-2026-gallery-plate-review-apk)
installed Orihon through the real picker on the Android 16 emulator. Android
reported the dedicated Home engine and an independent static Lock surface.
The repeated final-APK sequence was interrupted by the emulator stalling in
the transition from Keyguard to launcher. Those intermediate frames were
excluded from the result. The 20 settled passes above belong to the isolated
clock-fix build. Final-APK repeat testing and the report on the original
phone remain open.
