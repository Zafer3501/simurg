# Simurg — Telefon Asistanı (Plan 1–4)

Telefon asistanı: WebView arayüzü, uygulama içi `127.0.0.1:8765` salt-okunur servisi, imzalı modül kaydı, izin paneli, günlük iş/alarım, yerel veri modülleri, dış beslemeler ve akış (kargo/kodlama/Termux) kartları.

## Derleme ve doğrulama

```bash
export ANDROID_HOME="$HOME/tools/android-sdk"
./gradlew :app:testADebugUnitTest :app:testBDebugUnitTest
./gradlew :app:assembleADebug :app:assembleBDebug
```

APK'lar:
- `app/build/outputs/apk/a/debug/app-a-debug.apk` — **Simurg** (güvenli): komut yürütmez, panoya kopyalar/Termux açar.
- `app/build/outputs/apk/b/debug/app-b-debug.apk` — **Simurg B** (komut yetkili): allowlist'li komut çalıştırır.

`adb` gerektiğinde cihazda Termux akışı doğrulanır; host'ta yalnızca JVM birim testleri/derleme çalışır.

## Kurulum ve izinler

1. APK'yı kur: `pm install -r app-a-debug.apk` (veya dosya yöneticisi).
2. İzin kartlarından: bildirim erişimi, SMS/arama/takvim, bildirim gönderme (Android 13+), kesin alarm, konum (hava için).
3. EMUI: **Pil → Pil optimizasyonu hariç tut** ve **Otomatik başlat** açık; aksi halde arka plan servis ölür.

## A / B farkı

| | Simurg (A) | Simurg B |
|---|---|---|
| İzin/modül/8765 çekirdeği | Var | Var |
| Komut akışı | Panoya kopyala + Termux aç; Enter kullanıcıda | Allowlist'li doğrudan çalıştırma |
| Allowlist | — | `claude`, `opencode`, `gemini`, `git status`, `npx claude-mem doctor`, `--version` girdileri |
| Timeout / çıktı sınırı | — | 30 sn / 65536 bayt |
| Gereksinim | Her Android cihaz | Termux + Termux:Tasker, harici uygulama izni |

Farklı `applicationId` (`com.simurg.asistani.a` / `.b`) ile yan yana kurulabilir.

## Yerel API (yalnızca localhost)

Servis uygulama açıkken foreground bildirimiyle çalışır (8765 → Bildirim Merkezi, kasıtlı).

- `GET http://127.0.0.1:8765/` → `{"status":"ok","modules":[...]}`
- `GET /api/modules` → kayıtlı modüller
- `GET /api/data/{modul}` → modül verisi (izin kapılı)
- `POST /api/action/{modul}` → UI onayı olmadan **403**

`BIND_ADDRESS = 127.0.0.1`; LAN erişimi yok. Varsayılan salt okunur; dışa veri/şifre gönderilmez (çeviri/AI için kullanıcı sunucusu/anahtarı gerekir, sır düz metne yazılmaz).

## Modül kartları

- **Plan 1/2 çekirdek:** bildirim merkezi, SMS/arama, teknik durum, takvim, günlük işler + alarım.
- **Plan 3 dış beslemeler:** hava durumu (Open-Meteo; LOCATION izin kapısı), deprem ağı (AFAD → USGS yedeği; eşik/dedupe), çeviri (kullanıcı sunucusu; varsayılan "kurulum gerekli"), AI güncellemeleri (GitHub releases + CLI sürüm takibi).
- **Plan 4 akış:** kargo aşaması (bildirimlerden kural tabanlı), notlar/snippetlar (yerel SQLite), komut kartı (A: pano/Termux, B: allowlist'li runner).

## Cihazda kalan doğrulamalar

WorkManager periyodik işler, gerçek konum, afad/usgs canlı ağ, bildirim kanalı tetikleme, Termux:Tasker manifest sözleşmesi ve Keystore destekli `TokenStore` cihaz üzerinde doğrulanmalı. Bu depoda saf mantık + JVM testleri ve derleme doğrulanır; `adb` yoksa cihaz adımı atlanır.
