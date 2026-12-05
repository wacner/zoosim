from datetime import datetime

from pydantic import BaseModel, EmailStr, Field


class PerfilSyncRequest(BaseModel):
    nombre: str = Field(min_length=3, max_length=120)
    email: EmailStr
    cedula: str = Field(pattern=r"^[VEJG]-?\d{5,9}$")
    telefono: str = Field(pattern=r"^\+?\d{10,15}$")
    institucion: str | None = None
    avatar_url: str | None = None
    rol: str = Field(default="DOCENTE", pattern="^(DOCENTE|ESTUDIANTE)$")


class PerfilResponse(BaseModel):
    id: int
    nombre: str
    email: str
    cedula: str
    telefono: str
    institucion: str | None = None
    rol: str

    model_config = {"from_attributes": True}


class AnimalHistorialIn(BaseModel):
    animal_id: str = Field(pattern=r"^AN-\d{3,}$")
    especie: str
    raza: str
    tratamiento_alimenticio: str
    peso_inicial: float = Field(ge=0)
    peso_final: float = Field(ge=0)
    estado_salud: str = Field(pattern="^(SANO|ENFERMO|CRITICO|MUERTO)$")
    dias_vivo: int = Field(ge=0)


class ExperimentoUploadRequest(BaseModel):
    client_id: str = Field(min_length=1, max_length=64)
    especie: str
    raza: str
    proposito_productivo: str
    sexo: str
    clase_edad: str
    hectareas: float = Field(gt=0)
    forraje_principal: str
    score_academico: float = Field(default=100.0, ge=0, le=100)
    dia_simulacion: int = Field(default=1, ge=1)
    finalizado: bool = False
    docente_id: int | None = None
    estudiante_id: int | None = None
    animales: list[AnimalHistorialIn] = Field(default_factory=list)


class ExperimentoResponse(BaseModel):
    experimento_id: int
    client_id: str
    especie: str
    raza: str
    score_academico: float
    dia_simulacion: int
    finalizado: bool
    created_at: datetime
    animales: list[AnimalHistorialIn] = Field(default_factory=list)

    model_config = {"from_attributes": True}


class UploadCsvResponse(BaseModel):
    experimento_id: int
    filas_procesadas: int
    filas_invalidas: int
    reemplazado: bool
