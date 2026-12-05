from datetime import datetime

from sqlalchemy import Boolean, DateTime, Float, ForeignKey, Integer, String, UniqueConstraint
from sqlalchemy.orm import Mapped, mapped_column, relationship

from .database import Base


class DOCENTE(Base):
    __tablename__ = "docente"

    docente_id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True)
    nombre: Mapped[str] = mapped_column(String(120), nullable=False)
    email: Mapped[str] = mapped_column(String(120), nullable=False, unique=True)
    cedula: Mapped[str] = mapped_column(String(20), nullable=False, unique=True)
    telefono: Mapped[str] = mapped_column(String(20), nullable=False)
    institucion: Mapped[str | None] = mapped_column(String(160))
    avatar_url: Mapped[str | None] = mapped_column(String(255))
    created_at: Mapped[datetime] = mapped_column(DateTime, default=datetime.utcnow)

    experimentos: Mapped[list["EXPERIMENTO"]] = relationship(back_populates="docente")


class ESTUDIANTE(Base):
    __tablename__ = "estudiante"

    estudiante_id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True)
    docente_id: Mapped[int | None] = mapped_column(ForeignKey("docente.docente_id"))
    nombre: Mapped[str] = mapped_column(String(120), nullable=False)
    email: Mapped[str] = mapped_column(String(120), nullable=False, unique=True)
    cedula: Mapped[str] = mapped_column(String(20), nullable=False, unique=True)
    telefono: Mapped[str] = mapped_column(String(20), nullable=False)
    created_at: Mapped[datetime] = mapped_column(DateTime, default=datetime.utcnow)

    experimentos: Mapped[list["EXPERIMENTO"]] = relationship(back_populates="estudiante")


class EXPERIMENTO(Base):
    __tablename__ = "experimento"

    experimento_id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True)
    client_id: Mapped[str] = mapped_column(String(64), nullable=False, unique=True)
    docente_id: Mapped[int | None] = mapped_column(ForeignKey("docente.docente_id"))
    estudiante_id: Mapped[int | None] = mapped_column(ForeignKey("estudiante.estudiante_id"))
    especie: Mapped[str] = mapped_column(String(40), nullable=False)
    raza: Mapped[str] = mapped_column(String(80), nullable=False)
    proposito_productivo: Mapped[str] = mapped_column(String(40), nullable=False)
    sexo: Mapped[str] = mapped_column(String(20), nullable=False)
    clase_edad: Mapped[str] = mapped_column(String(40), nullable=False)
    hectareas: Mapped[float] = mapped_column(Float, nullable=False)
    forraje_principal: Mapped[str] = mapped_column(String(120), nullable=False)
    score_academico: Mapped[float] = mapped_column(Float, default=100.0)
    dia_simulacion: Mapped[int] = mapped_column(Integer, default=1)
    finalizado: Mapped[bool] = mapped_column(Boolean, default=False)
    created_at: Mapped[datetime] = mapped_column(DateTime, default=datetime.utcnow)

    docente: Mapped["DOCENTE"] = relationship(back_populates="experimentos")
    estudiante: Mapped["ESTUDIANTE"] = relationship(back_populates="experimentos")
    historial: Mapped[list["HISTORIAL_ANIMAL"]] = relationship(
        back_populates="experimento", cascade="all, delete-orphan"
    )


class HISTORIAL_ANIMAL(Base):
    __tablename__ = "historial_animal"
    __table_args__ = (
        UniqueConstraint("experimento_id", "animal_id", name="uq_historial_animal"),
    )

    historial_id: Mapped[int] = mapped_column(Integer, primary_key=True, autoincrement=True)
    experimento_id: Mapped[int] = mapped_column(
        ForeignKey("experimento.experimento_id"), nullable=False
    )
    animal_id: Mapped[str] = mapped_column(String(20), nullable=False)
    especie: Mapped[str] = mapped_column(String(40), nullable=False)
    raza: Mapped[str] = mapped_column(String(80), nullable=False)
    tratamiento_alimenticio: Mapped[str] = mapped_column(String(120), nullable=False)
    peso_inicial: Mapped[float] = mapped_column(Float, nullable=False)
    peso_final: Mapped[float] = mapped_column(Float, nullable=False)
    estado_salud: Mapped[str] = mapped_column(String(20), nullable=False)
    dias_vivo: Mapped[int] = mapped_column(Integer, nullable=False)

    experimento: Mapped["EXPERIMENTO"] = relationship(back_populates="historial")
