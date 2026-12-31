# Simurg Plan 1/4 — karar kaydı

Plan: `docs/superpowers/plans/2026-12-20-simurg-core.md` (repo dışında: `/data/data/com.termux/files/home/docs/superpowers/plans/...`)
Yürütme: **native** (kullanıcı onayı; claude-mem oturum dışı olduğu için buraya kalıcı olarak yazıldı).

## Rulings

1. Cihazda 8765 sağlık kontrolü ve görsel kurulum kontrolü yapılamadı — `adb devices` boş. Derleme ve birim testleri host'ta geçti. Maliyet: EMUI/izin akışı cihazda doğrulanmadı.
2. `/api/data/sms` izin yokken 200 yerine `403 permission_required` döner — spec'in "sessiz boş ekran" anti-hedefi. Maliyet: Plan 2 modülleri veri dönmeden önce izin eşlemesi yapmalı.
3. Modül imzası sadece `contentHash` değil; `id/name/version/permissions/contentHash` canonical payload'ını kapsar — spec "ad, sürüm, hash, izinler" diyor. Maliyet: eski şemayla imzalanmış manifest varsa yeniden imzalanmalı (yayınlanmış manifest yok).
4. `AlarmScheduler` ikinci, opsiyonel `ExactAlarmSetter` parametresi aldı; gerçek `AlarmManager` bağlaması mümkün oldu. Maliyet: trailing-lambda kullanan çağrılar `canScheduleExact = { ... }` yazmalı.
5. A ve B aynı 8765 portunu kullanır; ikisi açıksa ikinci servis loglayıp kapanır (çökmez). Maliyet: aynı anda yalnızca bir flavor servis verebilir.
6. Reviewer'ın "declined to judge" listesi: cihaz kontrolleri, EMUI arka plan davranışı, overdue görev politikası, gerçek modül verileri (Plan 2/3/4), Keystore/token (sonraki planlar), Termux intent/timeout/çıktı kesme (Plan 4), BOOT_COMPLETED receiver (planda yok), DB v1 upgrade yolu (kapsam dışı). Bunlar bilinçli olarak bu teslimin dışında bırakıldı.

## Final review ve düzeltmeler

Subagent review: 0 Critical, 6 Important, 9 Minor. I1–I6 TDD (RED→GREEN) ile düzeltildi; A+B suite 67/67 geçti, iki APK derlendi.

## Deferred minors

- `CommandLauncher` 30 sn / 65536 sabitleri henüz zorlanmıyor (Termux intent bağlanınca).
- `WebViewAllowlist` production dispatch'te kullanılmıyor; `@JavascriptInterface` tek kapı.
- Registry örnekleri ayrı ve boş anahtarlı; imzalama anahtarı gelince `SimurgApp`'te tek örnek.
- Ham modül adı JSON'a girişi `MODULE_ID` regex'iyle engellendi; tam JSON escaping sonraki plan.
- `KNOWN_PERMISSIONS` içindeki `INTERNET` karşılığı enum'da yok; izin modeli Plan 2'de netleşecek.
- `POST_NOTIFICATIONS` runtime isteği yapılmıyor; ayarlar derin bağlantısı ile kullanıcı verebiliyor.
- B flavor başlığı assets'te sabit "Simurg"; flavor'e özel asset sonraki plan.
- `gradle.properties` içindeki host'a özel aapt2 yolu `local.properties`'e taşınmalı.
- `app/build.gradle.kts` içinde yinelenen `buildFeatures` bloku temizlenecek.
