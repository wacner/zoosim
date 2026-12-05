from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session

from .. import models, schemas
from ..database import get_db

router = APIRouter(prefix="/api/v1/auth", tags=["auth"])


@router.post("/sync-profile", response_model=schemas.PerfilResponse)
def sync_profile(payload: schemas.PerfilSyncRequest, db: Session = Depends(get_db)):
    if payload.rol == "ESTUDIANTE":
        profile = (
            db.query(models.ESTUDIANTE)
            .filter(models.ESTUDIANTE.email == payload.email)
            .first()
        )
        if profile is None:
            profile = models.ESTUDIANTE(
                nombre=payload.nombre,
                email=payload.email,
                cedula=payload.cedula,
                telefono=payload.telefono,
            )
            db.add(profile)
        else:
            profile.nombre = payload.nombre
            profile.cedula = payload.cedula
            profile.telefono = payload.telefono
        db.commit()
        db.refresh(profile)
        return schemas.PerfilResponse(
            id=profile.estudiante_id,
            nombre=profile.nombre,
            email=profile.email,
            cedula=profile.cedula,
            telefono=profile.telefono,
            institucion=None,
            rol="ESTUDIANTE",
        )

    profile = (
        db.query(models.DOCENTE).filter(models.DOCENTE.email == payload.email).first()
    )
    if profile is None:
        conflict = (
            db.query(models.DOCENTE)
            .filter(models.DOCENTE.cedula == payload.cedula)
            .first()
        )
        if conflict is not None:
            raise HTTPException(
                status_code=status.HTTP_409_CONFLICT,
                detail="La cédula ya está registrada con otro correo",
            )
        profile = models.DOCENTE(
            nombre=payload.nombre,
            email=payload.email,
            cedula=payload.cedula,
            telefono=payload.telefono,
            institucion=payload.institucion,
            avatar_url=payload.avatar_url,
        )
        db.add(profile)
    else:
        profile.nombre = payload.nombre
        profile.cedula = payload.cedula
        profile.telefono = payload.telefono
        profile.institucion = payload.institucion or profile.institucion
        profile.avatar_url = payload.avatar_url or profile.avatar_url

    db.commit()
    db.refresh(profile)
    return schemas.PerfilResponse(
        id=profile.docente_id,
        nombre=profile.nombre,
        email=profile.email,
        cedula=profile.cedula,
        telefono=profile.telefono,
        institucion=profile.institucion,
        rol="DOCENTE",
    )
