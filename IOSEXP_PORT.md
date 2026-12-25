# iOS Experience — native port notes

## Credits and licence

- **iOS Experience — original design by @itsRin, channel @rPlugin.**
- Author: https://t.me/itsRin — channel: https://t.me/rPlugin.
- This repository contains an independent native Android port for ExInuGram. The credits above are
  shown in the iOS Experience settings screen (About / Credits) and must not be removed.
- Ported behaviour is implemented as ordinary compiled source in the fork; the original work
  remains the property of its authors.

## Native implementation (ExInuGram 7312)

The old decompiled/dynamic plugin engine (`com.itsrin.iosexp`) and its reflection bridge have been
removed. Everything now lives in the clearly separated package
`com.exteragram.messenger.exinu.iosexp` and is compiled directly into the app:

| Class | Responsibility |
|---|---|
| `IosExpPrefs` / `IosExpSettings` | SharedPreferences-backed storage, defaults, hard ranges and live listeners |
| `GlassPresets` | Exact Custom / iOS / Clear / Frosted / Vivid presets |
| `GlassRenderer` | Native glass drawing: continuous-corner paths, tint/rim/refraction/light/fringe/glare, AGSL `RuntimeShader` on API 33+ isolated in `ShaderApi33`, Paint fallback on older APIs, quality tiers + Auto frame tracking |
| `GlassDrawable` | Drawable wrapper used for glass surfaces such as the bot keyboard |
| `GlassPreviewView` | Live preview card in settings |
| `GlassCapsuleHeader` | Chat/dialog header capsule overlay |
| `ChatTopFade` | Soft top fade under the header |
| `UnreadBadge` | Live unread pill next to the dialog title (NotificationCenter observer) |
| `DialogsHeaderFx` | Chat-list header/search-bar styling |
| `TabBarLens` | Touch-following liquid lens on the bottom tab bar |
| `PressFeedback` | Scale/opacity press feedback for lists and bot keys |
| `ProfileTransition` / `ChatOpenAnimation` | Profile and chat open transitions |
| `BotKeyboardGlass` | Glass bot keyboard panel and keys |
| `HideGiftButton` | Hides the gift button when enabled |
| `IosExpSettingsFragment` | Full native settings screen with preview, presets, sliders, quality, language, logs and reset |
| `IosExpStrings` / `i18n` | Localized string/plural helpers (English, Russian, Arabic + RTL resources) |

### Hooks

All hooks are marked `// IOSEXP:` in the Telegram sources:

- `ApplicationLoader` — starts the native prefs/logging.
- `LocaleController` — language/plurals notification.
- `DialogsActivity` — overlays, live unread badge, press feedback.
- `ChatActivity` — header capsule, top fade, chat open animation, press feedback.
- `ProfileActivity` — profile opening transition.
- `MainTabsActivity` — tab bar glass lens.
- `BotKeyboardView` — glass panel and keys.
- `ChatActivityEnterView.updateGiftButton` — hide gift button.

## Settings and defaults

| Feature | Setting key | Default |
|---|---|---|
| Chat/dialog header capsule | `iosHeaderCapsule` (`bubble_enabled`) | true |
| Unread counter | `iosUnreadBadge` (`unread_badge`) | true |
| iOS search bar | `iosSearchBar` (`ios_search_bar`) | true |
| Selection mode | `iosSelection` (`ios_selection`) | true |
| Top fade | `iosFade` (`ios_fade`) | true |
| Hide gifts button | `iosHideGift` (`hide_gift`) | true |
| Profile fade | `iosBubbleProfileFade` (`bubble_profile_fade`) | true |
| Dialogs buttons / header / selection | `iosDialogsButtons` / `iosDialogsHeader` / `iosDialogsSelection` | true |
| Tab bar lens | `iosTabLens` (`ios_tab_lens`) | true |
| Press feedback | `iosPress` (`ios_press`) | true |
| Profile transition | `iosProfileOpen` (`ios_profile_open`) | true |
| Chat open animation | `iosChatEnter` (`ios_chat_enter`) | false |
| Liquid glass master | `iosLiquidGlass` (`ios_liquid_glass`) | true |
| Bot keyboard glass | `iosBotGlass` (`ios_bot_glass`) | true |
| Glass preset / refract / optics / tint / blur / vibrance / rim | `iosGlassPreset`, `iosGlassRefract`, `iosGlassOptics`, `iosGlassTint`, `iosGlassBlur`, `iosGlassVibrance`, `iosGlassRim` | 1 / 100 / 100 / 30 / 0 / 100 / 100 |
| Light direction / colour fringe / glass edge | `iosGlassLight`, `iosGlassFringe`, `iosGlareV4` | 0 / 0 / 0 |
| Quality tier | `iosPerfQuality` (`perf_quality`) | 0 (High) |
| Capsule margin / scrolling / position / padding / adaptive / glass / liquid mode | `iosSafeMargin`, `iosLegacyScrolling`, `iosBubbleXIdx`, `iosBubbleYIdx`, `iosBubblePadIdx`, `iosBubbleAdaptive`, `iosBubbleGlass`, `iosLiquidIdx` | 12 / true / 3 / 4 / 2 / true / true / 0 |
| Interface language | `iosexp_ui_language` (system / en / ru / ar) | system |

All values are clamped to their valid ranges on read and write. Preferences use the existing
`exinu_settings` store so older ExInuGram settings keep working.

## Localization

- `res/values/exinu.xml` — English base strings, including `ExinuChatsSelected` plurals.
- `res/values-ru/exinu.xml` — Russian strings and Russian plural forms.
- `res/values-ar/exinu.xml` — Arabic strings (RTL) and all Arabic plural categories.

Changing **Interface language** applies the selected built-in locale through `LocaleController`, so
Telegram and the iOS Experience screen switch language, layout direction and plural rules.

## Known limits / honest status

- This is an independent behavioural port built with native Android/Telegram code; it does not
  reproduce the old decompiled plugin code line-for-line.
- Settings that describe deep Telegram internals without a dedicated hook yet (selection-checkbox
  restyling, profile capsule fade, legacy scrolling, adaptive bubble geometry/safe-margin/index
  overrides) are stored, clamped, shown in the UI and logged, but only the wired hooks above have
  a visible runtime effect. No disabled feature runs code that changes the stock look.
- `GlassRenderer` uses AGSL `RuntimeShader` only on Android 13+ when available; it automatically
  falls back to a cached gradient/edge Paint path and to a lower quality tier for Auto mode.
