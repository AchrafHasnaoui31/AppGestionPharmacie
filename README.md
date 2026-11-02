# Gestion Pharmacie

> JavaFX desktop application for managing pharmacy inventory, medicines, medical devices, loyal customers, purchases, credit usage, expiry monitoring, and business rules backed by SQLite.

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://www.java.com/)
[![JavaFX](https://img.shields.io/badge/JavaFX-21-2F74C0?style=flat-square)](https://openjfx.io/)
[![SQLite](https://img.shields.io/badge/SQLite-JDBC-003B57?style=flat-square&logo=sqlite&logoColor=white)](https://www.sqlite.org/)
[![Architecture](https://img.shields.io/badge/architecture-layered-7C3AED?style=flat-square)](#architecture)
[![Status](https://img.shields.io/badge/status-educational%20desktop%20app-F59E0B?style=flat-square)](#current-state)

## Table of contents

- [Project overview](#project-overview)
- [Business problem](#business-problem)
- [Objectives](#objectives)
- [Current state](#current-state)
- [Features](#features)
- [Architecture](#architecture)
- [Domain model](#domain-model)
- [Business rules](#business-rules)
- [Database design](#database-design)
- [Repository structure](#repository-structure)
- [Technology stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Configuration](#configuration)
- [Run the application](#run-the-application)
- [Command-line launch](#command-line-launch)
- [Validation and testing](#validation-and-testing)
- [Data and safety](#data-and-safety)
- [Known limitations](#known-limitations)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [License](#license)

## Project overview

`Gestion Pharmacie` is a JavaFX desktop application that models the operational workflow of a small pharmacy. It combines a graphical interface, a SQLite database, JDBC repositories, service-layer rules, and reusable domain classes.

The project covers more than basic CRUD:

- Medicines are specialized into chemical and homeopathic products.
- Medical devices are handled as another sellable product family.
- Loyal customers have credit balances and loyalty points.
- Purchases support regular payment, credit, and payment facilities.
- Medicines approaching expiry can be identified and displayed with a 30% discount.
- Stream-based search, filtering, sorting, and statistics are implemented as explicit services.
- Database initialization is performed when the JavaFX application starts.

The repository is both a functional desktop prototype and an object-oriented programming/database case study.

## Business problem

A pharmacy needs to maintain reliable product and customer information while applying operational rules at the point of sale. A simple list of products does not answer questions such as:

- Which medicine matches a name, category, or prefix?
- Which products will expire soon?
- Which items should receive a temporary discount?
- Can a loyal customer use available credit?
- How should installment payments be calculated?
- How are customer purchases and loyalty points represented?
- How can persistence be kept separate from JavaFX event handlers?

This project addresses those concerns through a layered desktop workflow with explicit domain types, repositories, services, validation, and SQL views.

## Objectives

### Functional objectives

- Manage medicines and medical devices.
- Distinguish chemical and homeopathic medicines.
- Manage loyal customers and their credit.
- Search and filter inventory.
- Process cash/card purchases, credit purchases, and installment-style payments.
- Track loyalty points.
- Detect medicines expiring within a configurable period.
- Apply a 30% expiry-related discount in the service workflow.
- Display validation and database errors through JavaFX alerts.

### Engineering objectives

- Separate UI controllers from persistence code.
- Use repositories for JDBC operations.
- Centralize business rules in services.
- Demonstrate Java Streams for search and reporting.
- Initialize a local SQLite schema reproducibly.
- Use Java modules and FXML-based views.
- Keep the code extensible for future stock, supplier, and reporting features.

## Current state

**Status: educational desktop application and portfolio project.**

The repository contains a working JavaFX-oriented implementation, compiled artifacts, SQLite configuration, schema/data scripts, FXML views, and a documented migration from an earlier SQL setup to SQLite.

| Area | State | Current implementation |
|---|---:|---|
| JavaFX desktop shell | ✅ Implemented | `MainApp` loads the welcome screen and maximizes the primary stage |
| Medicine management | ✅ Implemented | Add chemical/homeopathic medicines, delete, list, search, expiry view |
| Loyal customers | ✅ Implemented | Add, search, list, delete, credit update, loyalty points |
| Purchase workflow | ✅ Implemented | Cash/card, credit, and payment-facility flows |
| Medical devices | ✅ Implemented | JDBC repository and service operations |
| SQLite persistence | ✅ Implemented | JDBC connection manager and schema initialization |
| Stream search | ✅ Implemented | Multi-criteria filtering, sorting, expiry filtering, and statistics |
| Validation/errors | ✅ Implemented | Custom exceptions and JavaFX alert dialogs |
| Automated tests | 🟡 Limited | Repository documentation claims migration verification; dedicated test suite is not included |
| Dependency management | ❌ Basic | SQLite JDBC is checked into `lib/`; Maven/Gradle is not configured |
| Production readiness | ❌ Not claimed | No authentication, audit trail, backup automation, or regulated-data controls |

The project should be evaluated as a local educational application, not as a production pharmacy information system.

## Features

### Inventory management

- Add chemical medicines with chemical constituent and minimum age.
- Add homeopathic medicines with source plant information.
- List all medicines.
- Delete medicines by serial number.
- Search by full or partial name.
- Search by first letters.
- Filter by category.
- Filter by type.
- Sort by name or price.
- Calculate inventory statistics such as count, minimum price, maximum price, and average price.

### Expiry management

- Find products expiring within a selected number of days.
- Display medicines expiring within one month.
- Calculate a 30% discounted price for eligible medicines.
- Display expiry-related results in the JavaFX interface.
- Provide an SQL view named `medicaments_expirant`.

The expiry workflow is an operational pricing feature, not a medical safety certification. A real pharmacy system would also need explicit quarantine, recall, disposal, and regulatory procedures.

### Loyal customer management

- Add loyal customers identified by CIN.
- List all customers.
- Search by name, first letters, or first name.
- Update credit.
- Add or consume credit.
- Add loyalty points.
- Query customers above a credit threshold.
- Query customers above a loyalty-points threshold.
- Provide an SQL purchase-history view.

### Purchases

The service layer supports:

- Regular cash/card purchases.
- Credit purchases with balance validation.
- Installment-style payment calculation.
- Stock removal after a purchase.
- Loyalty points based on purchase amount.
- Discounted prices for near-expiry medicines.

### JavaFX interface

The FXML views provide:

- Welcome screen.
- Medicine management.
- Client management.
- New purchase workflow.
- Near-expiry medicines screen.
- Search controls.
- Tables for inventory and customers.
- User-facing information, warning, and error alerts.

## Architecture

```mermaid
flowchart TD
    UI[JavaFX FXML views] --> Controllers[JavaFX controllers]
    Controllers --> Services[Pharmacy services]
    Services --> Repositories[JDBC repositories]
    Repositories --> DB[(SQLite database)]
    Main[MainApp] --> Init[Schema initialization]
    Init --> DB
    Services --> Streams[Stream search and statistics]
    Controllers --> Alerts[Validation and error alerts]
```

### Layer responsibilities

| Layer | Responsibility |
|---|---|
| `view` | FXML layouts and stylesheet |
| `controller` | Event handlers, UI state, table updates, and navigation |
| `service` | Purchase rules, search workflows, expiry rules, discounts, and orchestration |
| `repository` | JDBC CRUD, queries, prepared updates, and row mapping |
| `model` | Persistence-oriented domain objects |
| Root `Pharmacie` classes | Earlier/pedagogical object-oriented domain model and in-memory operations |
| `database` | SQLite connection lifecycle and database initialization |
| `util` | Custom exceptions and validation support |

### Application startup

At startup, `MainApp`:

1. Creates or retrieves the singleton `DBConnection`.
2. Enables SQLite foreign keys.
3. Reads `database/schema.sql`.
4. Executes schema statements that are not intentionally skipped.
5. Loads `Accueil.fxml`.
6. Applies `styles.css`.
7. Shows the maximized JavaFX stage.

## Domain model

### Persistence-oriented model

The current JDBC implementation uses classes under `src/Pharmacie/model/`:

| Model | Responsibility |
|---|---|
| `Medicament` | Base medicine fields and shared inventory behavior |
| `MedicamentChimique` | Chemical constituent and minimum age |
| `MedicamentHomeopathique` | Plant/source metadata |
| `AppareilMedical` | Medical-device inventory item |
| `ClientFidele` | CIN, identity, credit, and loyalty points |
| `Vendable` | Shared contract for installment calculation |

### Pedagogical domain model

The repository also contains root-package classes under `src/Pharmacie/`, including:

- `Medicament`.
- `MedicamentChimique`.
- `MedicamentHomeopathique`.
- `AppareilMedical`.
- `ClientFidele`.
- `Etagere`.
- `Pharmaciee`.
- `Vendable`.

These classes demonstrate inheritance, polymorphism, collections, in-memory inventory operations, sorting, and customer purchase calculations. The repository/model packages are used by the JDBC-backed JavaFX workflow, while the root classes preserve the earlier object-oriented exercise model.

## Business rules

### Product specialization

Medicines use inheritance to represent different product types:

```text
Medicament
├── MedicamentChimique
└── MedicamentHomeopathique
```

Both implement `Vendable` through the medicine hierarchy and can participate in pricing and installment calculations.

### Credit purchases

The service checks that:

1. The customer exists.
2. The customer's credit is sufficient.
3. The credit is consumed.
4. Loyalty points are added.
5. The purchased medicine is removed from stock.

Insufficient credit raises the custom `Errorcredit` exception.

### Payment facilities

For a sellable item:

```text
installment amount = vendable.getTranche() / number of installments
```

The current service consumes the first calculated installment from customer credit when a matching customer exists. A production workflow would need a persistent installment schedule, due dates, payment status, and transaction history.

### Loyalty pricing

The earlier in-memory `Pharmaciee` model includes a loyalty calculation that can apply a reduced price after a customer reaches a purchase threshold. The JDBC service currently focuses on credit consumption and points, while the main expiry-discount path applies a 30% reduction to eligible medicines.

### Expiry discount

The service identifies medicines expiring within 30 days and calculates:

```text
discounted price = original price × 0.70
```

The implementation copies the medicine before applying the discount in the main service path, avoiding mutation of the original inventory object for that display operation.

### Shelf capacity

The root `Etagere` class models a shelf with:

- Maximum capacity.
- Current item count.
- Array and list representations.
- Add, search, retrieve, and remove operations.

The SQLite schema stores shelves in `etageres` and links medicines through `id_etagere`. Full stock-capacity enforcement should be strengthened before production use.

## Database design

The SQLite schema is located at:

```text
database/schema.sql
```

### Main tables

| Table | Purpose |
|---|---|
| `clients_fideles` | Loyal customer identity, credit, points, and registration date |
| `etageres` | Shelf capacity and medicine count |
| `medicaments` | Shared medicine inventory fields |
| `medicaments_chimiques` | Chemical medicine-specific attributes |
| `medicaments_homeopathiques` | Homeopathic medicine-specific attributes |
| `appareils_medical` | Medical-device inventory |
| `achats` | Purchase records and payment information |
| `promotions` | Promotion types, dates, values, and active state |

### Relationships

```text
etageres 1 ──── * medicaments
medicaments 1 ──── 1 medicaments_chimiques
medicaments 1 ──── 1 medicaments_homeopathiques
clients_fideles 1 ──── * achats
```

### Indexes

The schema indexes common inventory searches:

- Medicine name.
- Medicine type.
- Medicine category.
- Expiration date.
- Medical-device name.
- Medical-device brand.

### SQL views

#### `medicaments_expirant`

Returns medicines expiring between the current date and one month from now, including a calculated 30% discount price.

#### `historique_achats`

Joins loyal customers with purchase records to expose customer purchase history.

### Database initialization

The application uses:

```properties
db.url=jdbc:sqlite:pharmacie.db
db.driver=org.sqlite.JDBC
```

The database file is created in the working directory when the SQLite connection is opened. The schema contains sample data intended for demonstration and local testing.

## Repository structure

```text
GestionPharmacie/
├── src/
│   ├── MainApp.java
│   ├── module-info.java
│   └── Pharmacie/
│       ├── controller/       # JavaFX event handlers and navigation
│       ├── database/         # SQLite connection manager
│       ├── model/            # JDBC-facing domain objects
│       ├── repository/       # JDBC queries and persistence
│       ├── service/          # Pharmacy workflows and Stream operations
│       ├── util/             # Custom exceptions
│       └── view/             # FXML screens and CSS
├── database/
│   └── schema.sql            # SQLite schema, seed data, and views
├── lib/
│   └── sqlite-jdbc.jar       # Checked-in SQLite JDBC driver
├── bin/                      # Existing compiled artifacts
├── config.properties         # Local database configuration
├── TODO.md                   # Functional project checklist
├── TODO_SQLite_Migration.md  # SQLite migration record
└── README.md
```

The repository also contains teaching documents in `les tp class/` and compiled/generated files under `bin/`. A future cleanup should separate source, build output, and learning artifacts more clearly.

## Technology stack

### Desktop application

- Java 21 target/runtime.
- JavaFX 21.
- FXML for view composition.
- CSS for application styling.
- Java module system through `module-info.java`.

### Persistence

- SQLite.
- JDBC.
- SQLite JDBC driver.
- Prepared statements in repositories.
- Foreign keys enabled through `PRAGMA foreign_keys = ON`.

### Java concepts demonstrated

- Object-oriented inheritance and polymorphism.
- Interfaces through `Vendable`.
- Collections and maps.
- Java Streams.
- Records for statistics.
- Repository and service patterns.
- Singleton database connection manager.
- Checked and custom exceptions.
- Modular Java application structure.

## Prerequisites

- JDK 21 or compatible Java runtime.
- JavaFX SDK 21.
- JavaFX modules:
  - `javafx.controls`.
  - `javafx.fxml`.
  - `javafx.web`.
- SQLite JDBC driver.
- Eclipse or another IDE with JavaFX module-path support, or a configured command-line launch.

The repository currently includes `lib/sqlite-jdbc.jar`. For maintainability, a future version should use Maven or Gradle to manage JavaFX and SQLite dependencies.

## Configuration

The application reads `config.properties` from the working directory:

```properties
db.url=jdbc:sqlite:pharmacie.db
db.driver=org.sqlite.JDBC
db.pool.size=10
db.timeout=30000
```

The current `DBConnection` uses the SQLite URL and driver. The pool and timeout values are documented configuration fields, but the implementation currently manages a singleton JDBC connection rather than a full connection pool.

### Local database reset

To reset the local demonstration database:

1. Close the application.
2. Delete the generated `pharmacie.db` file.
3. Start the application again.

The schema initialization will recreate the database objects and sample data.

Do not delete a database containing real operational data without an approved backup and recovery process.

## Run the application

### Eclipse

1. Import the project as an existing Java project.
2. Configure JDK 21.
3. Configure the JavaFX SDK on the module path.
4. Ensure `lib/sqlite-jdbc.jar` is available to the module path/classpath.
5. Set the working directory to the repository root so `config.properties` and `database/schema.sql` resolve correctly.
6. Run `src/MainApp.java`.

The application opens the welcome screen and initializes `pharmacie.db` in the working directory.

### Expected screens

- Welcome dashboard.
- Medicine management.
- Loyal-customer management.
- New sale/purchase.
- Expiring medicines with discount.

### Important working-directory note

The application loads:

```text
config.properties
database/schema.sql
```

using relative paths. Running from a different working directory can cause configuration or schema-loading failures. Configure the IDE launch directory explicitly.

## Command-line launch

The exact JavaFX SDK path depends on the local machine. A representative modular launch is:

```bash
mkdir -p out

javac \
  --module-path /path/to/javafx-sdk-21/lib \
  --add-modules javafx.controls,javafx.fxml,javafx.web \
  -cp lib/sqlite-jdbc.jar \
  -d out \
  $(find src -name '*.java')

java \
  --module-path /path/to/javafx-sdk-21/lib \
  --add-modules javafx.controls,javafx.fxml,javafx.web \
  --class-path out:lib/sqlite-jdbc.jar \
  Pharmacie.controller.MainApp
```

On Windows, replace `:` in the classpath with `;` and use the Windows JavaFX path format.

The repository's `module-info.java` defines the module as `GestionPharmacie`; a fully modular build may require placing the SQLite driver on the module path or adjusting the build configuration. IDE configuration is currently the most reliable launch path.

## Validation and testing

### Existing validation artifacts

- `TODO.md` records completion of the database and GUI requirements.
- `TODO_SQLite_Migration.md` records the migration from an earlier setup to SQLite.
- `database/schema.sql` contains sample data and SQL views.
- Repository and service classes expose testable operations.
- Custom validation and credit exceptions are handled by controllers.

### Manual smoke test

After launch:

1. Open medicine management.
2. Add a chemical medicine.
3. Add a homeopathic medicine.
4. Search by name, prefix, and category.
5. Open the expiring-medicine view.
6. Add a loyal customer.
7. Verify the customer.
8. Perform a regular purchase.
9. Perform a credit purchase with sufficient credit.
10. Attempt a credit purchase with insufficient credit and verify `Errorcredit`.
11. Test payment facilities.
12. Review the generated SQLite database and purchase records.

### Recommended automated tests

The repository does not currently contain a dedicated JUnit test suite. Recommended additions include:

- Repository CRUD tests against a temporary SQLite database.
- Service tests for credit success and failure.
- Tests for installment calculations and invalid installment counts.
- Expiry-boundary tests at exactly 30 days.
- Stream search tests with null, empty, mixed-case, and missing criteria.
- Foreign-key and cascade behavior tests.
- JavaFX controller tests using a headless test strategy.
- Schema initialization tests from a clean database file.

## Data and safety

This application handles pharmacy-like customer, product, credit, and purchase concepts. It is not a certified pharmacy information system.

Do not use it with real patient or commercial data without:

- Access control and user authentication.
- Role separation.
- Encryption at rest and in transit.
- Audit logs.
- Backup and restore procedures.
- Data retention and deletion policies.
- Input validation and transaction integrity.
- Regulatory and legal review.

The sample data in `schema.sql` is demonstration data. Replace it before any non-demo usage.

## Known limitations

- No application authentication or authorization is implemented.
- Customer CIN and purchase data are stored without a user-access policy.
- No audit history exists for inventory, customer, or purchase mutations.
- SQLite is suitable for local/single-user workflows but is not automatically suitable for concurrent pharmacy operations.
- The database file is local and has no built-in backup or replication workflow.
- The schema includes sample data with historical expiration dates and should be treated as demo data.
- The schema is initialized by executing SQL at application startup rather than through versioned migrations.
- `DBConnection` is a singleton connection manager, not a real connection pool despite pool settings in configuration.
- Payment facilities do not persist a complete installment schedule.
- Purchase operations should be wrapped in explicit database transactions to guarantee stock, credit, and points consistency.
- Stock quantities are modeled in the schema, but purchase logic currently removes a medicine record by serial number rather than decrementing a quantity field.
- Promotions are represented in the schema but are not yet exposed as a complete UI workflow.
- Shelf capacity is modeled but requires stronger database and service enforcement.
- No supplier, purchase-order, returns, recall, or batch-lot management is included.
- No dedicated automated tests are currently committed.
- JavaFX and SQLite dependencies are managed manually through an included JAR rather than a build tool.
- Compiled artifacts are committed under `bin/`, which can cause source/build drift.
- Relative file paths make the launch working directory significant.
- The application has no documented accessibility, localization, or performance baseline.

## Roadmap

### Reliability and data integrity

- Add Maven or Gradle dependency management.
- Add JUnit and TestFX test suites.
- Add transaction boundaries around purchase workflows.
- Decrement stock quantities instead of deleting product rows.
- Add unique constraints and stronger validation for business identifiers.
- Add database migrations and schema versioning.
- Add backup and restore commands.

### Pharmacy operations

- Add suppliers and procurement.
- Add batches, lots, serials, and traceability.
- Add purchase history screens and reporting.
- Add returns, cancellations, refunds, and stock adjustments.
- Add prescription and controlled-product workflows where legally appropriate.
- Add recall and quarantine management.
- Add promotion management linked to the `promotions` table.

### Security and governance

- Add authenticated users and role-based permissions.
- Restrict access to customer and purchase data.
- Add immutable audit events.
- Encrypt sensitive local data where appropriate.
- Add secure secret/configuration handling.
- Add session, logout, and account lifecycle management.

### UX and accessibility

- Add accessible keyboard navigation and labels.
- Add clearer validation messages and input constraints.
- Add localization for French, Arabic, and English.
- Add responsive layouts for different screen sizes.
- Add import/export workflows with validation and error reports.

### Deployment and operations

- Package the application reproducibly.
- Add a database migration command.
- Add signed release artifacts.
- Add structured logs and diagnostics.
- Add documented backup retention and recovery testing.
- Add CI for compile, unit tests, static analysis, and packaging.

## Contributing

1. Keep changes focused on a domain rule, screen, repository, service, or documentation concern.
2. Do not commit real customer information, credentials, pharmacy data, or private documents.
3. Preserve the separation between JavaFX controllers, services, repositories, and database code.
4. Add tests for credit, expiry, stock, purchase, and validation changes.
5. Update `schema.sql` and this README when the data model changes.
6. Keep sample data synthetic and clearly marked.
7. Run the application from the repository root or document any required working-directory changes.
8. Prefer Maven or Gradle changes over adding more manually managed binary dependencies.

## License

No open-source license is currently specified. Until a license file is added, treat the source code, FXML, styles, SQL schema, documentation, and original assets as all rights reserved by the author. JavaFX, SQLite, and third-party libraries remain subject to their own licenses and terms.
