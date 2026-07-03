package com.paulquispe.clubatletismo.data.dao;

import com.paulquispe.clubatletismo.data.model.PlanEntrenamientoEntity;

import java.util.List;

public interface PlanEntrenamientoDao {
    long insert(PlanEntrenamientoEntity entity);
    int update(PlanEntrenamientoEntity entity);
    int delete(int id);
    PlanEntrenamientoEntity findById(int id);
    List<PlanEntrenamientoEntity> findByFecha(String fecha);
    List<PlanEntrenamientoEntity> findByAtletaId(int atletaId);
    List<PlanEntrenamientoEntity> findAll();
}
