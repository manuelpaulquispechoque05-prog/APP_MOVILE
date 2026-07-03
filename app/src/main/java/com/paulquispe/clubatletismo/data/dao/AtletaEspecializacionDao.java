package com.paulquispe.clubatletismo.data.dao;

import com.paulquispe.clubatletismo.data.model.EspecializacionEntity;

import java.util.List;

public interface AtletaEspecializacionDao {
    void insert(int atletaId, int especializacionId);
    List<EspecializacionEntity> findEspecializacionesByAtletaId(int atletaId);
    void deleteByAtletaId(int atletaId);
}
