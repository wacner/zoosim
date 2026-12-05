import os

from dotenv import load_dotenv
from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from . import models
from .database import engine
from .routers import auth, experiments

load_dotenv()

app = FastAPI(
    title="ZooSim Backend",
    version="1.0.0-mvp",
    description=(
        "API de sincronización para ZooSim: perfiles de investigadores, "
        "experimentos de simulación e historial de animales (CSV)."
    ),
)

default_origins = "http://10.0.2.2:8000,http://localhost:8000"
origins = [
    origin.strip()
    for origin in os.getenv("CORS_ORIGINS", default_origins).split(",")
    if origin.strip()
]

app.add_middleware(
    CORSMiddleware,
    allow_origins=origins,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(auth.router)
app.include_router(experiments.router)


@app.on_event("startup")
def on_startup() -> None:
    models.Base.metadata.create_all(bind=engine)


@app.get("/health", tags=["meta"])
def health():
    return {"status": "ok", "service": "zoosim-backend", "version": "1.0.0-mvp"}
