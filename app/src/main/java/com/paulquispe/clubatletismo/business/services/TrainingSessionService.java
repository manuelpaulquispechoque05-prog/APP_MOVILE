package com.paulquispe.clubatletismo.business.services;

import com.paulquispe.clubatletismo.business.model.TrainingSession;
import com.paulquispe.clubatletismo.data.dao.AthleteDao;
import com.paulquispe.clubatletismo.data.dao.PlanEntrenamientoDao;
import com.paulquispe.clubatletismo.data.model.AthleteEntity;
import com.paulquispe.clubatletismo.data.model.PlanEntrenamientoEntity;

import java.util.ArrayList;
import java.util.List;

public class TrainingSessionService {

    private final PlanEntrenamientoDao planDao;
    private final AthleteDao athleteDao;

    public TrainingSessionService(PlanEntrenamientoDao planDao, AthleteDao athleteDao) {
        this.planDao = planDao;
        this.athleteDao = athleteDao;
    }

    public TrainingSession create(TrainingSession session) {
        PlanEntrenamientoEntity entity = mapToEntity(session);
        long id = planDao.insert(entity);
        if (id == -1) {
            throw new RuntimeException("Error al crear la sesion de entrenamiento");
        }
        return mapToModel(planDao.findById((int) id));
    }

    public List<TrainingSession> getByDate(String fecha) {
        List<PlanEntrenamientoEntity> entities = planDao.findByFecha(fecha);
        return mapWithAthleteNames(entities);
    }

    public List<TrainingSession> getByAthlete(int atletaId) {
        List<PlanEntrenamientoEntity> entities = planDao.findByAtletaId(atletaId);
        return mapWithAthleteNames(entities);
    }

    public List<TrainingSession> getAll() {
        List<PlanEntrenamientoEntity> entities = planDao.findAll();
        return mapWithAthleteNames(entities);
    }

    public void update(TrainingSession session) {
        PlanEntrenamientoEntity entity = planDao.findById(session.getId());
        if (entity == null) {
            throw new IllegalArgumentException("Sesion de entrenamiento no encontrada");
        }
        entity.setAtletaId(session.getAtletaId());
        entity.setFecha(session.getFecha());
        entity.setHora(session.getHora());
        entity.setTipo(session.getTipo());
        entity.setObservaciones(session.getObservaciones());
        planDao.update(entity);
    }

    public void delete(int sessionId) {
        planDao.delete(sessionId);
    }

    public List<String> getTypes() {
        List<String> types = new ArrayList<>();
        types.add("Velocidad");
        types.add("Resistencia");
        types.add("Fuerza");
        types.add("Tecnica");
        types.add("Tactica");
        types.add("Recuperacion");
        types.add("General");
        return types;
    }

    private List<TrainingSession> mapWithAthleteNames(List<PlanEntrenamientoEntity> entities) {
        List<TrainingSession> result = new ArrayList<>();
        for (PlanEntrenamientoEntity e : entities) {
            TrainingSession model = mapToModel(e);
            if (e.getAtletaId() != null) {
                AthleteEntity athlete = athleteDao.findById(e.getAtletaId());
                if (athlete != null) {
                    model.setAtletaNombre(athlete.getNombre());
                }
            }
            result.add(model);
        }
        return result;
    }

    private TrainingSession mapToModel(PlanEntrenamientoEntity entity) {
        TrainingSession s = new TrainingSession();
        s.setId(entity.getId());
        s.setAtletaId(entity.getAtletaId());
        s.setFecha(entity.getFecha());
        s.setHora(entity.getHora());
        s.setTipo(entity.getTipo());
        s.setObservaciones(entity.getObservaciones());
        s.setCreadoPor(entity.getCreadoPor());
        if (entity.getAtletaId() != null) {
            AthleteEntity athlete = athleteDao.findById(entity.getAtletaId());
            if (athlete != null) {
                s.setAtletaNombre(athlete.getNombre());
            }
        }
        return s;
    }

    private PlanEntrenamientoEntity mapToEntity(TrainingSession s) {
        PlanEntrenamientoEntity e = new PlanEntrenamientoEntity();
        if (s.getId() > 0) e.setId(s.getId());
        e.setAtletaId(s.getAtletaId());
        e.setFecha(s.getFecha());
        e.setHora(s.getHora());
        e.setTipo(s.getTipo());
        e.setObservaciones(s.getObservaciones());
        e.setCreadoPor(s.getCreadoPor());
        return e;
    }
}
