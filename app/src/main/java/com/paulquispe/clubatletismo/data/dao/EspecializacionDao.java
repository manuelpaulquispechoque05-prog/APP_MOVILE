package com.paulquispe.clubatletismo.data.dao;

import com.paulquispe.clubatletismo.data.model.EspecializacionEntity;

import java.util.List;

public interface EspecializacionDao {
    long insert(EspecializacionEntity especializacion);
    List<EspecializacionEntity> findAll();
    List<EspecializacionEntity> findByTipo(String tipo);
    EspecializacionEntity findById(int id);
    int update(EspecializacionEntity especializacion);
    int delete(int id);
}
