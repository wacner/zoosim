# ZooSim Backend (FastAPI + PostgreSQL)

API de sincronización para el MVP de ZooSim. Expone los 3 endpoints definidos en el
Esquema del Backend: sincronización de perfil, carga de experimentos (idempotente) y
carga del dataset CSV por experimento.

## Estructura

```
backend/
├── app/
│   ├── main.py               # App FastAPI, CORS, healthcheck
│   ├── database.py           # Engine SQLAlchemy + sesión (DATABASE_URL)
│   ├── models.py             # DOCENTE, ESTUDIANTE, EXPERIMENTO, HISTORIAL_ANIMAL
│   ├── schemas.py            # Esquemas Pydantic de entrada/salida
│   └── routers/
│       ├── auth.py           # POST /api/v1/auth/sync-profile
│       └── experiments.py    # POST /api/v1/experiments/upload
│                             # POST /api/v1/experiments/{id}/upload-csv
├── requirements.txt
└── .env.example
```

## Endpoints

| Método | Ruta | Descripción |
|--------|------|-------------|
| POST | `/api/v1/auth/sync-profile` | Crea o actualiza el perfil del investigador (upsert por correo). Valida cédula `V/E/J/G-12345678` y teléfono de 10 a 15 dígitos. |
| POST | `/api/v1/experiments/upload` | Registra un experimento con su historial de animales. **Idempotente**: si `client_id` ya existe devuelve el registro existente (200) sin duplicar. |
| POST | `/api/v1/experiments/{id}/upload-csv` | Recibe el CSV exportado por la app (`multipart/form-data`, campo `file`). Valida la cabecera oficial `ANIMAL_ID,ESPECIE,RAZA,TRATAMIENTO_ALIMENTICIO,PESO_INICIAL,PESO_FINAL,ESTADO_SALUD,DIAS_VIVO`, descarta filas inválidas y reemplaza el historial previo. |
| GET | `/health` | Verificación de servicio. |

## Configuración

1. Copia `.env.example` a `.env` y ajusta `DATABASE_URL` (PostgreSQL) y `CORS_ORIGINS`
   (para el emulador Android, `http://10.0.2.2:8000` apunta al host local).
2. Instala dependencias y arranca:

```bash
cd backend
python -m venv .venv && source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload --port 8000
```

La documentación interactiva queda en `http://localhost:8000/docs`.

## Notas

- Las tablas se crean automáticamente al arrancar (`Base.metadata.create_all`).
- Para pruebas locales rápidas se puede apuntar `DATABASE_URL` a SQLite
  (`sqlite:///./zoosim.db`); producción espera PostgreSQL.
- El estado de salud acepta los valores `SANO`, `ENFERMO`, `CRITICO` y `MUERTO`,
  idénticos a las etiquetas que exporta la app Android.
