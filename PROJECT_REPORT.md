# Zpráva o projektu – Gym System (Checkpoint 2)

## Popis aplikace

Gym System je backendová aplikace pro jednoduchou správu fitness centra. Poskytuje REST API pro:

- **Uživatele**: registrace člena a správa uživatelů (admin).
- **Produkty**: CRUD nad katalogem produktů.
- **Členství**: CRUD členství uživatelů.
- **Návštěvy**: registrace návštěv člena a netriviální logika (XP/level/coins).
- **Objednávky**: netriviální CRUD objednávek s více položkami (Order + OrderItem) a vazbou na člena a produkty.
- **Oblíbené produkty**: přidání/odebrání produktu do oblíbených (member).

Architektura je vrstvená: **controller (REST)** → **service (business logika)** → **DAO/persistence** → **DB**.

## Struktura projektu

Modul `gym_system`:

- `domain/` – JPA entity (User/Member/Admin, Product, Order, OrderItem, Visit, Profile, Membership ...)
- `dao/` – perzistentní vrstva (EntityManager přes BaseDao/GenericDao)
- `service/` – business logika s transakcemi
- `controllers/` – REST rozhraní
- `security/` – Spring Security konfigurace + UserDetails
- `dto/` – DTO pro REST (např. objednávky a členství)

## Persistence + použité JPA techniky

Projekt používá Spring Data JPA/Hibernate s PostgreSQL (pro testy H2).

V projektu jsou použité minimálně tyto 3 techniky:

1. **Ordering**: `@OrderBy` na kolekci `Order.items`.
2. **Pojmenované dotazy**: `@NamedQuery` v entitě `User` (např. `findByUsername`, `findByEmail`).
3. **Kaskády + orphanRemoval**: např. `Order` → `OrderItem` (`cascade = ALL`, `orphanRemoval = true`) a vazby u `Member`.

## Transakce a business logika

Transakce jsou realizovány anotací `@Transactional` v service vrstvě. Příklad netriviální logiky:

- registrace návštěvy zvyšuje XP/level a může přidat coins,
- nákup produktu kontroluje coins a odečítá je z profilu,
- objednávka podporuje více položek a změny položek řeší referenční integritu díky `orphanRemoval`.

## REST rozhraní

REST API je pod `/api/*` a volá výhradně service vrstvu (transakční kód není v controllerech).

Příklady endpointů:

- `/api/auth/register` – registrace člena
- `/api/products` – CRUD produktů
- `/api/orders` – CRUD objednávek (netriviální přes více entit)
- `/api/visits/member/{id}` – registrace návštěvy
- `/api/favourites/{userId}/{productId}` – správa oblíbených

## Security

Použitá je **HTTP Basic autentizace** a **autorizace podle rolí** (`ADMIN`, `MEMBER`).

- globálně je vyžadována autentizace (kromě registrace)
- omezení přístupu je implementováno přes `@PreAuthorize` na controller metodách
- pro operace nad „vlastními“ zdroji se kontroluje `principal.id` (např. favourites/visits)

## Ověření funkcionality (Postman scénáře)

V repozitáři je připravená sada HTTP dotazů:

- `postman/GymSystem.postman_collection.json`
- `postman/GymSystem.postman_environment.json`

Scénáře zahrnují CRUD i netriviální logiku (návštěvy → level up/coins, objednávky s více položkami, favourites).

## Instalace / spuštění

1. Spusťte PostgreSQL přes Docker Compose:

   ```bash
   cd gym_system
   docker compose up -d
   ```

2. Build + test:

   ```bash
   mvn clean package
   ```

3. Spuštění:

   ```bash
   mvn spring-boot:run
   ```

Po startu se vytvoří testovací admin `admin/admin`.


## Výjimky a zpracování chyb

Aplikace používá vlastní hierarchii výjimek pro reprezentaci business chyb. Všechny doménové výjimky dědí ze společné třídy BaseException, která slouží jako základ pro jednotné zpracování chyb v REST vrstvě.

Příklad konkrétní business výjimky:

NotEnoughCoinsException – vyhozena při pokusu o zaplacení objednávky nebo nákupu produktu, pokud člen nemá dostatek coins na svém profilu.

Tyto výjimky jsou zachytávány centrálně pomocí @RestControllerAdvice, kde jsou mapovány na odpovídající HTTP status kódy. Například NotEnoughCoinsException je překládána na HTTP 409 (Conflict), protože se jedná o konflikt business pravidel, nikoliv o interní chybu serveru.

Tímto přístupem je dosaženo:

oddělení business logiky od transportní vrstvy (REST),

jednotné struktury chybových odpovědí,

korektního použití HTTP status kódů místo generického 500 Internal Server Error.

