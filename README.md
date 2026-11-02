# Gestion Pharmacie

> JavaFX desktop application for managing medicines, loyal customers, medical devices, inventory searches, and purchases through a SQLite-backed workflow.

## Business problem

A pharmacy needs more than a product list. Staff must distinguish product types, find items quickly, identify products approaching expiry, manage customers, and prevent invalid credit purchases. This project models those rules in a layered desktop application.

## Features

- CRUD workflows for medicines, customers, and medical devices.
- SQLite persistence through JDBC.
- JavaFX screens and FXML views.
- Repository layer for data access.
- Service layer for purchase and domain rules.
- Stream-based search and filtering.
- Expiry-related price handling.
- Credit validation and explicit error alerts.

## Architecture

```text
JavaFX views/controllers -> services -> repositories -> SQLite
          │                    │
          └-> validation        └-> pharmacy business rules
```

The code separates `model`, `controller`, `service`, `repository`, `view`, database, and utility concerns. SQL schema and sample data are under `database/`.

## Repository structure

```text
src/
├── MainApp.java
└── Pharmacie/
    ├── model/
    ├── controller/
    ├── service/
    ├── repository/
    ├── database/
    ├── view/
    └── util/
database/schema.sql
lib/sqlite-jdbc.jar
```

## Run locally

Requirements: JDK 21+, JavaFX 21, Eclipse or another JavaFX-capable IDE, and the SQLite JDBC driver in `lib/`.

Import the project, configure JavaFX on the module path, verify the SQLite driver is available, and run `MainApp.java`. The database is created from the project configuration.

## Problems solved

- Keeps database code out of JavaFX controllers.
- Encodes pharmacy-specific purchase rules rather than generic CRUD only.
- Makes search and validation explicit and reusable.
- Provides a practical desktop workflow for a small pharmacy context.

## Roadmap

- Add automated service and repository tests.
- Replace checked-in binary dependencies with Maven or Gradle.
- Add stock movements, suppliers, purchase history, and reporting.
- Add database migrations and safer configuration management.
- Improve accessibility, backup/restore, and audit history.

## Data and safety

This is an educational application. Do not use it with real patient or commercial data without appropriate access control, backups, auditability, privacy safeguards, and domain validation.

## Status

Educational desktop application and portfolio project.

## License

No open-source license is currently specified.