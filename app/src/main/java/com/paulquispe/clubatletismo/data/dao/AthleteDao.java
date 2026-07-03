package com.paulquispe.clubatletismo.data.dao;

import com.paulquispe.clubatletismo.data.model.AthleteEntity;

import java.util.List;

public interface AthleteDao {
    long insert(AthleteEntity athlete);
    AthleteEntity findById(int id);
    AthleteEntity findByDocumento(String documento);
    AthleteEntity findByUsuarioId(int usuarioId);
    List<AthleteEntity> findAll();
    List<AthleteEntity> findByCategoriaId(int categoriaId);
    List<AthleteEntity> searchByDocumento(String query);
    List<AthleteEntity> searchByNombre(String prefix);
    int update(AthleteEntity athlete);
    int delete(int id);
}
