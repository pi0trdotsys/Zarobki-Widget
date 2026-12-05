# Zarobki Widget

**Android widget showing gross/net earnings for the current month · Widżet na Androida z zarobkami brutto/netto w bieżącym miesiącu**

🇬🇧 English · [🇵🇱 Polski](README.pl.md)

[![CI](https://github.com/pi0trdotsys/Zarobki-Widget/actions/workflows/ci.yml/badge.svg)](https://github.com/pi0trdotsys/Zarobki-Widget/actions/workflows/ci.yml)
[![License](https://img.shields.io/github/license/pi0trdotsys/Zarobki-Widget)](LICENSE)

An Android home-screen widget that shows the gross/net amount earned in the current month. The numbers are calculated by your own spreadsheet (`Godziny_pracy_2026.xlsx`), moved to Google Sheets so the phone can query it through a simple API (Google Apps Script). You keep entering hours in the spreadsheet (on the phone or the computer) — the Android app is only the widget's display.

## Features

- Home-screen widget with gross and net earnings for the current month
- Refreshes automatically every 30 minutes (WorkManager) and immediately when you tap it
- Single source of truth: the Google Sheet does all the gross/net calculations, no tax logic is duplicated in the app
- Settings screen for the Web App URL and secret token; quick-entry screen included in the app
- `appsscript/Code.gs` exposes the current month's row of the **Podsumowanie** (summary) sheet as JSON, protected by a token in the URL

## Tech stack

- Kotlin, Jetpack Glance (app widget), Jetpack Compose + Material 3
- WorkManager for background refresh, DataStore (preferences) for settings
- Gradle (Kotlin DSL); `minSdk 26`, `targetSdk 36`
- Google Sheets + Google Apps Script as the backend

## Getting started

### Download the ready-made APK

The APK is attached to the [latest release](https://github.com/pi0trdotsys/Zarobki-Widget/releases/latest) — download the `.apk` to your phone and install it (allow installs from unknown sources if the system asks). It is signed with a debug key — good enough for personal use, not for publishing in the Play Store.

### 1. Move the spreadsheet to Google Sheets

1. Go to [drive.google.com](https://drive.google.com) and upload `Godziny_pracy_2026.xlsx`.
2. Right-click it → **Open with** → **Google Sheets**. This creates an editable copy with the same tabs and formulas.
3. Check that the **Podsumowanie** tab calculates the totals correctly (enter a few test hours in any month and see whether the rows recalculate).

### 2. Deploy Google Apps Script as a mini-API

1. In the open spreadsheet: **Extensions → Apps Script**.
2. Delete the default contents and paste the whole of [`appsscript/Code.gs`](appsscript/Code.gs) from this project.
3. Change the value of `SECRET_TOKEN` to your own long, random string (it is the only protection of this address — do not leave the default value).
4. **Deploy → New deployment**:
   - Type: **Web app**
   - Execute as: **Me**
   - Who has access: **Anyone** — otherwise the phone cannot connect without a Google login
5. Approve the permissions (Apps Script has to read your spreadsheet) and copy the generated **Web app URL**.
6. Paste that URL + `?token=YOUR_TOKEN` into a browser — you should see JSON like:
   `{"month":"Lipiec","year":2026,"hours":12.5,"gross":475,"net":372.99}`

Note: if you ever change the deployment (e.g. update the code), use **Manage deployments → Edit → New version** so the URL keeps working with the updated code.

### 3. Open the Android project

1. Open Android Studio → **Open** → select the `Zarobki-Widget` folder (the one containing this README).
2. Wait for the Gradle sync (it downloads Kotlin/Compose/Glance/WorkManager — internet is required on first open).
3. Connect a phone (USB debugging) or use an emulator and click **Run**.

### 4. Configure the app and add the widget

1. After installing, open the **Zarobki Widget** app — paste the **Web App URL** and the **Secret token** from step 2, then save.
2. Long-press an empty area of the home screen → **Widgets** → find **Zarobki Widget** → drag it to the home screen.
3. The widget refreshes automatically every 30 minutes (WorkManager) and right away when you tap it.

## How it works

- The Google Sheet (the same as the xlsx) calculates gross/net exactly as before — the **Podsumowanie** tab already has ready totals for every month.
- `Code.gs` simply reads the current month's row from the Podsumowanie tab and returns it as JSON, protected by a token in the URL.
- The Android app (Kotlin + Jetpack Glance) calls that address in the background every 30 minutes (`RefreshWorker`) and stores the result in the widget state; tapping the widget forces an immediate refresh.
- No tax logic is duplicated in the app — the only source of truth is your spreadsheet, exactly as you wanted.

## Known limitations

- The Web App address is protected only by a token in the URL, not by real authentication — do not share it with anyone.
- Google Web Apps sometimes "go to sleep" and the first request after a longer break can be slower (a few seconds) — this is normal.
- The year in the spreadsheet (`Ustawienia!B5`) must be set to the current one, otherwise the year label in the widget will be out of date (the month data is still calculated from the current date of the phone/Google server, not from that field).

## Project status

Active

## License

MIT — see [LICENSE](LICENSE)
