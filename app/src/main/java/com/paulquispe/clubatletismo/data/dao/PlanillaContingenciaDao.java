package com.paulquispe.clubatletismo.data.dao;

import com.paulquispe.clubatletismo.data.model.PlanillaContingenciaEntity;

import java.util.List;

public interface PlanillaContingenciaDao {
    long insert(PlanillaContingenciaEntity planilla);
    List<PlanillaContingenciaEntity> findAll();
    List<PlanillaContingenciaEntity> findByAtletaId(int atletaId);
    List<PlanillaContingenciaEntity> findBySincronizado(boolean sincronizado);
    int marcarSincronizado(int id);
    void delete(int id);
}
