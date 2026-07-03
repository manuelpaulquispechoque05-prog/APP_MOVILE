package com.paulquispe.clubatletismo.business.services;

import com.paulquispe.clubatletismo.business.model.User;
import com.paulquispe.clubatletismo.data.dao.UsuarioDao;
import com.paulquispe.clubatletismo.data.model.UsuarioEntity;

import java.util.List;

public class AuthService {

    private final UsuarioDao usuarioDao;

    public AuthService(UsuarioDao usuarioDao) {
        this.usuarioDao = usuarioDao;
    }

    public User login(String correo, String contrasena) {
        if (correo == null || correo.trim().isEmpty()) {
            throw new IllegalArgumentException("El correo es obligatorio");
        }
        if (contrasena == null || contrasena.trim().isEmpty()) {
            throw new IllegalArgumentException("La contrasena es obligatoria");
        }

        UsuarioEntity entity = usuarioDao.findByCorreo(correo.trim());
        if (entity == null) {
            throw new IllegalArgumentException("Credenciales invalidas");
        }

        if (!entity.getContrasenaHash().equals(contrasena)) {
            throw new IllegalArgumentException("Credenciales invalidas");
        }

        return mapToUserModel(entity);
    }

    public User register(String correo, String contrasena, String nombreCompleto) {
        if (usuarioDao.findByCorreo(correo) != null) {
            throw new IllegalArgumentException("El correo ya esta registrado");
        }

        UsuarioEntity entity = new UsuarioEntity();
        entity.setCorreo(correo);
        entity.setContrasenaHash(contrasena);
        entity.setNombreCompleto(nombreCompleto);

        long id = usuarioDao.insert(entity);
        UsuarioEntity saved = usuarioDao.findById((int) id);
        return mapToUserModel(saved);
    }

    public User findById(int userId) {
        UsuarioEntity entity = usuarioDao.findById(userId);
        if (entity == null) return null;
        return mapToUserModel(entity);
    }

    public User updateUser(User user) {
        UsuarioEntity entity = usuarioDao.findById(user.getId());
        if (entity == null) {
            throw new IllegalArgumentException("Usuario no encontrado");
        }
        entity.setNombreCompleto(user.getNombreCompleto());
        entity.setCorreo(user.getCorreo());
        usuarioDao.update(entity);
        return mapToUserModel(entity);
    }

    public List<User> findAllUsers() {
        return usuarioDao.findAll().stream()
                .map(this::mapToUserModel)
                .toList();
    }

    public void resetPassword(int userId, String newPassword) {
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("La contrasena no puede estar vacia");
        }
        UsuarioEntity entity = usuarioDao.findById(userId);
        if (entity == null) {
            throw new IllegalArgumentException("Usuario no encontrado");
        }
        entity.setContrasenaHash(newPassword.trim());
        usuarioDao.update(entity);
    }

    public void deleteUser(int userId) {
        usuarioDao.delete(userId);
    }

    private User mapToUserModel(UsuarioEntity entity) {
        User user = new User();
        user.setId(entity.getId());
        user.setCorreo(entity.getCorreo());
        user.setNombreCompleto(entity.getNombreCompleto());
        return user;
    }
}
