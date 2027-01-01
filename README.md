<div align="center">

# Zarobki Widget

**An Android widget that shows how much you have earned this month, gross and net, straight from your own Google spreadsheet.**

🇬🇧 English · [🇵🇱 Polski](README.pl.md)

[![CI](https://github.com/pi0trdotsys/Zarobki-Widget/actions/workflows/ci.yml/badge.svg)](https://github.com/pi0trdotsys/Zarobki-Widget/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/pi0trdotsys/Zarobki-Widget)](https://github.com/pi0trdotsys/Zarobki-Widget/releases/latest)
![Android 8+](https://img.shields.io/badge/Android-8%2B-3DDC84?logo=android&logoColor=white)
[![License](https://img.shields.io/github/license/pi0trdotsys/Zarobki-Widget)](LICENSE)

[**Download**](https://github.com/pi0trdotsys/Zarobki-Widget/releases/latest) · [Changelog](CHANGELOG.md) · [Report a problem](https://github.com/pi0trdotsys/Zarobki-Widget/issues)

</div>

You keep your working hours in a Google spreadsheet, and the spreadsheet calculates the pay. This widget puts the current month's result on the home screen and lets you add hours without opening the spreadsheet. The app has no tax rules of its own, so it always shows the same amounts as the sheet.

"Zarobki" is Polish for "earnings". The spreadsheet itself is not in this repository: you need your own, with the [layout described below](#spreadsheet-layout).

## Screenshots

The widget in three sizes, 2×1, 3×1 and 4×2:

<img src="docs/screenshots/en/widget-2x1.png" width="200" alt="The smallest widget: December, gross 6,384 zł and net 5,013 zł, with the + button"> <img src="docs/screenshots/en/widget-3x1.png" width="300" alt="The wide, low widget with the full month name">

<img src="docs/screenshots/en/widget-4x2.png" width="400" alt="The largest widget with exact amounts and the time of the last update">

| Adding hours | Settings | The Arctic theme |
|---|---|---|
| <img src="docs/screenshots/en/hours.png" width="240" alt="The small window for adding hours for today or yesterday, opened with the + button"> | <img src="docs/screenshots/en/app-tech-dark.png" width="240" alt="Settings screen in the dark theme: the choice of themes, the address of the script and the current month"> | <img src="docs/screenshots/en/app-arctic.png" width="240" alt="The same screen in the light Arctic theme"> |

The amounts, the address and the token are made up.

## Features

- **Gross and net at a glance:** the current month on the home screen, from a small 2×1 widget up.
- **Hours without the spreadsheet:** the **+** button opens a small window for today or yesterday. The hours go straight to the sheet and the widget updates at once.
- **Fresh amounts:** every 30 minutes in the background and after every tap.
- **No connection, no problem:** the last amounts stay on the widget until the next successful refresh.
- **One source of truth:** all calculations stay in your spreadsheet.
- **Eight themes:** for the app and the widget, including Material You, which takes its colors from the wallpaper (Android 12 or newer).
- **Export of the whole year:** CSV or PDF, sent wherever you choose. The CSV follows the language of the app: commas and decimal points in English, semicolons and decimal commas in Polish, as the Polish Excel expects.
- **Polish and English:** the app and the widget follow the language of the phone, or the one you choose in the app.
- **Ready for a new year:** when the sheet is from another year, the app says so instead of showing old amounts as current.
- **Updates from inside the app:** you see every change first, then the app downloads, checks and installs the new version.

## Getting started

You need a phone with Android 8 or newer and a Google account.

### Prepare the spreadsheet

1. Upload your spreadsheet to [Google Drive](https://drive.google.com), right-click it and choose **Open with → Google Sheets**. You get an editable copy with the same tabs and formulas.
2. Compare it with the [layout the script expects](#spreadsheet-layout).
3. Enter a few test hours in any month and check that the totals in **Podsumowanie** (summary) change.

### Deploy the script

1. In the spreadsheet open **Extensions → Apps Script**, delete the default code and paste the whole [`appsscript/Code.gs`](appsscript/Code.gs).
2. Change `SECRET_TOKEN` to your own long, random text. It is the only protection of your data, so don't leave the default value.
3. Choose **Deploy → New deployment**, type **Web app**, execute as **Me**, access **Anyone**. With any other access the phone can't connect without signing in to Google.
4. Approve the permissions: the script reads the summary and saves the hours you enter on the phone. Copy the **Web app URL**.
5. To test it, open the address in a browser with `?token=YOUR_TOKEN` at the end. You should see something like this:

   ```json
   {"month":"Lipiec","year":2026,"hours":12.5,"gross":475,"net":372.99,"editUrl":"https://docs.google.com/…"}
   ```

If you change the script later, use **Deploy → Manage deployments → Edit → New version**, so that the address stays the same.

### Install

1. Download `ZarobkiWidget-<version>.apk` from the [latest release](https://github.com/pi0trdotsys/Zarobki-Widget/releases/latest) on the phone and open it. Android asks whether your browser may install apps; allow it and confirm.
2. In the app paste the address into **Web app URL (Apps Script)** and the token into **Secret token**, then tap **Save and refresh**. The current month appears under the button.
3. Press and hold an empty spot on the home screen, open the widget list, find **Zarobki Widget** and drag it to the screen.

The APK is signed with a debug key. That is enough for your own phone, but not for the Play Store.

### Update

The app looks for a new version when you open it, at most every 6 hours. About once a day it also checks in the background, even if you never open it, and sends one notification per version, with the list of changes and an **Update** button. A switch in the **Updates** section turns the notifications off. Before the update it lists every change since your version, including the versions you skipped. Then it downloads the APK, checks its SHA-256, package name, version and signature, and hands it to Android. The first time, Android asks whether Zarobki Widget may install apps. Your settings stay, and after the update the app shows once what is new. You can also check yourself at the bottom of the settings screen, where the history of changes is kept.

Versions older than 1.7 can't update themselves. Install the new APK over the old one once.

If the app says that the Apps Script deployment is out of date, paste the new `Code.gs` again, keep your token and deploy a **new version**.

### Build from source

You need JDK 21 and the Android SDK (API 36).

```sh
git clone https://github.com/pi0trdotsys/Zarobki-Widget.git
cd Zarobki-Widget
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

You can also open the folder in Android Studio, wait until Gradle downloads the libraries, connect a phone with USB debugging or start an emulator, and click **Run**.

## Usage

- **Tap the amounts** to refresh them. The ↻ sign next to the month means that it is running.
- **Tap +** to enter hours. Choose **Today** or **Yesterday**, set the hours in half-hour steps or with the 4, 6, 8, 10 and 12 hour buttons, and tap **Save**. The window shows what the sheet has now, and 0 hours removes the entry. **Open sheet** goes to that day's cell in Google Sheets.
- **Resize the widget** to see more:

| Size | What you see |
|---|---|
| 2×1 | the month in short, gross (`G`) and net (`N`) without decimals; with a goal in the spreadsheet also its percentage and the forecast (`F`) |
| 3×1 | the full month and both amounts in one row |
| 3×2 and more | both amounts with decimals and the time of the last refresh |

### Switch to a new year

One spreadsheet covers one year. From January 1 the app and the widget show, for example, **Sheet from 2026** instead of last year's amounts until you switch:

1. In Google Sheets choose **File → Make a copy** to keep the past year.
2. In the connected spreadsheet clear the hours in every month and enter the new year in `Ustawienia!B5`.
3. In the app tap **Save and refresh**. The address and the token stay the same.

## How it works

1. The spreadsheet calculates gross and net. Its **Podsumowanie** tab has the totals for every month.
2. `Code.gs` runs in Google Apps Script. It returns the row of the current month as JSON and saves hours for a given day, only for requests with the right token.
3. The app asks the script every 30 minutes and after a tap, and keeps the last answer on the widget.

### Spreadsheet layout

The script expects these tabs, with Polish names:

| Tab | What is in it |
|---|---|
| `Podsumowanie` (summary) | rows 4 to 15, one for each month: name in A, hours in B, gross in C, net in D |
| `Ustawienia` (settings) | the year in cell `B5` |
| `Styczeń` to `Grudzień` (January to December) | day 1 in row 4, the next days below it, hours in column D |

The script was written for a file called `Godziny_pracy_2026.xlsx`. Rates, taxes and everything else are up to you. If your spreadsheet looks different, change the rows and columns in `Code.gs`.

The goal and the forecast are optional. The script reads them from two named ranges: `CelNetto` (monthly net goal) and `PrognozaNetto` (net forecast for the end of the month).

## Privacy

- The app connects to two places: your own script at Google, and GitHub, where it looks for new versions of the app and downloads an update when you tap the button. GitHub gets no data about you or your earnings; it sees your IP address, like any website.
- There is no analytics. The address and the token are stored in the app on your phone; if Android's own backup is turned on, it may include them.
- **Don't share the address and the token.** Anyone who has both can read your earnings and change the hours. If they leak, change `SECRET_TOKEN` in the script, deploy a new version and enter the new token in the app.

## Tech stack

- **App:** Kotlin, Jetpack Glance for the widget, Jetpack Compose with Material 3
- **Background work and settings:** WorkManager and DataStore
- **Backend:** Google Sheets and Google Apps Script
- **Build:** Gradle with the Kotlin DSL, Android 8.0 or newer (`minSdk 26`, `targetSdk 36`), GitHub Actions

## Development

| Path | What is inside |
|---|---|
| `app/src/main/java/com/piotr/zarobki/` | the widget, the settings screen, the hours window and the connection to the script |
| `app/src/main/java/com/piotr/zarobki/update/` | updates from inside the app |
| `appsscript/Code.gs` | the script for Google Sheets |
| `docs/screenshots/` | the pictures shown above, in English (`en`) and in Polish (`pl`) |
| [`CHANGELOG.md`](CHANGELOG.md) | changes in every version, in Polish and since 1.8 also in English; the app shows the same text before and after an update |

Tests:

```sh
./gradlew testDebugUnitTest
```

To release a version, raise `versionName` and `versionCode` in `app/build.gradle.kts`, describe the changes in `CHANGELOG.md`, merge, and run the **Release** workflow in GitHub Actions.

## Project status

Active. Known limitations:

- The list of changes shown before an update is only in Polish up to version 1.7.
- The script address is protected by the token only, not by signing in.
- Google puts the script to sleep, so the first request after a longer break can take a few seconds. This is normal.
- The script picks the row by month only. That is why the app compares `Ustawienia!B5` with the current year and asks you to [switch to a new year](#switch-to-a-new-year).

## License

MIT, see [LICENSE](LICENSE).
