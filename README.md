# Gestion Pharmacie

JavaFX desktop application for managing pharmacy products, loyal customers, medical devices, and purchases through a SQLite-backed workflow.

## Business problem

A pharmacy needs more than a product list: it must maintain stock information, distinguish product types, find items quickly, identify products approaching expiry, and prevent invalid credit purchases. This project models those rules in a layered desktop application.

## Features

- CRUD workflows for medicines, customers, and medical devices.
- SQLite persistence through JDBC.
- JavaFX screens and FXML views.
- Repository layer for database access.
- Service layer for purchase and business rules.
- Stream-based search and filtering.
- Expiry-related price handling and credit validation.
- Explicit validation and user-facing error alerts.

## Architecture

`JavaFX controllers -> services -> repositories -> SQLite`

The code is organized into `model`, `repository`, `service`, `controller`, `view`, and database utility areas. SQL schema and sample data live under `database/`.

## Run locally

Requirements: JDK 21+, JavaFX 21, and the SQLite JDBC driver included in `lib/`.

Open the project in Eclipse with JavaFX configured on the module path, then run `MainApp.java`. The SQLite database is created from the project configuration.

## Problems solved

- Keeps persistence details out of JavaFX controllers.
- Encodes pharmacy-specific purchase rules instead of treating every sale as generic CRUD.
- Makes search and validation explicit and testable.
- Provides a usable workflow for a small pharmacy context.

## Roadmap

- Add automated service and repository tests.
- Replace checked-in binary dependencies with Maven or Gradle.
- Add stock movements, supplier management, and purchase history.
- Add database migrations and safer configuration handling.
- Improve accessibility, reporting, and backup/restore workflows.

## Status

Educational desktop application and portfolio project. It should be hardened before use with real patient or commercial data.