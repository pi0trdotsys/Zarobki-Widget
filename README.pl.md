<div align="center">

# Zarobki Widget

**Widget na Androida, który pokazuje zarobki z tego miesiąca, brutto i netto, prosto z Twojego arkusza Google.**

[🇬🇧 English](README.md) · 🇵🇱 Polski

[![CI](https://github.com/pi0trdotsys/Zarobki-Widget/actions/workflows/ci.yml/badge.svg)](https://github.com/pi0trdotsys/Zarobki-Widget/actions/workflows/ci.yml)
[![Wydanie](https://img.shields.io/github/v/release/pi0trdotsys/Zarobki-Widget)](https://github.com/pi0trdotsys/Zarobki-Widget/releases/latest)
![Android 8+](https://img.shields.io/badge/Android-8%2B-3DDC84?logo=android&logoColor=white)
[![Licencja](https://img.shields.io/github/license/pi0trdotsys/Zarobki-Widget)](LICENSE)

[**Pobierz**](https://github.com/pi0trdotsys/Zarobki-Widget/releases/latest) · [Lista zmian](CHANGELOG.md) · [Zgłoś problem](https://github.com/pi0trdotsys/Zarobki-Widget/issues)

</div>

Godziny pracy zapisujesz w arkuszu Google, a arkusz liczy wypłatę. Ten widget pokazuje wynik z bieżącego miesiąca na ekranie głównym i pozwala dopisać godziny bez otwierania arkusza. Aplikacja nie ma własnych reguł podatkowych, więc zawsze pokazuje te same kwoty co arkusz.

Samego arkusza nie ma w tym repozytorium: potrzebujesz własnego, o [układzie opisanym niżej](#układ-arkusza).

## Zrzuty ekranu

Widget w trzech rozmiarach, 2×1, 3×1 i 4×2:

<img src="docs/screenshots/pl/widget-2x1.png" width="200" alt="Najmniejszy widget: grudzień, brutto 6384 zł i netto 5013 zł, z przyciskiem +"> <img src="docs/screenshots/pl/widget-3x1.png" width="300" alt="Szeroki, niski widget z pełną nazwą miesiąca">

<img src="docs/screenshots/pl/widget-4x2.png" width="400" alt="Największy widget z dokładnymi kwotami i godziną ostatniej aktualizacji">

| Dopisywanie godzin | Ustawienia | Motyw Arctic |
|---|---|---|
| <img src="docs/screenshots/pl/hours.png" width="240" alt="Małe okno dopisywania godzin na dziś albo wczoraj, otwierane przyciskiem +"> | <img src="docs/screenshots/pl/app-tech-dark.png" width="240" alt="Ekran ustawień w ciemnym motywie: wybór motywu, adres skryptu i bieżący miesiąc"> | <img src="docs/screenshots/pl/app-arctic.png" width="240" alt="Ten sam ekran w jasnym motywie Arctic"> |

Kwoty, adres i token są zmyślone.

## Funkcje

- **Brutto i netto od razu widoczne:** bieżący miesiąc na ekranie głównym, już w małym widgecie 2×1.
- **Godziny bez otwierania arkusza:** przycisk **+** otwiera małe okno na dziś albo wczoraj. Godziny trafiają prosto do arkusza, a widget od razu się odświeża.
- **Świeże kwoty:** co 30 minut w tle i po każdym dotknięciu.
- **Brak sieci nie przeszkadza:** ostatnie kwoty zostają na widgecie do następnego udanego odświeżenia.
- **Jedno źródło prawdy:** wszystkie obliczenia zostają w Twoim arkuszu.
- **Osiem motywów:** dla aplikacji i widgetu, w tym Material You, który bierze kolory z tapety (Android 12 lub nowszy).
- **Eksport całego roku:** CSV albo PDF, wysłany tam, gdzie wybierzesz. CSV otwiera się poprawnie w polskim Excelu i w Arkuszach Google, a gdy aplikacja jest po angielsku, ma przecinki między kolumnami i kropki w liczbach.
- **Po polsku i po angielsku:** aplikacja i widget mówią językiem telefonu albo tym, który wybierzesz w aplikacji.
- **Gotowy na nowy rok:** gdy arkusz jest z innego roku, aplikacja o tym mówi, zamiast pokazywać stare kwoty jako bieżące.
- **Aktualizacje z wnętrza aplikacji:** najpierw widzisz wszystkie zmiany, potem aplikacja pobiera, sprawdza i instaluje nową wersję.

## Jak zacząć

Potrzebujesz telefonu z Androidem 8 lub nowszym i konta Google.

### Przygotowanie arkusza

1. Prześlij swój arkusz na [Dysk Google](https://drive.google.com), kliknij go prawym przyciskiem i wybierz **Otwórz za pomocą → Arkusze Google**. Powstanie edytowalna kopia z tymi samymi zakładkami i formułami.
2. Porównaj ją z [układem, którego oczekuje skrypt](#układ-arkusza).
3. Wpisz na próbę kilka godzin w dowolnym miesiącu i sprawdź, czy sumy w zakładce **Podsumowanie** się zmieniają.

### Wdrożenie skryptu

1. W arkuszu otwórz **Rozszerzenia → Apps Script**, usuń domyślny kod i wklej cały plik [`appsscript/Code.gs`](appsscript/Code.gs).
2. Zmień `SECRET_TOKEN` na własny, długi, losowy tekst. To jedyne zabezpieczenie Twoich danych, więc nie zostawiaj wartości domyślnej.
3. Wybierz **Wdróż → Nowe wdrożenie**, typ **Aplikacja internetowa**, wykonaj jako **Ja**, dostęp **Każdy**. Przy innym dostępie telefon nie połączy się bez logowania do Google.
4. Zatwierdź uprawnienia: skrypt czyta podsumowanie i zapisuje godziny wpisane na telefonie. Skopiuj **adres URL aplikacji internetowej**.
5. Żeby to sprawdzić, otwórz ten adres w przeglądarce z dopiskiem `?token=TWÓJ_TOKEN` na końcu. Zobaczysz coś takiego:

   ```json
   {"month":"Lipiec","year":2026,"hours":12.5,"gross":475,"net":372.99,"editUrl":"https://docs.google.com/…"}
   ```

Gdy później zmienisz skrypt, użyj **Wdróż → Zarządzaj wdrożeniami → Edytuj → Nowa wersja**, żeby adres został ten sam.

### Instalacja

1. Pobierz na telefon `ZarobkiWidget-<wersja>.apk` z [najnowszego wydania](https://github.com/pi0trdotsys/Zarobki-Widget/releases/latest) i otwórz go. Android zapyta, czy przeglądarka może instalować aplikacje; zezwól i potwierdź.
2. W aplikacji wklej adres w pole **Adres Web App (Apps Script)**, a token w pole **Tajny token**, i dotknij **Zapisz i odśwież**. Pod przyciskiem pojawi się bieżący miesiąc.
3. Przytrzymaj puste miejsce na ekranie głównym, otwórz listę widgetów, znajdź **Zarobki Widget** i przeciągnij go na ekran.

Plik APK jest podpisany kluczem debug. To wystarczy na własny telefon, ale nie do Sklepu Play.

### Aktualizacja

Aplikacja szuka nowej wersji po otwarciu, najwyżej co 6 godzin. Raz na dobę sprawdza też w tle, także gdy nikt jej nie otwiera, i wysyła jedno powiadomienie na wersję: z listą zmian i przyciskiem **Zaktualizuj**. Powiadomienia wyłączysz przełącznikiem w sekcji **Aktualizacje**. Przed aktualizacją wypisuje wszystkie zmiany od Twojej wersji, także z pominiętych wydań. Potem pobiera plik APK, sprawdza jego sumę SHA-256, nazwę pakietu, wersję i podpis i oddaje go Androidowi. Za pierwszym razem Android zapyta, czy Zarobki Widget może instalować aplikacje. Ustawienia zostają, a po aktualizacji aplikacja raz pokazuje, co nowego. Możesz też sprawdzić to samodzielnie na dole ekranu ustawień, gdzie zostaje historia zmian.

Wersje starsze niż 1.7 nie umieją się aktualizować. Zainstaluj raz nowy plik APK na starą aplikację.

Jeśli aplikacja napisze, że trzeba zaktualizować wdrożenie Apps Script, wklej nowy `Code.gs`, zachowaj swój token i wdróż **nową wersję**.

### Budowanie ze źródeł

Potrzebujesz JDK 21 i Android SDK (API 36).

```sh
git clone https://github.com/pi0trdotsys/Zarobki-Widget.git
cd Zarobki-Widget
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Możesz też otworzyć ten folder w Android Studio, poczekać, aż Gradle pobierze biblioteki, podłączyć telefon z debugowaniem USB albo włączyć emulator i kliknąć **Run**.

## Obsługa

- **Dotknij kwot**, żeby je odświeżyć. Znak ↻ przy nazwie miesiąca oznacza, że to trwa.
- **Dotknij +**, żeby wpisać godziny. Wybierz **Dziś** albo **Wczoraj**, ustaw godziny co pół godziny lub przyciskami 4, 6, 8, 10 i 12 h i dotknij **Zapisz**. Okno pokazuje, co jest teraz w arkuszu, a 0 godzin usuwa wpis. **Otwórz arkusz** przenosi do komórki tego dnia w Arkuszach Google.
- **Zmień rozmiar widgetu**, żeby zobaczyć więcej:

| Rozmiar | Co widać |
|---|---|
| 2×1 | skrót miesiąca, brutto (`B`) i netto (`N`) bez groszy; gdy arkusz ma cel, także jego procent i prognoza (`P`) |
| 3×1 | pełna nazwa miesiąca i obie kwoty w jednym wierszu |
| 3×2 i większe | obie kwoty z groszami i godzina ostatniego odświeżenia |

### Przejście na nowy rok

Jeden arkusz to jeden rok. Od 1 stycznia aplikacja i widget pokazują na przykład **Arkusz z 2026** zamiast zeszłorocznych kwot, dopóki nie przejdziesz na nowy rok:

1. W Arkuszach Google wybierz **Plik → Utwórz kopię**, żeby zachować poprzedni rok.
2. W podłączonym arkuszu wyczyść godziny we wszystkich miesiącach i wpisz nowy rok w `Ustawienia!B5`.
3. W aplikacji dotknij **Zapisz i odśwież**. Adres i token zostają te same.

## Jak to działa

1. Arkusz liczy brutto i netto. W zakładce **Podsumowanie** są sumy dla każdego miesiąca.
2. `Code.gs` działa w Google Apps Script. Zwraca wiersz bieżącego miesiąca jako JSON i zapisuje godziny w podanym dniu, tylko dla zapytań z właściwym tokenem.
3. Aplikacja pyta skrypt co 30 minut i po dotknięciu, a ostatnią odpowiedź trzyma na widgecie.

### Układ arkusza

Skrypt oczekuje takich zakładek:

| Zakładka | Co w niej jest |
|---|---|
| `Podsumowanie` | wiersze od 4 do 15, po jednym na miesiąc: nazwa w A, godziny w B, brutto w C, netto w D |
| `Ustawienia` | rok w komórce `B5` |
| od `Styczeń` do `Grudzień` | dzień 1 w wierszu 4, następne dni pod nim, godziny w kolumnie D |

Skrypt powstał dla pliku `Godziny_pracy_2026.xlsx`. Stawki, podatki i cała reszta zależą od Ciebie. Jeśli Twój arkusz wygląda inaczej, zmień wiersze i kolumny w `Code.gs`.

Cel i prognoza są opcjonalne. Skrypt czyta je z dwóch zakresów nazwanych: `CelNetto` (miesięczny cel netto) i `PrognozaNetto` (prognoza netto na koniec miesiąca).

## Prywatność

- Aplikacja łączy się z dwoma miejscami: z Twoim własnym skryptem w Google i z GitHubem, gdzie szuka nowych wersji aplikacji i skąd pobiera aktualizację, gdy dotkniesz przycisku. GitHub nie dostaje danych o Tobie ani o zarobkach; widzi adres IP, jak każda strona.
- Nie ma analityki. Adres i token są zapisane w aplikacji na telefonie; jeśli włączona jest kopia zapasowa Androida, może je objąć.
- **Nie udostępniaj adresu i tokenu.** Kto ma oba, może odczytać Twoje zarobki i zmienić godziny. Jeśli wyciekną, zmień `SECRET_TOKEN` w skrypcie, wdróż nową wersję i wpisz nowy token w aplikacji.

## Technologie

- **Aplikacja:** Kotlin, Jetpack Glance do widgetu, Jetpack Compose z Material 3
- **Praca w tle i ustawienia:** WorkManager i DataStore
- **Backend:** Arkusze Google i Google Apps Script
- **Budowanie:** Gradle z Kotlin DSL, Android 8.0 lub nowszy (`minSdk 26`, `targetSdk 36`), GitHub Actions

## Dla deweloperów

| Ścieżka | Co jest w środku |
|---|---|
| `app/src/main/java/com/piotr/zarobki/` | widget, ekran ustawień, okno godzin i połączenie ze skryptem |
| `app/src/main/java/com/piotr/zarobki/update/` | aktualizacje z wnętrza aplikacji |
| `appsscript/Code.gs` | skrypt do Arkuszy Google |
| `docs/screenshots/` | obrazy pokazane wyżej, po angielsku (`en`) i po polsku (`pl`) |
| [`CHANGELOG.md`](CHANGELOG.md) | zmiany w każdej wersji; ten sam tekst aplikacja pokazuje przed aktualizacją i po niej |

Testy:

```sh
./gradlew testDebugUnitTest
```

Żeby wydać wersję, podnieś `versionName` i `versionCode` w `app/build.gradle.kts`, opisz zmiany w `CHANGELOG.md`, scal i uruchom workflow **Release** w GitHub Actions.

## Status projektu

Aktywny. Znane ograniczenia:

- Lista zmian pokazywana przed aktualizacją do wersji 1.7 jest tylko po polsku.
- Adres skryptu jest chroniony tylko tokenem, bez logowania.
- Google usypia skrypt, więc pierwsze zapytanie po dłuższej przerwie może trwać kilka sekund. To normalne.
- Skrypt wybiera wiersz tylko po miesiącu. Dlatego aplikacja porównuje `Ustawienia!B5` z bieżącym rokiem i prosi o [przejście na nowy rok](#przejście-na-nowy-rok).

## Licencja

MIT, zobacz [LICENSE](LICENSE).
