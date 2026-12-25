# iOS Experience — native port notes

## Credits and licence

- **iOS Experience — original design by @itsRin, channel @rPlugin.**
- Original feature: https://t.me/itsRin (author), https://t.me/rPlugin (channel).
- This repository contains a native Android port for ExInuGram. The credits above are shown in
  the iOS Experience settings screen (About / Credits) and must not be removed.
- Ported behaviour is implemented as ordinary compiled source in the fork; the original work
  remains the property of its authors.

## Updates in this release

- `GlassKeeper.refresh()` in `TMessagesProj/src/full/java/com/itsrin/iosexp/core/GlassKeeper.java`
  was rewritten with explicit, definite types and no nested rethrow paths to remove the
  `VerifyError` (`copy-cat1 v4<-v0`, type `Undefined`) seen in the old engine.
- The developer badge wordmark now reads **ExInuGram** (was `InuXGram`).

## Features mapped

| Feature | Native setting key | Default |
|---|---|---|
| Chat header capsule | `iosHeaderCapsule` (`bubble_enabled`) | true |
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
| Chat open animation | `iosChatEnter` (`ios_chat_enter`) | true (native port default) |
| Liquid glass master | `iosLiquidGlass` (`ios_liquid_glass`) | true |
| Bot keyboard glass | `iosBotGlass` (`ios_bot_glass`) | true |
| Glass preset / refract / optics / tint / blur / vibrance / rim | `iosGlassPreset`, `iosGlassRefract`, `iosGlassOptics`, `iosGlassTint`, `iosGlassBlur`, `iosGlassVibrance`, `iosGlassRim` | 1 / 100 / 100 / 30 / 0 / 100 / 100 |
| Light direction / colour fringe / glass edge | `iosGlassLight`, `iosGlassFringe`, `iosGlareV4` | 0 / 0 / 0 |
| Quality tier | `iosPerfQuality` (`perf_quality`) | 3 (Auto) |
| Capsule margin / scrolling / position / padding / adaptive / glass | `iosSafeMargin`, `iosLegacyScrolling`, `iosBubbleXIdx`, `iosBubbleYIdx`, `iosBubblePadIdx`, `iosBubbleAdaptive`, `iosBubbleGlass` | 12 / true / 3 / 4 / 2 / true / true |
| Language | `ui_language` / `ExInuIosEngine.pushLanguage` | system |

All values are clamped to their valid ranges on read and write.

## Known limits

- The existing full-flavour engine (`com.itsrin.iosexp`) is compiled into the app rather than
  loaded as a runtime dex; lite builds keep the reflective facade disabled.
- A full ground-up replacement of every engine file is not part of this release; the crash-prone
  refresh path was fixed directly.
