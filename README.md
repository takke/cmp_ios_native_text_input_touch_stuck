# Repro: iOS buttons stop responding after dragging a selection handle while the expanded edit menu is open

Minimal Compose Multiplatform reproducer for an iOS-only bug:

> With `PlatformImeOptions { usingNativeTextInput(true) }`, dragging a selection
> handle while the **expanded** (vertical) edit menu is open breaks touch handling
> for the whole Compose screen. Afterwards, taps are either delivered as long
> clicks (the release never arrives) or not delivered at all.
> The keyboard keeps working. Only restarting the app recovers.

## Versions
- Compose Multiplatform: 1.14.0-alpha01 (also reproduces on 1.13.0 and 1.14.0-alpha01+dev5415)
- Kotlin: 2.5.0
- Gradle: 9.9.4
- Xcode 27.0

Change `compose.version` in `gradle.properties` to try another version.

## Build & run
Open `iosApp/iosApp.xcodeproj` in Xcode and run it on an iPhone simulator.
The build phase builds the shared framework automatically.
To run on a device, set `TEAM_ID` in `iosApp/Configuration/Config.xcconfig`.

All of the code is in `shared/src/iosMain/kotlin/main.ios.kt`.

## Reproduction steps
1. Tap `B`. `click` becomes 1, so buttons work.
2. Tap the text field, then double-tap `world` to select it. The edit menu appears.
3. Tap `>` at the right end of the menu. It expands into a vertical menu.
4. Without closing the menu, drag the left selection handle to the beginning of `hello`.
5. Tap `B`, `C` and `A`.

**Expected**: `click` increases on each tap.

**Actual**:
- iOS 27.0 simulator, 1.14.0-alpha01: every tap increases `long` instead of `click`, and
  the last button stays pressed (`Last pointer event: Press, down=1`).
- iOS 26.4 simulator (1.13.0 and 1.14.0-alpha01), and iOS 27.0 simulator with 1.13.0:
  taps do nothing at all.

With `Native input: OFF`, the same drag works correctly.
