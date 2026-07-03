package com.paulquispe.clubatletismo.data.dao;

import com.paulquispe.clubatletismo.data.model.CategoriaEntity;

import java.util.List;

public interface CategoriaDao {
    long insert(CategoriaEntity categoria);
    List<CategoriaEntity> findAll();
    CategoriaEntity findById(int id);
    CategoriaEntity findByEdad(int edad);
    int update(CategoriaEntity categoria);
    int delete(int id);
}
