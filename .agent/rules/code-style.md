# Rule: Code Style & Architecture

1. **Kotlin / Android:**
   - Follow official Kotlin coding conventions enforced by `ktlint` and `detekt`.
   - Use MVVM + unidirectional data flow (`StateFlow` UI state, sealed UI events/intents).
   - Keep Composables small, stateless where possible, and hoist state to screen-level routes.
   - Use Gradle Version Catalog (`android/gradle/libs.versions.toml`) for all dependencies.

2. **Python / Backend:**
   - Enforce `ruff` (lint + format) and `mypy` (strict type hints on services, repositories, schemas, and agents).
   - Keep routers thin (`api/v1/`): validate via Pydantic v2 schemas, delegate business logic to `services/` and persistence to `repositories/`.
   - Use SQLAlchemy 2.x `Mapped` / `mapped_column` typing and async sessions cleanly.

3. **Windows CMD Compatibility:**
   - All helper scripts in `scripts/` must be `.bat` files compatible with Windows CMD.
   - Any commands shared with the user must run cleanly in Windows CMD with `conda activate casaoro`.
