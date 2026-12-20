# Simurg — Çekirdek (Plan 1/4)

Telefon asistanı: WebView arayüzü, uygulama içi `127.0.0.1:8765` servisi, imzalı modül kaydı, izin paneli ve günlük iş/alarım çekirdeği.

## Derleme

```bash
export ANDROID_HOME="$HOME/tools/android-sdk"
./gradlew :app:testADebugUnitTest :app:testBDebugUnitTest
./gradlew :app:assembleADebug :app:assembleBDebug
```

APK'lar:
- `app/build/outputs/apk/a/debug/app-a-debug.apk` — **Simurg** (güvenli)
- `app/build/outputs/apk/b/debug/app-b-debug.apk` — **Simurg B** (komut yetkili)

## Kurulum ve izinler

1. APK'yı cihaza kur: `pm install -r app-a-debug.apk` (veya dosya yöneticisi).
2. Uygulamayı aç; izin kartlarından şunları ver:
   - Bildirim erişimi (Ayarlar → Bildirim erişimi → Simurg)
   - SMS / Arama kayıtları / Takvim
   - Bildirim gönderme (Android 13+)
   - Kesin alarm (`SCHEDULE_EXACT_ALARM`)
   - Konum (opsiyonel; deprem için v1'de zorunlu değil)
3. EMUI: **Ayarlar → Pil → Pil optimizasyonu hariç tut** ve **Otomatik başlat** kartlarını aç; otherwise arka plan servis öldürülür.

## A / B farkı

| | Simurg (A) | Simurg B |
|---|---|---|
| İzin/modül/8765 çekirdeği | Var | Var |
| Komut çalıştırma | Yok | Allowlist'li (`claude`, `opencode`, `git status`, `npx claude-mem doctor`) |
| Gereksinim | Her Android cihaz | Termux + Termux:Tasker, harici uygulama izni |
| Timeout / çıktı sınırı | — | 30 sn / 65536 bayt |

İki APK ayrı `applicationId` (`com.simurg.asistani.a` / `.b`) ile yan yana kurulabilir.

## Yerel API (yalnızca localhost)

Servis uygulama açıkken foreground bildirimiyle çalışır.

- `GET http://127.0.0.1:8765/` → `{"status":"ok","modules":[...]}`
- `GET /api/modules` → kayıtlı modüller
- `GET /api/data/{modul}` → modül verisi
- `POST /api/action/{modul}` → UI onayı olmadan **403**

LAN IP üzerinden erşim kapalıdır (`BIND_ADDRESS = 127.0.0.1`). Varsayılan salt okunur: SMS gönderme/yapma yok.

## Kalan planlar

Plan 2 (yerel veri modülleri), Plan 3 (dış beslemeler), Plan 4 (akış modülleri) bu çekirdeğin üzerine yazılacak.
