# Przychodnia – system zarządzania zasobami

Aplikacja webowa wspomagająca administratora przychodni w zarządzaniu **pacjentami**, **lekarzami**, **gabinetami**
oraz w planowaniu **dyżurów** lekarzy z uwzględnieniem zajętości lekarzy i gabinetów.
Projekt realizowany w ramach przedmiotu *Technologie Obiektowe* (AGH) – **Etap 2**.

- Backend: **Java 25**, **Spring Boot 4** (Web MVC, Data JPA), Hibernate
- Baza danych: **SQLite** (plik `hospital/app.db`, tworzony automatycznie – nie wymaga instalowania serwera bazy)
- Dokumentacja API: **OpenAPI 3 / Swagger UI** (springdoc)
- Frontend: statyczna strona HTML + JavaScript serwowana przez aplikację
- Testy: **JUnit 5**

## Spis treści

1. [Uruchomienie](#uruchomienie)
2. [Architektura](#architektura)
3. [Model domeny (UML)](#model-domeny-uml)
4. [REST API](#rest-api)
5. [Przypadki użycia](#przypadki-użycia)
   - [Pacjenci](#1-zarządzanie-pacjentami)
   - [Lekarze](#2-zarządzanie-lekarzami)
   - [Gabinety](#3-zarządzanie-gabinetami)
   - [Dyżury](#4-zarządzanie-dyżurami)
   - [Usuwanie lekarzy i gabinetów z dyżurami](#5-usuwanie-lekarzy-i-gabinetów-z-dyżurami)
   - [Wymagania wspólne](#6-wymagania-wspólne)
6. [Instrukcja dla użytkownika](#instrukcja-dla-użytkownika)
7. [Baza danych i migracja](#baza-danych-i-migracja)
8. [Testy](#testy)

---

## Uruchomienie

### Wymagania

- **JDK 25** (np. OpenJDK 25). Gradle wykrywa go automatycznie jako *toolchain*. Sam Gradle Wrapper potrzebuje do działania dowolnej JDK w wersji 17 lub nowszej.
- Nic więcej – Gradle pobiera się przez wrapper, a baza SQLite jest plikiem.

Jeśli `gradlew` zgłasza błąd `JAVA_HOME is not set`, wskaż katalog z JDK 25 (ścieżka przykładowa – JDK zainstalowane przez IntelliJ IDEA leży zwykle w `%USERPROFILE%\.jdks`):

```powershell
$env:JAVA_HOME = "C:\Users\<użytkownik>\.jdks\openjdk-25"
```

### Start aplikacji

Windows (PowerShell):

```powershell
cd hospital
.\gradlew.bat bootRun
```

Linux / macOS:

```bash
cd hospital
./gradlew bootRun
```

Aplikacja startuje na porcie **8080**:

| Co | Adres |
|---|---|
| Panel administratora (frontend) | http://localhost:8080/ |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Specyfikacja OpenAPI (JSON) | http://localhost:8080/v3/api-docs |


### Uruchomienie testów

```powershell
cd hospital
.\gradlew.bat test
```

Raport HTML z testów: `hospital/build/reports/tests/test/index.html`.

> **IntelliJ IDEA:** otwórz katalog `hospital` jako projekt (File → Open → `hospital`), aby IDE zaimportowało projekt Gradle.
> Klasa startowa: `pl.edu.agh.to.hospital.HospitalApplication`.

---

## Architektura

Kod jest zorganizowany **według funkcjonalności** – każdy zasób ma własny pakiet:

```
hospital/src/main/java/pl/edu/agh/to/hospital
├── HospitalApplication.java
├── config/       OpenApiConfig             – opis API w Swaggerze
├── exception/    GlobalExceptionHandler    – mapowanie wyjątków na odpowiedzi HTTP (Problem Details)
│                 ResourceNotFoundException, ResourceAlreadyExistsException,
│                 DutyConflictException, ResourceInUseException
├── patient/      Patient, Pesel, PatientRepository, PatientService, PatientController
│                 dto/ CreatePatientRequest, PatientResponse
├── doctor/       Doctor, Pwz, MedicalSpecialty, DoctorRepository, DoctorService, DoctorController
│                 dto/ CreateDoctorRequest, DoctorResponse
├── room/         Room, RoomRepository, RoomService, RoomController
│                 dto/ CreateRoomRequest, RoomResponse
└── duty/         Duty, DutyRepository, DutyService, DutyController
                  dto/ CreateDutyRequest, DutyResponse
```

Warstwy w każdym pakiecie:

```mermaid
flowchart LR
    UI["Frontend<br/>(static/index.html, app.js)"] -- HTTP/JSON --> C["*Controller<br/>REST, OpenAPI"]
    C --> S["*Service<br/>reguły biznesowe, @Transactional"]
    S --> D["Model domeny<br/>encje + value objects"]
    S --> R["*Repository<br/>Spring Data JPA"]
    R --> DB[("SQLite<br/>app.db")]
    C -. wyjątki .-> H["GlobalExceptionHandler<br/>400 / 404 / 409"]
```

Najważniejsze decyzje projektowe:

- **Walidacja w modelu domeny.** Encje (`Patient`, `Doctor`, `Room`) i obiekty wartości (`Pesel`, `Pwz`) sprawdzają swoje niezmienniki w konstruktorach. Nie da się utworzyć obiektu w niepoprawnym stanie, niezależnie od tego, skąd przychodzą dane.
- **Value objects dla identyfikatorów biznesowych.** `Pesel` i `Pwz` hermetyzują format i algorytm sumy kontrolnej. Są zapisywane jako `@Embeddable`, czyli kolumny w tabeli właściciela.
- **Unikalność na dwóch poziomach.** Serwis sprawdza duplikat przed zapisem i zwraca czytelny komunikat. Dodatkowo kolumny `pesel`, `pwz` i `number` mają ograniczenie `UNIQUE` w bazie, co chroni przed wyścigiem dwóch równoczesnych żądań.
- **Spójność danych.** Operacje modyfikujące są w `@Transactional`, a cała walidacja odbywa się *przed* zapisem. Nieudana operacja niczego nie zapisuje.
- **Jednolita obsługa błędów.** `GlobalExceptionHandler` zamienia wyjątki na odpowiedzi w formacie (`application/problem+json`). Przyczyna błędu jest w polu `detail` i frontend wyświetla ją użytkownikowi. Wyjątki warstwy persystencji (`DataAccessException`, `PersistenceException`) są przechwytywane i zamieniane na ogólny komunikat, więc użytkownik nigdy nie dostaje surowego błędu bazy danych.
- **DTO na wejściu i wyjściu.** Żądania tworzenia (`Create*Request`) i odpowiedzi (`*Response`) są oddzielone od encji, więc klient nie może np. ustawić `id`, a zmiana encji nie zmienia automatycznie kontraktu API.
- **Zasoby adresowane identyfikatorem biznesowym.** Pacjent jest identyfikowany przez PESEL, lekarz przez PWZ, a gabinet przez numer (np. `GET /patients/44051401359`). Dyżur nie ma naturalnego identyfikatora, więc jest adresowany przez wygenerowane `id` (`GET /duties/1`).
- **Dyżur jako osobna encja.** `Duty` łączy lekarza i gabinet (relacje `@ManyToOne`) z terminem: dniem, godziną rozpoczęcia i godziną zakończenia. Reguły dotyczące samego terminu (rozpoczęcie przed zakończeniem, ten sam dzień, minimalna długość, brak dyżurów w przeszłości) są sprawdzane w konstruktorze `Duty`.
- **Wykrywanie kolizji w bazie.** Reguły wymagające wiedzy o innych dyżurach sprawdza `DutyService` zapytaniami `DutyRepository`. Dwa przedziały kolidują, gdy `istniejący.start < nowy.koniec` **i** `istniejący.koniec > nowy.start`. Nierówności są ostre, więc dyżur może się zacząć dokładnie wtedy, gdy inny się kończy. Kolizja lekarza jest sprawdzana niezależnie od gabinetu, a kolizja gabinetu niezależnie od lekarza.
- **Ochrona powiązanych danych.** Przed usunięciem lekarza lub gabinetu serwis sprawdza, czy ma on przypisane dyżury (`existsByDoctor` / `existsByRoom`). Jeśli tak, operacja kończy się błędem 409 i nic nie zostaje usunięte. Usunięcie dyżuru zwalnia termin lekarza i gabinetu, bo kolizje są liczone wyłącznie na podstawie istniejących dyżurów.

---

## Model domeny (UML)

```mermaid
classDiagram
    direction LR

    class Patient {
        <<Entity>>
        -Long id
        -String name
        -String surname
        -Pesel pesel
        +Patient(name, surname, pesel)
    }

    class Pesel {
        <<Value Object>>
        -String value
        +Pesel(value)
        +getValue() String
    }

    class Doctor {
        <<Entity>>
        -Long id
        -String name
        -String surname
        -Pwz pwz
        -MedicalSpecialty medicalSpecialty
        +Doctor(name, surname, pwz, medicalSpecialty)
    }

    class Pwz {
        <<Value Object>>
        -String value
        +Pwz(value)
        +getValue() String
    }

    class MedicalSpecialty {
        <<enumeration>>
        ANESTHESIOLOGY
        CARDIOLOGY
        DERMATOLOGY
        GERIATRICS
        PUBLIC_HEALTH
        INTERNAL_MEDICINE
        FAMILY_MEDICINE
        PEDIATRICS
        NEUROLOGY
        OPHTHALMOLOGY
        ORTHOPEDICS
    }

    class Room {
        <<Entity>>
        -Long id
        -String number
        +Room(number)
    }

    class Duty {
        <<Entity>>
        -Long id
        -Doctor doctor
        -Room room
        -LocalDate date
        -LocalTime startTime
        -LocalTime endTime
        +Duty(doctor, room, date, startTime, endTime)
        +validateDateAndTime(date, startTime, endTime) DateValidationResult$
    }

    Patient *-- "1" Pesel : identyfikuje
    Doctor *-- "1" Pwz : identyfikuje
    Doctor --> "1" MedicalSpecialty : specjalizacja
    Duty "0..*" --> "1" Doctor : pełniony przez
    Duty "0..*" --> "1" Room : odbywa się w

    note for Pesel "unikalny w systemie\n11 cyfr\npoprawna data urodzenia\npoprawna cyfra kontrolna"
    note for Pwz "unikalny w systemie\n7 cyfr, nie zaczyna się od 0\ncyfra kontrolna = Σ(cyfra·waga) mod 11"
    note for Room "number: niepusty,\nunikalny w obrębie przychodni"
    note for Patient "name, surname: wymagane, niepuste"
    note for Doctor "name, surname: wymagane, niepuste\nspecjalizacja: wymagana\nnie można usunąć, gdy ma dyżury"
    note for Duty "lekarz i gabinet: wymagane, istniejące\nstartTime przed endTime, ten sam dzień\nmin. 30 minut, nie w przeszłości\nbrak kolizji lekarza i gabinetu\n(styk przedziałów dozwolony)"
```

Gabinetu, podobnie jak lekarza, nie można usunąć, gdy ma przypisany co najmniej jeden dyżur. Relacja jest jednokierunkowa (`Duty` → `Doctor`, `Duty` → `Room`): dyżury lekarza lub gabinetu pobiera repozytorium (`findByDoctor…`, `findByRoom…`), dzięki czemu encje z etapu 1 nie musiały się zmienić.

---

## REST API

Pełny, opisany jest dostępny w Swagger UI: http://localhost:8080/swagger-ui.html.

| Metoda | Ścieżka | Opis | Odpowiedzi |
|---|---|---|---|
| `GET` | `/patients` | Lista pacjentów | 200 |
| `GET` | `/patients/{pesel}` | Szczegóły pacjenta | 200, 400, 404 |
| `POST` | `/patients` | Dodanie pacjenta | 201, 400, 409 |
| `DELETE` | `/patients/{pesel}` | Usunięcie pacjenta | 204, 400, 404 |
| `GET` | `/doctors` | Lista lekarzy | 200 |
| `GET` | `/doctors/{pwz}` | Szczegóły lekarza | 200, 400, 404 |
| `GET` | `/doctors/{pwz}/duties` | Dyżury lekarza (posortowane po dniu i godzinie) | 200, 400, 404 |
| `POST` | `/doctors` | Dodanie lekarza | 201, 400, 409 |
| `DELETE` | `/doctors/{pwz}` | Usunięcie lekarza | 204, 400, 404, 409 |
| `GET` | `/rooms` | Lista gabinetów | 200 |
| `GET` | `/rooms/{number}` | Szczegóły gabinetu | 200, 404 |
| `GET` | `/rooms/{number}/duties` | Dyżury w gabinecie (posortowane po dniu i godzinie) | 200, 404 |
| `POST` | `/rooms` | Dodanie gabinetu | 201, 400, 409 |
| `DELETE` | `/rooms/{number}` | Usunięcie gabinetu | 204, 404, 409 |
| `GET` | `/duties` | Lista dyżurów | 200 |
| `GET` | `/duties/{id}` | Szczegóły dyżuru (lekarz, gabinet, termin) | 200, 400, 404 |
| `POST` | `/duties` | Dodanie dyżuru | 201, 400, 404, 409 |
| `DELETE` | `/duties/{id}` | Usunięcie dyżuru (zwalnia termin lekarza i gabinetu) | 204, 400, 404 |

Kody błędów:

- **400** – niepoprawne lub brakujące dane (np. niepoprawny PESEL/PWZ, zły przedział czasu dyżuru, `id` niebędące liczbą),
- **404** – zasób nie istnieje (także lekarz lub gabinet wskazany przy dodawaniu dyżuru),
- **409** – konflikt: naruszenie unikalności, kolizja dyżuru z innym dyżurem lekarza lub gabinetu, próba usunięcia lekarza lub gabinetu z przypisanymi dyżurami.

Przykład z `curl`:

```bash
curl -X POST http://localhost:8080/patients \
     -H "Content-Type: application/json" \
     -d '{"name":"Jan","surname":"Kowalski","pesel":"44051401359"}'

curl -X POST http://localhost:8080/duties \
     -H "Content-Type: application/json" \
     -d '{"doctorPwz":"3123456","roomNumber":"101","date":"2027-01-15","startTime":"08:00","endTime":"12:00"}'
```

![Swagger UI](docs/screenshots/swagger-1-overview.png)

---

## Przypadki użycia

Wszystkie przypadki użycia są dostępne w panelu administratora pod adresem http://localhost:8080/.
Zasoby przełącza się zakładkami **Pacjenci / Lekarze / Gabinety / Dyżury**.

**Przykładowe poprawne dane do testów:**

| Pacjenci (PESEL) | Lekarze (PWZ) | Gabinety |
|---|---|---|
| `44051401359`, `85120312343`, `02281505670`, `77070743218` | `3123456`, `2234567`, `1345678`, `1654321` | `101`, `102`, `A-12` |

### 1. Zarządzanie pacjentami

#### Dodanie pacjenta

Wypełnij pola *Imię*, *Nazwisko*, *PESEL* i kliknij **Dodaj**.

![Formularz dodawania pacjenta](docs/screenshots/pat-1-add-form.png)

#### Wyświetlenie listy pacjentów

Po dodaniu pacjent pojawia się w tabeli, a nad nią widać komunikat o powodzeniu. Przycisk **Odśwież** ponownie pobiera listę z serwera.

![Lista pacjentów](docs/screenshots/pat-2-list.png)

#### Wyświetlenie szczegółów pacjenta

Przycisk **Szczegóły** w wierszu pobiera pacjenta z serwera (`GET /patients/{pesel}`) i pokazuje jego dane.

![Szczegóły pacjenta](docs/screenshots/pat-3-details.png)

#### Usunięcie pacjenta

Przycisk **Usuń** w wierszu, a następnie potwierdzenie w oknie dialogowym przeglądarki. Pacjent znika z listy.

![Usunięcie pacjenta](docs/screenshots/pat-4-deleted.png)

#### Reguły biznesowe

| Reguła | Zrzut |
|---|---|
| PESEL musi być poprawny (zła cyfra kontrolna `44051401358`) | ![Niepoprawny PESEL](docs/screenshots/pat-5-invalid-pesel.png) |
| PESEL musi być unikalny (ponowne dodanie `44051401359`) | ![Duplikat PESEL](docs/screenshots/pat-6-duplicate-pesel.png) |
| Wszystkie dane są wymagane (puste nazwisko) | ![Brak nazwiska](docs/screenshots/pat-7-missing-field.png) |

### 2. Zarządzanie lekarzami

#### Dodanie lekarza

Wypełnij *Imię*, *Nazwisko*, *Numer PWZ*, wybierz *Specjalizację* z listy i kliknij **Dodaj**.

![Formularz dodawania lekarza](docs/screenshots/doc-1-add-form.png)

#### Wyświetlenie listy lekarzy

![Lista lekarzy](docs/screenshots/doc-2-list.png)

#### Wyświetlenie szczegółów lekarza

![Szczegóły lekarza](docs/screenshots/doc-3-details.png)

#### Usunięcie lekarza

![Usunięcie lekarza](docs/screenshots/doc-4-deleted.png)

#### Reguły biznesowe

| Reguła | Zrzut |
|---|---|
| PWZ musi być poprawny (zła cyfra kontrolna `1123456`) | ![Niepoprawny PWZ](docs/screenshots/doc-5-invalid-pwz.png) |
| PWZ musi być unikalny (ponowne dodanie `3123456`) | ![Duplikat PWZ](docs/screenshots/doc-6-duplicate-pwz.png) |
| Lekarz musi mieć specjalizację | ![Brak specjalizacji](docs/screenshots/doc-7-missing-specialty.png) |

### 3. Zarządzanie gabinetami

#### Dodanie gabinetu

Wpisz numer lub oznaczenie gabinetu (np. `101`, `A-12`) i kliknij **Dodaj**.

![Formularz dodawania gabinetu](docs/screenshots/room-1-add-form.png)

#### Wyświetlenie listy gabinetów

![Lista gabinetów](docs/screenshots/room-2-list.png)

#### Wyświetlenie szczegółów gabinetu

![Szczegóły gabinetu](docs/screenshots/room-3-details.png)

#### Usunięcie gabinetu

![Usunięcie gabinetu](docs/screenshots/room-4-deleted.png)

#### Reguły biznesowe

| Reguła | Zrzut |
|---|---|
| Numer gabinetu musi być unikalny (ponowne dodanie `101`) | ![Duplikat numeru](docs/screenshots/room-5-duplicate.png) |
| Numer gabinetu jest wymagany (same spacje) | ![Brak numeru](docs/screenshots/room-6-missing-number.png) |

### 4. Zarządzanie dyżurami

Dyżur określa przedział czasu, w którym konkretny lekarz pracuje w konkretnym gabinecie. Przed dodaniem dyżuru w systemie muszą istnieć lekarz i gabinet.

#### Dodanie dyżuru

W zakładce **Dyżury** wybierz *Lekarza* i *Gabinet* z list (wypełniają się istniejącymi lekarzami i gabinetami), podaj *Dzień*, godzinę *Od* i *Do*, a następnie kliknij **Dodaj**. Po powodzeniu nad listą pojawia się zielony komunikat z opisem dodanego dyżuru.

![Formularz dodawania dyżuru](docs/screenshots/duty-1-add-form.png)

#### Wyświetlenie listy dyżurów

Tabela pokazuje wszystkie dyżury: identyfikator, lekarza (imię, nazwisko, PWZ), gabinet, dzień oraz godziny rozpoczęcia i zakończenia.

![Lista dyżurów](docs/screenshots/duty-2-list.png)

#### Wyświetlenie szczegółów dyżuru

Przycisk **Szczegóły** pobiera dyżur z serwera (`GET /duties/{id}`). Szczegóły jednoznacznie identyfikują lekarza (PWZ), gabinet (numer) i termin dyżuru.

![Szczegóły dyżuru](docs/screenshots/duty-3-details.png)

#### Dyżury lekarza w jego szczegółach

W zakładce **Lekarze** przycisk **Szczegóły** pokazuje, oprócz danych lekarza, tabelę *Dyżury lekarza* z gabinetem i terminem każdego dyżuru (`GET /doctors/{pwz}/duties`), posortowaną po dniu i godzinie.

![Dyżury lekarza](docs/screenshots/duty-4-doctor-duties.png)

#### Dyżury gabinetu w jego szczegółach

Analogicznie w zakładce **Gabinety** szczegóły gabinetu zawierają tabelę *Dyżury w gabinecie* z lekarzem i terminem każdego dyżuru (`GET /rooms/{number}/duties`).

![Dyżury gabinetu](docs/screenshots/duty-5-room-duties.png)

#### Usunięcie dyżuru

Przycisk **Usuń** w wierszu i potwierdzenie w oknie dialogowym. Usunięcie zwalnia termin lekarza i gabinetu – w tym samym czasie można od razu zaplanować inny dyżur.

![Usunięcie dyżuru](docs/screenshots/duty-6-deleted.png)

#### Reguły biznesowe

Przykłady zakładają istniejący dyżur lekarza `3123456` w gabinecie `101` w dniu `15.01.2027` w godzinach `10:00–12:00`.

| Reguła | Przykład | Zrzut |
|---|---|---|
| Lekarz musi istnieć w systemie | dyżur dla PWZ, którego nie ma w bazie (np. przez Swagger) → **404** | ![Nieistniejący lekarz](docs/screenshots/duty-7-doctor-not-found.png) |
| Gabinet musi istnieć w systemie | dyżur w gabinecie, którego nie ma w bazie (np. przez Swagger) → **404** | ![Nieistniejący gabinet](docs/screenshots/duty-8-room-not-found.png) |
| Rozpoczęcie musi być wcześniejsze niż zakończenie | `10:00–10:00` → **400** (`12:00–10:00` jest traktowane jak przejście przez północ, patrz niżej) | ![Zły przedział](docs/screenshots/duty-9-invalid-range.png) |
| Dyżur zaczyna się i kończy tego samego dnia | `22:00–02:00` → **400** (najpóźniejsze zakończenie to `23:59`) | — |
| Dyżur trwa co najmniej 30 minut | `10:00–10:15` → **400** | — |
| Dyżur nie może zaczynać się w przeszłości | wczorajsza data → **400** | — |
| Lekarz nie może mieć dwóch dyżurów w tym samym czasie, niezależnie od gabinetu | ten sam lekarz, gabinet `102`, `11:00–13:00` → **409** | ![Kolizja lekarza](docs/screenshots/duty-10-doctor-conflict.png) |
| W gabinecie nie może być dwóch dyżurów w tym samym czasie, niezależnie od lekarza | inny lekarz, gabinet `101`, `09:00–11:00` → **409** | ![Zajęty gabinet](docs/screenshots/duty-11-room-conflict.png) |
| Dyżur może zacząć się dokładnie w chwili zakończenia innego | ten sam lekarz i gabinet, `12:00–14:00` → **201** | ![Styk dyżurów](docs/screenshots/duty-12-adjacent.png) |

Komunikaty błędów zwracane przez API (pole `detail`) i wyświetlane w panelu, np.:

- `Doctor not found with PWZ: 6000001`
- `Room with number 999 does not exist`
- `Duty has to start and end on the same day (end time cannot be past midnight, latest 23:59)`
- `Doctor with PWZ 3123456 already has a duty in this time slot`
- `Room with number 101 is already occupied in this time slot`

### 5. Usuwanie lekarzy i gabinetów z dyżurami

Wprowadzenie dyżurów rozszerza reguły usuwania z etapu 1: **nie można usunąć lekarza ani gabinetu, do którego przypisany jest co najmniej jeden dyżur**. Próba kończy się odpowiedzią **409 Conflict** z przyczyną, a lekarz lub gabinet pozostaje na liście. Aby go usunąć, trzeba najpierw usunąć jego dyżury.

| Przypadek | Komunikat | Zrzut |
|---|---|---|
| Usunięcie lekarza z dyżurami | `Cannot delete doctor with PWZ 3123456 because they have assigned duties` | ![Lekarz z dyżurami](docs/screenshots/duty-13-delete-doctor-in-use.png) |
| Usunięcie gabinetu z dyżurami | `Cannot delete room with number 101 because it has assigned duties` | ![Gabinet z dyżurami](docs/screenshots/duty-14-delete-room-in-use.png) |

### 6. Wymagania wspólne

#### Trwałość danych

Dane są zapisywane w bazie SQLite (`hospital/app.db`) i przetrwają restart aplikacji. Zrzuty poniżej zrobiono po zatrzymaniu i ponownym uruchomieniu aplikacji:

| Pacjenci po restarcie | Lekarze po restarcie |
|---|---|
| ![Pacjenci po restarcie](docs/screenshots/common-persist-patients.png) | ![Lekarze po restarcie](docs/screenshots/common-persist-doctors.png) |

Aby zacząć od pustej bazy, zatrzymaj aplikację i usuń plik `hospital/app.db`.

#### Informowanie o przyczynie błędu

Każdy błąd jest zwracany jako Problem Details z polem `detail`. Frontend pokazuje je w czerwonym komunikacie (patrz zrzuty reguł biznesowych powyżej), a w API widać je bezpośrednio:

![Błędne dane – 400](docs/screenshots/swagger-3-bad-request.png)

#### Operacja na nieistniejącym zasobie

Żądanie o pacjenta z poprawnym, ale nieistniejącym numerem PESEL zwraca **404 Not Found** z opisem:

![Nieistniejący zasób – 404](docs/screenshots/swagger-2-not-found.png)

Tak samo zachowują się `GET` i `DELETE` dla lekarzy (`/doctors/{pwz}`), gabinetów (`/rooms/{number}`) i dyżurów (`/duties/{id}`), a także listy dyżurów nieistniejącego lekarza lub gabinetu.

#### Spójność danych

Walidacja odbywa się przed zapisem, a operacje zapisu i usunięcia są transakcyjne. Żadna z nieudanych operacji pokazanych wyżej (niepoprawny PESEL/PWZ, duplikat, brak danych, kolizja dyżuru, usuwanie lekarza lub gabinetu z dyżurami) nie zmieniła zawartości list.

---

## Instrukcja dla użytkownika

Panel administratora: http://localhost:8080/ (po uruchomieniu aplikacji, patrz [Uruchomienie](#uruchomienie)).

**Budowa ekranu.** U góry są zakładki **Pacjenci**, **Lekarze**, **Gabinety** i **Dyżury**. Każda zakładka ma ten sam układ: formularz dodawania, pole komunikatu (zielone – sukces, czerwone – błąd z przyczyną), panel szczegółów i tabelę z listą. W każdym wierszu tabeli są przyciski **Szczegóły** i **Usuń**, a przycisk **Odśwież** ponownie pobiera listę z serwera.

**Jak zaplanować dyżur – krok po kroku:**

1. W zakładce **Lekarze** dodaj lekarza (imię, nazwisko, numer PWZ, specjalizacja), np. PWZ `3123456`.
2. W zakładce **Gabinety** dodaj gabinet, np. `101`.
3. W zakładce **Dyżury** wybierz lekarza i gabinet z list, ustaw dzień (dziś lub później) i godziny *Od*/*Do* (ten sam dzień, co najmniej 30 minut), a następnie kliknij **Dodaj**.
4. Jeśli lekarz albo gabinet jest w tym czasie zajęty, w czerwonym komunikacie pojawi się przyczyna. Wybierz inny termin, innego lekarza lub inny gabinet. Dyżur może zacząć się dokładnie o godzinie, o której kończy się poprzedni.
5. Grafik lekarza sprawdzisz w zakładce **Lekarze** → **Szczegóły** (tabela *Dyżury lekarza*), a obłożenie gabinetu w zakładce **Gabinety** → **Szczegóły** (tabela *Dyżury w gabinecie*).

**Jak odwołać dyżur.** W zakładce **Dyżury** kliknij **Usuń** przy dyżurze i potwierdź. Termin lekarza i gabinetu zostaje zwolniony.

**Jak usunąć lekarza lub gabinet, który ma dyżury.** Najpierw usuń wszystkie jego dyżury (listę widać w jego szczegółach), a dopiero potem lekarza lub gabinet. Bez tego panel pokaże błąd i nic nie zostanie usunięte.

---

## Baza danych i migracja

Aplikacja korzysta z pliku SQLite `hospital/app.db`. Schemat jest zarządzany przez Hibernate (`spring.jpa.hibernate.ddl-auto=update` w `application.properties`): przy starcie Hibernate porównuje encje ze schematem bazy i **dodaje** brakujące tabele i kolumny, nie usuwając istniejących danych.

Etap 2 nie zmienia tabel z etapu 1 (`patient`, `doctor`, `room`) – dodaje jedynie nową tabelę `duty` z kolumnami `doctor_id` i `room_id` wskazującymi lekarza i gabinet. Dlatego nowa wersja aplikacji uruchamia się na bazie utworzonej w etapie 1 bez żadnych ręcznych kroków:

1. Zatrzymaj starą wersję aplikacji.
2. Uruchom nową wersję (`.\gradlew.bat bootRun`) z tym samym plikiem `hospital/app.db`.
3. Przy starcie Hibernate utworzy tabelę `duty`. Pacjenci, lekarze i gabinety z etapu 1 pozostają bez zmian i można od razu planować dla nich dyżury.

Testy korzystają z osobnej bazy w pamięci (`src/test/resources/application.properties`, `ddl-auto=create-drop`), więc nie modyfikują pliku `app.db`.

---

## Testy

Testy obejmują reguły biznesowe modelu domeny, logikę serwisów (z repozytoriami zastąpionymi atrapami Mockito) oraz zapytania repozytoriów (na bazie SQLite w pamięci). Każda grupa sprawdza poprawne scenariusze, naruszenia reguł biznesowych i przypadki brzegowe.

**Model domeny**

| Klasa testowa | Co sprawdza |
|---|---|
| `PeselTest` | format (11 cyfr), poprawność daty urodzenia (granice miesięcy dla każdego stulecia, lata przestępne, dni 00/31/32), cyfra kontrolna, równość po wartości |
| `PatientTest` | wymagane imię/nazwisko/PESEL, przycinanie białych znaków |
| `PwzTest` | format (7 cyfr, bez wiodącego zera), cyfra kontrolna, równość po wartości |
| `DoctorTest` | wymagane imię/nazwisko/PWZ/specjalizacja, przycinanie białych znaków |
| `RoomTest` | wymagany, niepusty numer gabinetu, przycinanie białych znaków |
| `DutyTest` | wymagane pola, zakończenie równe rozpoczęciu, przejście przez północ, najpóźniejsze zakończenie `23:59`, minimalna długość (dokładnie 30 min i krócej), rozpoczęcie w przeszłości |

**Serwisy**

| Klasa testowa | Co sprawdza |
|---|---|
| `PatientServiceTest` | dodanie pacjenta, **duplikat PESEL** (409, brak zapisu), niepoprawny PESEL, brak danych, pobranie i usunięcie (także nieistniejącego pacjenta) |
| `DoctorServiceTest` | dodanie lekarza, **duplikat PWZ** (409, brak zapisu), niepoprawny PWZ, brak specjalizacji, usunięcie lekarza bez dyżurów, **blokada usunięcia lekarza z dyżurami**, nieistniejący lekarz |
| `RoomServiceTest` | usunięcie gabinetu bez dyżurów, **blokada usunięcia gabinetu z dyżurami**, nieistniejący gabinet, pusty numer |
| `DutyServiceTest` | dodanie dyżuru, nieistniejący lekarz lub gabinet, zły przedział czasu (bez odpytywania bazy), kolizja lekarza, zajęty gabinet, usunięcie dyżuru, nieistniejący dyżur |

**Repozytoria**

| Klasa testowa | Co sprawdza |
|---|---|
| `PatientRepositoryTest` | wyszukiwanie po PESEL, także po usunięciu pacjenta |
| `DoctorRepositoryTest` | wyszukiwanie po PWZ, także po usunięciu lekarza |
| `DutyRepositoryTest` | wykrywanie kolizji (identyczny przedział, nachodzenie z lewej i prawej, zawieranie, **styk przedziałów nie jest kolizją**), brak kolizji dla innego lekarza/gabinetu i innego dnia, sortowanie dyżurów po dniu i godzinie, brak przypisanych dyżurów lekarza i gabinetu po usunięciu dyżuru |
| `HospitalApplicationTests` | poprawne uruchomienie kontekstu Spring |
