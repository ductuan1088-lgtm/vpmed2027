# VPMED-TIVI (Android TV / Tivi Xiaomi noi dia)

Ung dung xem truyen hinh HLS/M3U + YouTube cho tivi. Gom 2 phan:

1. **May chu** (`server.ts`, Express): proxy HLS, tim luong VTV, lay du lieu YouTube. **Bat buoc phai chay tren mot may chu co dia chi co dinh** vi giao dien goi cac duong dan `/api/...`.
2. **APK** (`android-tv/`): vo WebView mo dia chi may chu o tren.

## 1. Chay thu tren may tinh

```
npm install
npm run dev          # http://localhost:3000
npm run lint         # kiem tra kieu TypeScript
npm run build        # tao thu muc dist/
npm run start:prod   # chay ban production (can build truoc)
```

## 2. Deploy may chu

Dung `Dockerfile` co san (Google Cloud Run, Render, Railway, Fly.io, VPS co Docker...).
Vi du Cloud Run: `gcloud run deploy vpmed-tivi --source . --region asia-southeast1 --allow-unauthenticated`
Ghi lai URL `https://...` nhan duoc.

> Dia chi `ais-pre-...run.app` ghi san trong `android-tv/app/build.gradle.kts` la link xem truoc cua AI Studio, co the ngung hoat dong. Hay thay bang URL that cua ban.

## 3. Tao file APK

**Cach A - GitHub Actions (khuyen dung):** day ma nguon len GitHub, vao *Actions -> Build VPMED-TIVI APK -> Run workflow*, nhap `web_url` la URL may chu o buoc 2. Tai `VPMED-TIVI.apk` o muc *Artifacts*.
(Hoac dat bien repo `VPMED_WEB_URL` o *Settings -> Variables* de khoi nhap moi lan.)

**Cach B - May tinh co Android Studio / SDK:**
```
cd android-tv
gradle assembleDebug -PwebUrl=https://URL-MAY-CHU-CUA-BAN
```
File nam o `android-tv/app/build/outputs/apk/debug/app-debug.apk`.

## 4. Cai len tivi Xiaomi

Copy APK vao USB (FAT32/exFAT) -> cam vao tivi -> mo trinh quan ly file -> chon `VPMED-TIVI.apk` -> cho phep cai tu nguon khong ro. Hoac dung `adb connect IP-TIVI` roi `adb install VPMED-TIVI.apk`.

## Luu y tuong thich

- Giao dien dung Tailwind v4 (can WebView Chrome >= 99). Neu tivi cu bi vo giao dien, cap nhat "Android System WebView" hoac bao lai phien ban WebView.
- Nut Back tren remote: dong player / ban phim ao; neu dang o man hinh chinh, bam Back 2 lan de thoat.
