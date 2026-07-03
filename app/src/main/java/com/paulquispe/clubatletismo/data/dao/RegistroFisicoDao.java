package com.paulquispe.clubatletismo.data.dao;

import com.paulquispe.clubatletismo.data.model.RegistroFisicoEntity;

import java.util.List;

public interface RegistroFisicoDao {
    long insert(RegistroFisicoEntity registro);
    int update(RegistroFisicoEntity registro);
    int delete(int id);
    List<RegistroFisicoEntity> findByAtletaId(int atletaId);
    RegistroFisicoEntity findUltimoByAtletaId(int atletaId);
}
