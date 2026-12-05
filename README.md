# ZooSim

Simulador educativo de producción animal para Android. Combina la gestión gamificada
de una finca (estilo gestión por celdas con semáforos de bienestar) con un motor de
simulación biológica riguroso: hambre, sed, enfermedades, tratamientos, curvas de
peso por especie y un score académico que penaliza animales enfermos o muertos.

## Alcance del MVP

- **App Android nativa** (Kotlin + Jetpack Compose, Material 3, Clean Architecture + MVVM).
- **Motor de simulación puro** (Kotlin, sin dependencias de Android, 100% testeable).
- **Backend de sincronización** (FastAPI + PostgreSQL) con 3 endpoints.
- **Offline-first**: Room como única fuente de verdad durante la simulación; el backend
  recibe los datasets exportados al finalizar.

## Stack y requisitos

| Componente | Versión |
|------------|---------|
| Kotlin | 1.9.24 |
| AGP | 8.4.2 |
| Jetpack Compose (BOM) | 2024.05.00 |
| Hilt | 2.51.1 |
| Room | 2.6.1 |
| WorkManager | 2.9.0 |
| minSdk / targetSdk | 29 / 34 |
| Backend | Python 3.12, FastAPI 0.111, SQLAlchemy 2.0, PostgreSQL |

## Arquitectura

```
app/src/main/java/com/wacner/zoosim/
├── domain/            # Modelos, motor de simulación, casos de uso, puertos de repositorio
│   ├── engine/        # SimulationEngine (reglas puras de la TRD 4.2)
│   ├── model/         # Species, Animal, Area, Experiment, Catalog, HealthState...
│   ├── usecase/       # StartExperiment, RunSimulationTick, ApplyTreatment, ExportDataset...
│   └── util/          # Validators (correo, contraseña, cédula, teléfono, nombre)
├── data/              # Room (9 entidades), mappers, implementaciones de repositorio
│   └── seed/          # CatalogSeed: 30 fármacos, 30 enfermedades, 13 alimentos
├── worker/            # SimulationTickWorker (1 hora real = 1 día simulado) + notificaciones
├── di/                # Hilt: DatabaseModule, RepositoryModule
└── presentation/      # Compose: splash, auth, wizard, farm, área, animal, tratamiento, métricas
```

Flujo de navegación: Splash (2 s) → Perfil (validación en tiempo real) → Asistente de
3 pasos (especie → raza/objetivo → hectáreas) → Finca (retícula de áreas con semáforos)
→ Detalle de área → Ficha del animal (gráfica de peso) → Tratamiento (4 pestañas)
→ Métricas + exportación CSV/JSON (SAF, sin permisos de almacenamiento peligrosos).

## Reglas del motor (TRD 4.2)

| Regla | Valor |
|-------|-------|
| Incremento de hambre / sed por día | +5 / +8 |
| Estado CRÍTICO | sed ≥ 90 o hambre ≥ 95 |
| Muerte | sed saturada a 100, o 2 días en crítico sin atención |
| ENFERMO → CRÍTICO | más de 2 días sin tratamiento |
| Catabolismo | −1,5 % del peso por día (enfermo o crítico) |
| Score académico | 100 − 0,5 × enfermos − 1,0 × muertos |
| Riesgo de enfermedad | base + densidad (máx 0,15) + higiene (máx 0,10), tope 0,9 |
| Ganancia de peso | ganancia mensual por especie ÷ 30 × factor de forraje |

El factor de forraje depende de la proteína efectiva del alimento
(`proteína_bruta × materia_seca / 100`) y está acotado entre 0,6 y 1,3. Los tratamientos
reducen hambre (energético −45, proteico −40), sed (agua −60, electrolitos −75) y curan
o previenen enfermedades; los fármacos preventivos protegen al animal durante 30 días
y lo excluyen de las tiradas de enfermedad.

## Decisiones de diseño

- **Retícula dinámica**: `número de áreas = máx(2, techo(hectáreas / 5))`. Las especies de
  confinamiento (cerdos, aves) reciben galpones; el resto, potreros. La capacidad por
  área combina el reparto de los 100 animales con la carga animal por hectárea de la
  especie. Esto evita retículas fijas que desperdiciarían celdas en fincas pequeñas.
- **Catálogo clínico sembrado desde los archivos del proyecto**: 30 fármacos (IDs 101–130),
  30 enfermedades (IDs 201–230) por especie, y 13 alimentos con proteína bruta, energía
  (Mcal/kg) y materia seca. El pasto fresco usa MS = 20 % para respetar la regla de
  "base materia seca".
- **Exportación CSV** con la cabecera oficial
  `ANIMAL_ID,ESPECIE,RAZA,TRATAMIENTO_ALIMENTICIO,PESO_INICIAL,PESO_FINAL,ESTADO_SALUD,DIAS_VIVO`,
  formato numérico fijo (punto decimal) para que el backend lo parsee sin ambigüedad regional.
- **Trabajo en segundo plano**: WorkManager periódico configurable (por defecto 60 min =
  1 día simulado) más un tick manual "Avanzar día"; las notificaciones informan
  enfermos y muertos nuevos del tick.

## Cómo compilar la app

Abra la carpeta raíz en Android Studio (Iguana/Jellyfish o posterior, JDK 17) y deje
que sincronice; Android Studio genera el wrapper de Gradle en el primer sync. Desde
terminal, tras tener el wrapper o un Gradle 8.6+ instalado:

```bash
gradle wrapper            # solo si aún no existe gradlew
./gradlew :app:assembleDebug

# Pruebas unitarias del dominio (JUnit 5)
./gradlew :app:testDebugUnitTest
```

No se requiere ninguna clave de API ni servicio externo para compilar; la app funciona
completamente offline.

## Backend de sincronización

Detalles completos en [backend/README.md](backend/README.md). Resumen:

| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/api/v1/auth/sync-profile` | Upsert del perfil del investigador (validación de cédula y teléfono). |
| POST | `/api/v1/experiments/upload` | Alta de experimento con historial; idempotente por `client_id`. |
| POST | `/api/v1/experiments/{id}/upload-csv` | Carga del CSV exportado por la app; valida cabecera y estados, reemplaza el historial previo. |

```bash
cd backend
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000   # docs en /docs
```

## Pruebas

- `SimulationEngineTest`: incrementos, umbrales, progresión SANO→ENFERMO→CRÍTICO→MUERTO,
  score, factores de forraje/densidad/higiene y tope de riesgo.
- `ValidatorsTest`: formularios con mensajes en español.
- `StartExperimentUseCaseTest`: 100 animales, retícula dinámica, galpones/potreros,
  pesos iniciales ±10 % e historial de pesos.
- `ExportDatasetUseCaseTest`: cabecera CSV oficial, contenido por fila y JSON.
- Backend verificado con la suite de TestClient (health, perfil, upload idempotente, CSV).

## Licencia

Ver [LICENSE](LICENSE).
