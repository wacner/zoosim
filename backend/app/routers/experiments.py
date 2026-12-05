import csv
import io

from fastapi import APIRouter, Depends, File, HTTPException, UploadFile, status
from sqlalchemy.orm import Session

from .. import models, schemas
from ..database import get_db

router = APIRouter(prefix="/api/v1/experiments", tags=["experiments"])

CSV_COLUMNS = [
    "ANIMAL_ID",
    "ESPECIE",
    "RAZA",
    "TRATAMIENTO_ALIMENTICIO",
    "PESO_INICIAL",
    "PESO_FINAL",
    "ESTADO_SALUD",
    "DIAS_VIVO",
]

VALID_STATES = {"SANO", "ENFERMO", "CRITICO", "MUERTO"}


def _to_db_rows(experimento_id: int, rows: list[dict]) -> list[models.HISTORIAL_ANIMAL]:
    return [
        models.HISTORIAL_ANIMAL(
            experimento_id=experimento_id,
            animal_id=row["animal_id"],
            especie=row["especie"],
            raza=row["raza"],
            tratamiento_alimenticio=row["tratamiento_alimenticio"],
            peso_inicial=float(row["peso_inicial"]),
            peso_final=float(row["peso_final"]),
            estado_salud=row["estado_salud"],
            dias_vivo=int(row["dias_vivo"]),
        )
        for row in rows
    ]


def _animal_schemas(historial: list[models.HISTORIAL_ANIMAL]) -> list[schemas.AnimalHistorialIn]:
    return [
        schemas.AnimalHistorialIn(
            animal_id=h.animal_id,
            especie=h.especie,
            raza=h.raza,
            tratamiento_alimenticio=h.tratamiento_alimenticio,
            peso_inicial=h.peso_inicial,
            peso_final=h.peso_final,
            estado_salud=h.estado_salud,
            dias_vivo=h.dias_vivo,
        )
        for h in historial
    ]


def _response(experimento: models.EXPERIMENTO) -> schemas.ExperimentoResponse:
    return schemas.ExperimentoResponse(
        experimento_id=experimento.experimento_id,
        client_id=experimento.client_id,
        especie=experimento.especie,
        raza=experimento.raza,
        score_academico=experimento.score_academico,
        dia_simulacion=experimento.dia_simulacion,
        finalizado=experimento.finalizado,
        created_at=experimento.created_at,
        animales=_animal_schemas(experimento.historial),
    )


@router.post(
    "/upload",
    response_model=schemas.ExperimentoResponse,
    status_code=status.HTTP_201_CREATED,
)
def upload_experiment(
    payload: schemas.ExperimentoUploadRequest, db: Session = Depends(get_db)
):
    existing = (
        db.query(models.EXPERIMENTO)
        .filter(models.EXPERIMENTO.client_id == payload.client_id)
        .first()
    )
    if existing is not None:
        return _response(existing)

    experimento = models.EXPERIMENTO(
        client_id=payload.client_id,
        docente_id=payload.docente_id,
        estudiante_id=payload.estudiante_id,
        especie=payload.especie,
        raza=payload.raza,
        proposito_productivo=payload.proposito_productivo,
        sexo=payload.sexo,
        clase_edad=payload.clase_edad,
        hectareas=payload.hectareas,
        forraje_principal=payload.forraje_principal,
        score_academico=payload.score_academico,
        dia_simulacion=payload.dia_simulacion,
        finalizado=payload.finalizado,
    )
    db.add(experimento)
    db.flush()

    db.add_all(
        _to_db_rows(experimento.experimento_id, [a.model_dump() for a in payload.animales])
    )
    db.commit()
    db.refresh(experimento)
    return _response(experimento)


@router.post("/{experimento_id}/upload-csv", response_model=schemas.UploadCsvResponse)
def upload_csv(
    experimento_id: int,
    file: UploadFile = File(...),
    db: Session = Depends(get_db),
):
    experimento = db.get(models.EXPERIMENTO, experimento_id)
    if experimento is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND, detail="Experimento no encontrado"
        )

    raw = file.file.read().decode("utf-8-sig")
    reader = csv.DictReader(io.StringIO(raw))
    missing = [col for col in CSV_COLUMNS if col not in (reader.fieldnames or [])]
    if missing:
        raise HTTPException(
            status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
            detail=f"CSV sin columnas obligatorias: {', '.join(missing)}",
        )

    valid_rows = []
    invalid_rows = 0
    for row in reader:
        animal_id = (row.get("ANIMAL_ID") or "").strip()
        estado = (row.get("ESTADO_SALUD") or "").strip().upper()
        try:
            peso_inicial = float(row.get("PESO_INICIAL") or "")
            peso_final = float(row.get("PESO_FINAL") or "")
            dias = int(row.get("DIAS_VIVO") or "")
        except (TypeError, ValueError):
            invalid_rows += 1
            continue
        if not animal_id or estado not in VALID_STATES:
            invalid_rows += 1
            continue
        valid_rows.append(
            {
                "animal_id": animal_id,
                "especie": (row.get("ESPECIE") or "").strip(),
                "raza": (row.get("RAZA") or "").strip(),
                "tratamiento_alimenticio": (row.get("TRATAMIENTO_ALIMENTICIO") or "").strip(),
                "peso_inicial": peso_inicial,
                "peso_final": peso_final,
                "estado_salud": estado,
                "dias_vivo": dias,
            }
        )

    replaced = len(experimento.historial) > 0
    if replaced:
        experimento.historial.clear()
        db.flush()
    db.add_all(_to_db_rows(experimento_id, valid_rows))
    db.commit()

    return schemas.UploadCsvResponse(
        experimento_id=experimento_id,
        filas_procesadas=len(valid_rows),
        filas_invalidas=invalid_rows,
        reemplazado=replaced,
    )
