# Zarobki Widget

**Android widget showing gross/net earnings for the current month · Widżet na Androida z zarobkami brutto/netto w bieżącym miesiącu**

[🇬🇧 English](README.md) · 🇵🇱 Polski

[![CI](https://github.com/pi0trdotsys/Zarobki-Widget/actions/workflows/ci.yml/badge.svg)](https://github.com/pi0trdotsys/Zarobki-Widget/actions/workflows/ci.yml)
[![License](https://img.shields.io/github/license/pi0trdotsys/Zarobki-Widget)](LICENSE)

Widget na ekran główny Androida pokazujący brutto/netto zarobione w bieżącym miesiącu. Dane liczy Twój arkusz `Godziny_pracy_2026.xlsx` - przeniesiony do Google Sheets, żeby telefon mógł go odpytać przez proste API (Google Apps Script). Wpisywanie godzin nadal odbywa się w arkuszu (na telefonie lub komputerze) - appka na Androida to tylko wyświetlacz widgetu.

## Funkcje

- Widget na ekran główny z kwotami brutto i netto za bieżący miesiąc
- Automatyczne odświeżanie co 30 minut (WorkManager) oraz od razu po dotknięciu widgetu
- Jedno źródło prawdy: arkusz Google liczy brutto/netto, appka nie duplikuje logiki podatkowej
- Aktualizacje w aplikacji: wypisuje wszystkie zmiany od zainstalowanej wersji, potem pobiera nową, sprawdza ją i instaluje ([`CHANGELOG.md`](CHANGELOG.md))
- Ekran ustawień (adres Web App i sekretny token) oraz ekran szybkiego wpisu w aplikacji
- `appsscript/Code.gs` zwraca wiersz bieżącego miesiąca z zakładki **Podsumowanie** jako JSON, chroniony tokenem w URL

## Technologie

- Kotlin, Jetpack Glance (widget), Jetpack Compose + Material 3
- WorkManager (odświeżanie w tle), DataStore (ustawienia)
- Gradle (Kotlin DSL); `minSdk 26`, `targetSdk 36`
- Google Sheets + Google Apps Script jako backend

## Jak zacząć

### Pobierz gotowe APK

Nie chcesz budować projektu sam? Gotowy plik APK jest dołączony do [najnowszego wydania (Releases)](https://github.com/pi0trdotsys/Zarobki-Widget/releases/latest) - pobierz plik `.apk` na telefon i zainstaluj (włącz instalację z nieznanych źródeł, jeśli system o to poprosi). To build podpisany kluczem debug - wystarczający do własnego użytku, nie do publikacji w Sklepie Play.

### 1. Przenieś arkusz do Google Sheets

1. Wejdź na [drive.google.com](https://drive.google.com), prześlij plik `Godziny_pracy_2026.xlsx`.
2. Kliknij go prawym przyciskiem → **Otwórz za pomocą** → **Arkusze Google**. Powstanie edytowalna kopia z tymi samymi zakładkami i formułami.
3. Sprawdź, czy zakładka **Podsumowanie** poprawnie wylicza sumy (wpisz testowo kilka godzin w dowolnym miesiącu i zobacz, czy wiersze się przeliczają).

### 2. Wdróż Google Apps Script jako mini-API

1. W otwartym arkuszu: **Rozszerzenia → Apps Script**.
2. Usuń domyślną zawartość i wklej całą treść pliku [`appsscript/Code.gs`](appsscript/Code.gs) z tego projektu.
3. Zmień wartość `SECRET_TOKEN` na własny, długi, losowy ciąg (to jedyne zabezpieczenie tego adresu - nie zostawiaj wartości domyślnej).
4. **Wdróż → Nowe wdrożenie**:
   - Typ: **Aplikacja internetowa** (Web app)
   - Wykonaj jako: **Ja**
   - Kto ma dostęp: **Każdy** (Anyone) - inaczej telefon nie połączy się bez logowania Google
5. Zatwierdź uprawnienia (Apps Script musi czytać Twój arkusz) i skopiuj wygenerowany **adres URL aplikacji internetowej**.
6. Warto od razu wkleić ten URL + `?token=TWÓJ_TOKEN` w przeglądarce - powinieneś zobaczyć JSON w stylu:
   `{"month":"Lipiec","year":2026,"hours":12.5,"gross":475,"net":372.99}`

Uwaga: jeśli kiedykolwiek zmienisz wdrożenie (np. zaktualizujesz kod), zrób **Zarządzaj wdrożeniami → Edytuj → Nowa wersja**, żeby URL wciąż działał ze zaktualizowanym kodem.

### 3. Otwórz projekt Androida

1. Otwórz Android Studio → **Open** → wskaż folder `Zarobki-Widget` (ten, w którym jest ten plik README).
2. Poczekaj na Gradle sync (pobierze Kotlin/Compose/Glance/WorkManager - potrzebny internet przy pierwszym otwarciu).
3. Podłącz telefon (USB debugging) albo użyj emulatora i kliknij **Run**.

### 4. Skonfiguruj aplikację i dodaj widget

1. Po zainstalowaniu otwórz appkę **Zarobki Widget** - wklej **Web App URL** oraz **Secret token** z kroku 2, dotknij **Zapisz i odśwież**. Pod przyciskiem pojawi się bieżący miesiąc.
2. Przytrzymaj pusty obszar ekranu głównego → **Widżety** → znajdź **Zarobki Widget** → przeciągnij na pulpit.
3. Widget odświeża się automatycznie co 30 minut (WorkManager) oraz od razu po dotknięciu go palcem.

### 5. Przejście na nowy rok

Jeden arkusz to jeden rok. Od 1 stycznia aplikacja i widget pokazują **Arkusz z 2026** zamiast zeszłorocznych kwot, dopóki nie przejdziesz na nowy rok:

1. W Arkuszach Google wybierz **Plik → Utwórz kopię**, żeby zachować poprzedni rok.
2. W podłączonym arkuszu wyczyść godziny we wszystkich miesiącach i wpisz nowy rok w `Ustawienia!B5`.
3. W aplikacji dotknij **Zapisz i odśwież**. Adres i token zostają te same.

## Jak to działa

- Arkusz Google (ten sam, co xlsx) liczy brutto/netto tak samo jak wcześniej - zakładka **Podsumowanie** ma już gotowe sumy dla każdego miesiąca.
- `Code.gs` po prostu odczytuje wiersz bieżącego miesiąca z zakładki Podsumowanie i zwraca go jako JSON, chroniony tokenem w URL.
- Appka na Androida (Kotlin + Jetpack Glance) co 30 min woła ten adres w tle (`RefreshWorker`) i zapisuje wynik w stanie widgetu; dotknięcie widgetu wymusza natychmiastowe odświeżenie.
- Zero logiki podatkowej nie jest duplikowane w appce - jedyne źródło prawdy to Twój arkusz, dokładnie jak chciałeś.

## Znane ograniczenia

- Adres Web App jest chroniony tylko tokenem w URL, nie prawdziwym uwierzytelnianiem - nie udostępniaj go nikomu.
- Web Apps Google czasem "usypiają" i pierwsze odpytanie po dłuższej przerwie bywa wolniejsze (kilka sekund) - to normalne.
- Skrypt wybiera wiersz tylko po miesiącu, więc arkusz z innego roku zwraca kwoty z tamtego roku. Aplikacja porównuje `Ustawienia!B5` z bieżącym rokiem i zamiast nich pokazuje **Arkusz z 2026** - zobacz [Przejście na nowy rok](#5-przejście-na-nowy-rok).

## Status projektu

Aktywny

## Licencja

MIT - zob. [LICENSE](LICENSE)
