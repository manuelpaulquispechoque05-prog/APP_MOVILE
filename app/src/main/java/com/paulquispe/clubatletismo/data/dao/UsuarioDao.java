package com.paulquispe.clubatletismo.data.dao;

import com.paulquispe.clubatletismo.data.model.UsuarioEntity;

import java.util.List;

public interface UsuarioDao {
    long insert(UsuarioEntity usuario);
    UsuarioEntity findById(int id);
    UsuarioEntity findByCorreo(String correo);
    List<UsuarioEntity> findAll();
    int update(UsuarioEntity usuario);
    int delete(int id);
}
