# Zmiany

Te same opisy pokazuje aplikacja przed aktualizacją i po niej.

## 1.9

- Widget pokazuje, jaki procent miesięcznego celu netto już masz, i prognozę na koniec miesiąca (`P` w widgecie 2×1). Cel i prognozę liczy arkusz, w zakresach nazwanych `CelNetto` i `PrognozaNetto`. Trzeba wkleić nowy `Code.gs` i wdrożyć nową wersję skryptu; bez tego widget działa jak dotąd.
- Małe widgety ostrzegają znakiem `⚠`, gdy odświeżenie się nie udało i kwoty są stare. Pokazują godzinę albo datę ostatniego udanego pobrania.
- Opis zmian jest tylko w języku aplikacji. Wcześniej wersje opisane po polsku i po angielsku pokazywały oba opisy naraz, także w powiadomieniu.

### English

- The widget shows how much of your monthly net goal you have reached, and a forecast for the end of the month (`F` on the 2×1 widget). The spreadsheet calculates both, in the named ranges `CelNetto` and `PrognozaNetto`. Paste the new `Code.gs` and deploy a new version of the script; without it the widget works as before.
- Small widgets warn with `⚠` when a refresh failed and the amounts are old. They show the time or the date of the last good refresh.
- The list of changes is only in the language of the app. Versions described in Polish and in English used to show both at once, also in the notification.

## 1.8

### Nowości
- Animowany ekran startowy: pierścień się zapełnia, a w środek uderza błyskawica. Na dole jest logo NullPointer Studio (Android 12 i nowsze).
- Znak studia na dole ekranu ustawień.
- Aplikacja raz na dobę sama sprawdza w tle, czy jest nowa wersja, i wysyła powiadomienie z listą zmian i przyciskiem „Zaktualizuj”. Przełącznik jest w sekcji „Aktualizacje”.
- Aplikacja i widget mówią też po angielsku. Język jest taki jak w telefonie, a w sekcji „Język” na ekranie ustawień możesz wybrać inny. Adres, token i dane na widgecie zostają bez zmian.

### Poprawki
- Po zmianie języka w ustawieniach telefonu widget od razu mówi nowym językiem, także przy zamkniętej aplikacji.
- Widget 2×1 pokazuje całą kwotę netto. Wcześniej na części telefonów jej koniec zastępował wielokropek.
- Podpowiedź o dodawaniu widgetu, komunikaty o błędach i eksport do PDF mają polskie litery.
- W jasnym motywie Arctic godzina i bateria u góry ekranu są czytelne.
- W ciemnych motywach napis na przycisku **Sprawdź aktualizacje** ma kolor motywu. Wcześniej był fioletowy.

### English

- The app and the widget now speak English too. The language follows the phone, and you can pick another one in the “Language” section on the settings screen. The address, the token and the data on the widget stay as they were.
- Animated start screen: a ring fills up and a flash of lightning strikes its centre. The NullPointer Studio logo is at the bottom (Android 12 and newer).
- The studio mark is at the bottom of the settings screen.
- Once a day the app checks in the background for a new version and sends a notification with the list of changes and an “Update” button. The switch is in the “Updates” section.
- After you change the language in the phone's settings, the widget speaks the new one right away, also when the app is closed.
- The 2×1 widget shows the whole net amount. On some phones its end used to be replaced with an ellipsis.
- In Polish, the hint about adding the widget, the error messages and the PDF export now have Polish letters.
- In the light Arctic theme, the clock and the battery at the top of the screen are readable.
- In dark themes, the text of the **Check for updates** button has the colour of the theme. It used to be purple.

## 1.7

### Nowy rok
- Gdy podłączony arkusz jest z innego roku niż bieżący, aplikacja i widget piszą „Arkusz z 2026” zamiast pokazywać zeszłoroczne kwoty jako bieżące. Skryptu Google nie trzeba wdrażać ponownie.
- Jak przejść na nowy rok: zrób kopię arkusza, w podłączonym wyczyść godziny i wpisz nowy rok w `Ustawienia!B5`, a w aplikacji dotknij **Zapisz i odśwież**.

### Aktualizacje
- Aplikacja sama proponuje nową wersję i wypisuje wszystkie zmiany od tej, którą masz, także z pominiętych wersji. Pobiera ją, sprawdza i instaluje bez wychodzenia na GitHuba.
- Po aktualizacji raz pokazuje się „Co nowego”, a cała historia zmian jest na dole ekranu ustawień.

### Poprawki
- **Zapisz i odśwież** od razu pobiera dane i pokazuje wynik pod przyciskiem. Wcześniej tylko zapisywało adres.
- Eksport CSV otwiera się poprawnie w polskim Excelu i Arkuszach Google: kolumny rozdziela średnik, a polskie litery są czytelne.
- Zmiana motywu od razu zmienia widget.

## 1.6 (2026-11-17)

### Co nowego
- Widget domyślnie dodaje się w rozmiarze **2x1**
- Czytelniejszy układ 2x1: większe kwoty z „zł”, gdy komórka ma zapas wysokości
- Przycisk **+** do szybkiego wpisywania godzin działa także w 2x1

Istniejący widget: przytrzymaj go i przeciągnij uchwyty do 2x1 albo usuń i dodaj ponownie.

## 1.5 (2026-11-17)

### Co nowego

#### Przycisk + na widgecie — szybkie wpisywanie godzin
- Otwiera małe okno na ekranie głównym: wybór **Dziś / Wczoraj**, licznik godzin (krok 0,5 h) i szybkie przyciski 4/6/8/10/12 h
- **Zapisz** wpisuje godziny bezpośrednio do arkusza (kolumna D) i od razu aktualizuje widget
- Pokazuje aktualną wartość z arkusza; ustawienie 0 h usuwa wpis
- Przycisk **Otwórz arkusz** otwiera Google Sheets w komórce wybranego dnia

#### Tap na dane = odświeżenie
- Podczas odświeżania obok nazwy miesiąca widać ↻

#### Poprawki
- Naprawiono link do komórki: wskazywał kolumnę B i był przesunięty o wiersz (godziny są w kolumnie D, dzień 1 = wiersz 4)

### Wymagana aktualizacja Apps Script
Wklej nowy `appsscript/Code.gs` (zachowaj swój `SECRET_TOKEN`), a następnie **Wdróż → Zarządzaj wdrożeniami → ✏️ → Wersja: Nowa wersja → Wdróż**. Dzięki temu adres URL się nie zmieni.

## 1.4 (2026-11-17)

### Co nowego

#### Poprawka: tap na widget otwiera Google Sheets
- Naprawiono problem z otwieraniem arkusza po tapnieciu widgetu
- Tap jednoczesnie otwiera arkusz w komorce dzisiejszego dnia i odswierza dane w tle

#### Pozostale zmiany z v1.3
- 8 motywow widgetu (Material You, Neon Pulse, Deep Ocean, Sunset Ember, Arctic, Violet Aura, Emerald Matrix)
- Eksport CSV/PDF z calego roku
- Wizualny wybor motywu w ustawieniach

## 1.3 (2026-11-16)

### Co nowego

#### Motywy (8 do wyboru)
- **Material You** — dynamiczne kolory dopasowane do tapety (Android 12+)
- **Tech Dark** (domyslny), Neon Pulse, Deep Ocean, Sunset Ember, Arctic, Violet Aura, Emerald Matrix
- Wizualny wybor motywu w ustawieniach z podgladem kolorow

#### Quick-link do arkusza
- Dotknij widget, zeby otworzyc Google Sheets bezposrednio w komorce dzisiejszego dnia
- Szybkie wpisywanie godzin zaraz po pracy

#### Eksport danych
- Eksport CSV/PDF z calego roku (12 miesiecy) bezposrednio z aplikacji
- Udostepnianie pliku przez systemowy share sheet

## 1.2 (2026-11-16)

### Stabilniejsze odświeżanie

#### Poprawki
- **Widget nie pokazuje "Błąd" przy chwilowym braku sieci** — jeśli widget miał wcześniej poprawne dane, zachowuje je i wyświetla delikatny hint w kolorze amber ("Dane z HH:MM · dotknij, by ponowić") zamiast zastępować wszystko ekranem błędu. Błąd pojawia się tylko gdy nigdy nie było udanego odświeżenia.
- **Kliknięcie nie czyści danych** — dotknięcie widgetu nie pokazuje już "Wczytywanie..." jeśli dane są już załadowane, unika migania.

## 1.1 (2026-07-29)

### Responsywny layout

Widget automatycznie dostosowuje treść do swojego rozmiaru. Można go teraz zmniejszyć do **2×1** (2 kolumny × 1 wiersz) — wszystkie kluczowe dane (miesiąc, brutto, netto) pozostają widoczne.

#### Trzy rozmiary

- **2×1**: skrót miesiąca i rok, brutto i netto w jednym wierszu, bez groszy
- **3×1**: pełna nazwa miesiąca, kwoty z groszami obok siebie
- **3×2 i większe**: brutto i netto w osobnych wierszach oraz czas synchronizacji

## 1.0 (2026-07-29)

### Pierwsza wersja

Widget na ekran główny Androida pokazujący brutto/netto zarobione w bieżącym miesiącu.

#### Co jest w środku
- Widget (Jetpack Glance) z odświeżaniem w tle co 30 min (WorkManager) i na dotknięcie
- Ekran ustawień do wpisania adresu Web App (Google Apps Script) i tokenu
- Backend (`appsscript/Code.gs`) czytający zakładkę „Podsumowanie” z Twojego arkusza Google Sheets
