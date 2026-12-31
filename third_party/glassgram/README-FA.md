# Liquid Glass برای اندروید

فایل‌های ماژول `TMessagesProj_LiquidGlass` از [Glassgram v1.21.3](https://github.com/shashachkaaa/Glassgram/tree/4443c8b4f897c07c887ffbf65d97470848e5d6af/TMessagesProj_LiquidGlass) بدون تغییر استخراج شده‌اند. این کتابخانه برای اندروید ۱۲ به بالا است.

- `BackdropGlass.kt` و `GlassLayer.kt` پس‌زمینه و لایهٔ شیشه‌ای را رسم می‌کنند.
- `LiquidButtonView.kt`، `LiquidSliderView.kt`، `LiquidToggleView.kt` و `LiquidTabBarView.kt` کنترل‌های شیشه‌ای هستند.
- `TMessagesProj_Modules/glasmio-glass` موتور رسم، شکست نور، شیدرها و بخش بومی را دارد. کنترل‌ها و منابع مورد نیاز در `glasmio-ui` هستند.

## ساخت کتابخانه

با JDK 21 و Android SDK Platform 37.2 مسیر SDK را در `ANDROID_HOME` تنظیم کنید. در پوشهٔ اصلی فرمان زیر را اجرا کنید. دریافت وابستگی‌های Gradle برای اولین اجرا به اینترنت نیاز دارد.

```bash
bash gradlew :TMessagesProj_LiquidGlass:assembleDebug :TMessagesProj_Modules:glasmio-glass:assembleDebug :TMessagesProj_Modules:glasmio-ui:assembleDebug
```

خروجی AAR هر ماژول در پوشهٔ `build/outputs/aar` همان ماژول ساخته می‌شود. برای استفاده در یک پروژهٔ دیگر، هر سه ماژول را مانند `settings.gradle` معرفی کنید و در وابستگی‌های ماژول برنامه از `implementation project(':TMessagesProj_LiquidGlass')` استفاده کنید.

نسخهٔ آمادهٔ کتابخانهٔ بومی برای `arm64-v8a` است. برای کامپایل از روی کد ++C، با NDK 27.2.12479018 و CMake 3.22.1 گزینهٔ `-PbuildGlassNative=true` را به فرمان اضافه کنید.

## منشأ کد

کد دو ماژول کمکی از [Glasmio 0.1.6](https://github.com/NEORUAA/Glasmio/tree/611819ef9d62a65ebe7cff01275d234a450bf958) است. تغییرات اسکریپت‌های آماده‌سازی Glassgram روی آن‌ها اعمال شده و خروجی مستقیماً در `src/main` قرار گرفته است. فایل‌های ساخت دو ماژول کمکی برای خواندن این پوشه و استفادهٔ اختیاری از کتابخانهٔ بومی آماده تنظیم شده‌اند. مجوز Glassgram در `LICENSE` و مجوزها و انتساب‌های Glasmio در `src/main/resources/META-INF/glasmio` هر ماژول قرار دارند.
