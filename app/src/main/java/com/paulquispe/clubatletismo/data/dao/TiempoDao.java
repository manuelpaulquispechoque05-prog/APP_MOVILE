package com.paulquispe.clubatletismo.data.dao;

import com.paulquispe.clubatletismo.data.model.TiempoEntity;

import java.util.List;

public interface TiempoDao {
    long insert(TiempoEntity tiempo);
    int update(TiempoEntity tiempo);
    int delete(int id);
    TiempoEntity findById(int id);
    List<TiempoEntity> findByAtletaId(int atletaId);
    List<TiempoEntity> findTop2ByAtletaId(int atletaId);
    List<TiempoEntity> findAll();
}
