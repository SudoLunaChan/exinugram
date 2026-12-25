# iOS Experience — original engine port notes

## Credits and licence

- **iOS Experience — original design and engine by @itsRin, channel @rPlugin.**
- Author: https://t.me/itsRin — channel: https://t.me/rPlugin.
- The original engine (`res/ios_experience.dex`, v2.0.0, `com.itsrin.iosexp.core.Bridge`) is
  bundled unchanged and verified by SHA-1. The original work remains the property of its authors;
  credits are shown in the iOS Experience settings screen (front page + Support links).

## How it works (ExInuGram 7314)

ExInuGram boots the **original iOS Experience DEX engine** instead of re-implementing its glass,
shaders and settings rows natively.

| File | Responsibility |
|---|---|
| `TMessagesProj/src/main/assets/ios_experience.dex` | Original engine, 529,456 bytes, SHA-1 `3f274b68a04ac894631a518baee0a07f1588d06a` |
| `TMessagesProj/src/main/assets/iosexp_locales.json` | The plugin's shipped locale tables (en / ru / ar) |
| `.../exinu/iosexp/iOSExpEngine.kt` | DEX extraction/verification, `DexClassLoader`, `Bridge.init`, string protocol (`cfg:`, `strings:`, `live:`, `engine:full`, `log`, `hubtitles:`, `hubcount:`, `glass:resync`), fast/idle/slow poller, DEX row wrappers |
| `.../exinu/ExInuIosEngine.kt` | Compatibility entry point called from stock Java/Kotlin |
| `.../exinu/iosexp/IosExpSettingsFragment.kt` | Settings hub built from the DEX's own rows (`Bridge.front`, `links`, `prefs`, `toggle`, `choice`, `choose`, `slider`, `group`/`groupAdd`/`setOpen`, `preview`/`previewList`) |
| `.../exinu/iosexp/IosExpPrefs.java` / `IosExpSettings.java` | Storage in the existing `exinu_settings` prefs (`ExInuConfig` keys), defaults, ranges and presets aligned with the plugin |

### Engine lifecycle

1. `ApplicationLoader` calls `ExInuIosEngine.start(applicationContext)` after hook-core is
   configured.
2. `iOSExpEngine` extracts `assets/ios_experience.dex` to
   `filesDir/iosexp/iOSExp-<sha1[:10]>.dex` through a temp file + rename, verifies the SHA-1, marks
   the file read-only (`chmod 0444`) and removes older `iOSExp-*.dex` files.
3. It loads `com.itsrin.iosexp.core.Bridge` with `DexClassLoader`, calls
   `Bridge.init(context, dexPath)`, checks `cmd("version") == "2.0.0"` and logs
   `version=2.0.0` under the `iOSExperience` logcat tag.
4. It pushes `strings:<json>` (all `engine.*` keys in the active language chain), pushes
   `cfg:k=v;...` (all 34 keys the plugin's `read_settings` sends) only when the line changes,
   then calls `engine:full`; `running` is true when hooks were installed.
5. A daemon poller re-pushes settings/strings at 0.4 s (for 60 s after any settings interaction),
   then 2 s for 5 minutes, then 8 s. No settings row is refreshed by the poller.
6. Slider drags send `live:<key>=<value>` only on change and finish with the stored value,
   `live:end`, `pushSettings`; presets call `choiceTo`/`sliderTo` to sync the live rows.

### Settings rows

The pages are built from the DEX's own views, matching the original plugin layout:

- Front page: `Bridge.front` (hero + 5 cards) and `Bridge.links` (author, channel, language).
- Chat header / Main Screen / Motion: DEX glass toggles (`Bridge.toggle`), live previews
  (`Bridge.preview`, `Bridge.previewList`) and a folding badge group (`Bridge.group`).
- Liquid glass: live preview, master switch + folding group with the style selector
  (`Bridge.choice`) and four bars (`Bridge.slider`: refraction, frost, blur, edge light).
- Preferences: `Bridge.prefs` card with the four quality rows in Auto/High/Medium/Low order.
- All other values (`glass_optics`, `glass_vibrance`, `glass_light`, `glass_fringe`, `glare_v4`,
  `ios_bot_glass`, legacy scrolling/adaptive/bubble keys) stay stored with exact defaults, bounds
  and presets and are sent in `cfg:` so the engine reads them exactly as the plugin did.

Stock views are used as fallbacks only when the DEX cannot build a row (for example when the
engine failed to start); no fake native glass/UI emulation is compiled into the app.

### Stock call sites

Only two tiny `// IOSEXP:` hooks remain in stock sources:

- `ApplicationLoader` — starts the DEX engine at app startup.
- `LocaleController` — notifies the engine so `strings:` follows the app locale.

All native glass/header/tab/profile/keyboard overlays and the fake `com.itsrin.iosexp` Java
classes that previously lived in the fork were deleted in this port.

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

Values live in the existing `exinu_settings` store via `ExInuConfig`, so older ExInuGram
settings keep working. Bounds and presets match the plugin's `_DEFAULTS`, `_RANGES` and
`_PRESETS` tables; `Reset all` restores those defaults without touching the chosen language.

## Localization

- The settings rows and engine strings use the bundled `iosexp_locales.json` tables with the
  plugin's language chain (selected `ui_language`, then device `language_COUNTRY`, `language`,
  then `en`).
- The language picker is the DEX `Bridge.choose` menu (`System`, `العربية`, `English`,
  `Русский`).
- Engine texts (`engine.*` keys) are pushed as `strings:<json>`; the engine's own plural rules
  are included (`engine.plural_rule`).

## Known limits / honest status

- The engine is the original DEX, loaded dynamically. Its hooks depend on the host app having
  hook-core (`full` flavor) and on the Telegram/exteraGram classes it targets; this port was
  compiled in CI but runtime behaviour on a device has not been verified in this environment.
- On Android below 13 the DEX's own glass hook is disabled by the engine; the rest of the engine
  still loads as it did in the original plugin.
- `IosExpSettingsFragment` pages are rebuilt by `UniversalAdapter.update(true)` after a setting
  that changes other rows; pure toggles update hub counts in place through `hubcount:`.
