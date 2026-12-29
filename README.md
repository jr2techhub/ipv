# IPV-POS

App Android **offline-first** de inventario + punto de venta + facturación para MIPYMES cubanas.
Kotlin + Jetpack Compose + Room (SQLCipher). La venta nunca depende de internet; la
sincronización con el backend (Fase 2) es oportunista vía outbox.

## Documentación

- `docs/architecture.md` — arquitectura técnica completa (stack, modelo de datos, sync, licencias).
- `docs/adr-001-decisiones-iniciales.md` — decisiones vinculantes de producto y técnica.

## Compilar

```bash
./gradlew assembleDebug        # APK debug → app/build/outputs/apk/debug/
./gradlew testDebugUnitTest    # tests unitarios del dominio
```

Requisitos: JDK 17, Android SDK (compileSdk 34), `local.properties` con `sdk.dir`.

## Estructura

- `domain/` — reglas de negocio puras (dinero en céntimos, carrito, stock, PIN, licencias). 100% testeables en JVM.
- `data/db/` — entidades Room v1 + DAOs (SQLCipher, llave en Android Keystore).
- `data/repo/` — AuthRepository, OutboxWriter (cola de sync), AuditWriter, SettingsRepository.
- `lic/` — verificación offline de licencias Ed25519.
- `ui/` — Compose: navegación de 15 pantallas, login/onboarding, tema.
- `tools/license-issuer/` — emisor de licencias (clave privada NUNCA en la app).

## Estado

Sprint 0: esquema Room v1, login con PIN + bloqueo, onboarding ADMIN, licencia FREE,
outbox/audit reales. Sprints 1–5: catálogo, POS, caja, reportes, sync (ver ADR-001 §3).

