# Gym System (EAR Semestrální projekt)

Backend aplikace (Spring Boot 3 + JPA/Hibernate + PostgreSQL) pro správu gym členství, návštěv a objednávek produktů.

## Požadavky

- Java 21
- Maven 3.9+
- Docker (volitelně, pro PostgreSQL)

## Spuštění databáze (PostgreSQL)

V kořeni modulu `gym_system` je připravený `docker-compose.yml`.

```bash
cd gym_system
docker compose up -d
```

DB poběží na `localhost:5432`:

- DB: `gym_db`
- user: `postgres`
- password: `postgres`

Konfigurace je v `gym_system/src/main/resources/application.properties`.

## Build & testy

```bash
cd gym_system
mvn clean package
```

Testy používají H2 in-memory databázi (`src/test/resources/application.properties`).

## Spuštění aplikace

```bash
cd gym_system
mvn spring-boot:run
```

Po startu se automaticky vytvoří testovací admin:

- login: `admin`
- password: `admin`

Autentizace je přes **HTTP Basic**.

## REST API + otestování (Postman)

V repozitáři je připravená Postman kolekce se scénáři:

- `postman/GymSystem.postman_collection.json`
- `postman/GymSystem.postman_environment.json`

Scénáře zahrnují CRUD a netriviální logiku (registrace člena, návštěvy + level up/coins, objednávky s více položkami, oblíbené produkty).

## Role a oprávnění

- `ADMIN`: správa uživatelů, produktů, členství, přístup k seznamům objednávek atd.
- `MEMBER`: operace nad vlastními zdroji (oblíbené produkty, návštěvy, vytváření objednávek)

Konkrétní omezení jsou implementována přes `@PreAuthorize` a Spring Security.

## Dokumentace

- SRS: `SRS GYM.pdf`
- Stručná zpráva (checkpoint 2): `PROJECT_REPORT.md`
