# Przychodnia – system zarządzania zasobami

Aplikacja webowa wspomagająca administratora przychodni w zarządzaniu **pacjentami**, **lekarzami** i **gabinetami**.
Projekt realizowany w ramach przedmiotu *Technologie Obiektowe* (AGH) – **Etap 1**.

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
   - [Wymagania wspólne](#4-wymagania-wspólne)
6. [Testy](#testy)

---

## Uruchomienie

### Wymagania

- **JDK 25** (np. OpenJDK 25). Gradle wykrywa go automatycznie jako *toolchain*. Sam Gradle Wrapper potrzebuje do działania dowolnej JDK w wersji 17 lub nowszej.
- Nic więcej – Gradle pobiera się przez wrapper, a baza SQLite jest plikiem.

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

Port można zmienić parametrem: `.\gradlew.bat bootRun --args="--server.port=8081"`.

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

Kod jest zorganizowany **według funkcjonalności** (package-by-feature) – każdy zasób ma własny pakiet z kompletem warstw:

```
hospital/src/main/java/pl/edu/agh/to/hospital
├── HospitalApplication.java
├── config/       OpenApiConfig             – opis API w Swaggerze
├── exception/    GlobalExceptionHandler    – mapowanie wyjątków na odpowiedzi HTTP (Problem Details)
│                 ResourceNotFoundException, ResourceAlreadyExistsException
├── patient/      Patient, Pesel, CreatePatientRequest, PatientRepository, PatientService, PatientController
├── doctor/       Doctor, Pwz, MedicalSpecialty, CreateDoctorRequest, DoctorRepository, DoctorService, DoctorController
└── room/         Room, CreateRoomRequest, RoomRepository, RoomService, RoomController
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
- **Jednolita obsługa błędów.** `GlobalExceptionHandler` zamienia wyjątki na odpowiedzi w formacie [RFC 9457 Problem Details](https://www.rfc-editor.org/rfc/rfc9457) (`application/problem+json`). Przyczyna błędu jest w polu `detail` i frontend wyświetla ją użytkownikowi.
- **DTO na wejściu.** Żądania tworzenia (`Create*Request`) są oddzielone od encji, więc klient nie może np. ustawić `id`.
- **Zasoby adresowane identyfikatorem biznesowym.** Pacjent jest identyfikowany przez PESEL, lekarz przez PWZ, a gabinet przez numer (np. `GET /patients/44051401359`).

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

    Patient *-- "1" Pesel : identyfikuje
    Doctor *-- "1" Pwz : identyfikuje
    Doctor --> "1" MedicalSpecialty : specjalizacja

    note for Pesel "unikalny w systemie\n11 cyfr\npoprawna data urodzenia\npoprawna cyfra kontrolna"
    note for Pwz "unikalny w systemie\n7 cyfr, nie zaczyna się od 0\ncyfra kontrolna = Σ(cyfra·waga) mod 11"
    note for Room "number: niepusty,\nunikalny w obrębie przychodni"
    note for Patient "name, surname: wymagane, niepuste"
    note for Doctor "name, surname: wymagane, niepuste\nspecjalizacja: wymagana"
```

Uwagi do diagramu:

- `Pesel` i `Pwz` są **obiektami wartości** (porównywane po wartości, niezmienne). Należą do swojej encji, stąd kompozycja.
- W etapie 1 pacjenci, lekarze i gabinety są od siebie niezależni. Powiązania między nimi (np. wizyty) dojdą w kolejnych etapach.

---

## REST API

Pełny, opisany kontrakt jest dostępny w Swagger UI: http://localhost:8080/swagger-ui.html.

| Metoda | Ścieżka | Opis | Odpowiedzi |
|---|---|---|---|
| `GET` | `/patients` | Lista pacjentów | 200 |
| `GET` | `/patients/{pesel}` | Szczegóły pacjenta | 200, 400, 404 |
| `POST` | `/patients` | Dodanie pacjenta | 201, 400, 409 |
| `DELETE` | `/patients/{pesel}` | Usunięcie pacjenta | 204, 400, 404 |
| `GET` | `/doctors` | Lista lekarzy | 200 |
| `GET` | `/doctors/{pwz}` | Szczegóły lekarza | 200, 400, 404 |
| `POST` | `/doctors` | Dodanie lekarza | 201, 400, 409 |
| `DELETE` | `/doctors/{pwz}` | Usunięcie lekarza | 204, 400, 404 |
| `GET` | `/rooms` | Lista gabinetów | 200 |
| `GET` | `/rooms/{number}` | Szczegóły gabinetu | 200, 404 |
| `POST` | `/rooms` | Dodanie gabinetu | 201, 400, 409 |
| `DELETE` | `/rooms/{number}` | Usunięcie gabinetu | 204, 404 |

Kody błędów: **400** – niepoprawne lub brakujące dane, **404** – zasób nie istnieje, **409** – naruszenie unikalności.

Przykład z `curl`:

```bash
curl -X POST http://localhost:8080/patients \
     -H "Content-Type: application/json" \
     -d '{"name":"Jan","surname":"Kowalski","pesel":"44051401359"}'
```

![Swagger UI](docs/screenshots/swagger-1-overview.png)

---

## Przypadki użycia

Wszystkie przypadki użycia są dostępne w panelu administratora pod adresem http://localhost:8080/.
Zasoby przełącza się zakładkami **Pacjenci / Lekarze / Gabinety**.

**Przykładowe poprawne dane do testów:**

| Pacjenci (PESEL) | Lekarze (PWZ) |
|---|---|
| `44051401359`, `85120312343`, `02281505670`, `77070743218` | `3123456`, `2234567`, `1345678`, `1654321` |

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

### 4. Wymagania wspólne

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

Tak samo zachowują się `GET` i `DELETE` dla lekarzy (`/doctors/{pwz}`) i gabinetów (`/rooms/{number}`).

#### Spójność danych

Walidacja odbywa się przed zapisem, a operacje zapisu i usunięcia są transakcyjne. Żadna z nieudanych operacji pokazanych wyżej (niepoprawny PESEL/PWZ, duplikat, brak danych) nie zmieniła zawartości list.

---

## Testy

Testy jednostkowe obejmują reguły biznesowe modelu domeny:

| Klasa testowa | Co sprawdza |
|---|---|
| `PeselTest` | format (11 cyfr), poprawność daty urodzenia (różne stulecia, lata przestępne), cyfra kontrolna, równość po wartości |
| `PatientTest` | wymagane imię/nazwisko/PESEL, przycinanie białych znaków |
| `PwzTest` | format (7 cyfr, bez wiodącego zera), cyfra kontrolna, równość po wartości |
| `DoctorTest` | wymagane imię/nazwisko/PWZ/specjalizacja, przycinanie białych znaków |
| `RoomTest` | wymagany, niepusty numer gabinetu, przycinanie białych znaków |
| `HospitalApplicationTests` | poprawne uruchomienie kontekstu Spring |

```powershell
cd hospital
.\gradlew.bat test
```
