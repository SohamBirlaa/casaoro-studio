# ADR-001: Technology Stack & Pinned Library Versions

**Status:** Accepted  
**Date:** 2026-12-03  
**Context:** CasaOro Studio requires a portfolio-grade Android native client with 2D canvas editing, real-time PBR 3D rendering, streaming AI chat, push notifications, and a type-safe async Python backend on PostgreSQL.

## Decision
We adopt **Kotlin + Jetpack Compose (Material 3)** for Android and **Python 3.11 + FastAPI + SQLAlchemy 2.x + PostgreSQL 16** for the backend, pinning the exact library versions verified via Context7 / official release docs:

### Android Stack (`android/gradle/libs.versions.toml`)
- **Compose BOM:** `androidx.compose:compose-bom:2026.09.00` (Compose UI `1.12.1`, Material 3, Foundation)
- **Activity & Lifecycle:** `androidx.activity:activity-compose:1.13.0`, `androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0`
- **Navigation & Serialization:** `androidx.navigation:navigation-compose:2.10.2`, `org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3`
- **Dependency Injection:** Hilt `2.60.1` (`com.google.dagger:hilt-android-gradle-plugin:2.60.1`)
- **Networking:** Retrofit `3.0.0` (`com.squareup.retrofit2:retrofit:3.0.0`, `converter-kotlinx-serialization:3.0.0`) + OkHttp `Authenticator` & SSE event stream reader
- **Local Persistence & Token Storage:** Room `2.8.5` (`room-runtime`, `room-ktx`, `room-compiler` via KSP), Preferences DataStore `1.3.0` (`androidx.datastore:datastore-preferences:1.3.0` encrypted with Tink AEAD / Android Keystore)
- **3D & AR:** SceneView `4.60.0` (`io.github.sceneview:sceneview:4.60.0` and `arsceneview:4.60.0`, backed by Filament `1.72.1` & ARCore `1.57.0`, Min SDK 24, Target SDK 36)
- **Motion:** `com.airbnb.android:lottie-compose:6.7.1`
- **Push Notifications:** Firebase Android BoM `35.2.0` (`com.google.firebase:firebase-messaging`)

### Backend Stack (`backend/pyproject.toml`, Conda `casaoro` Python `3.11`)
- **Web Framework:** FastAPI `0.165.1` (using `Annotated[..., Depends(...)]` and native `fastapi.sse.EventSourceResponse` / `ServerSentEvent`)
- **Validation:** Pydantic `2.14.4` (v2)
- **ORM & Driver:** SQLAlchemy `2.1.9` (`create_async_engine`, `async_sessionmaker`, `Mapped`, `mapped_column`) with `asyncpg`
- **Migrations:** Alembic `1.20.1` (`alembic init -t async`, `async_engine_from_config`)
- **LLM Client:** Groq Python SDK `groq==1.7.0` (`AsyncGroq`)

## Consequences
- **Positive:** End-to-end static typing (Kotlin + Pydantic v2 + SQLAlchemy 2.x `Mapped` + `mypy`), single-language Android rendering without Unity/WebView overhead, and native FastAPI SSE streaming without third-party SSE wrappers.
- **Negative:** SceneView 4.60.0 brings Filament native `.so` binaries; R8 shrinking and ABI filtering (`arm64-v8a` / `armeabi-v7a`) will be verified in Phase 13 to keep release APK size lean.
