package com.paulquispe.clubatletismo.business.services;

import com.paulquispe.clubatletismo.business.model.Specialization;
import com.paulquispe.clubatletismo.data.dao.AtletaEspecializacionDao;
import com.paulquispe.clubatletismo.data.dao.EspecializacionDao;
import com.paulquispe.clubatletismo.data.model.EspecializacionEntity;

import java.util.List;
import java.util.stream.Collectors;

public class SpecializationService {

    private final AtletaEspecializacionDao atletaEspecializacionDao;
    private final EspecializacionDao especializacionDao;

    public SpecializationService(AtletaEspecializacionDao atletaEspecializacionDao,
                                 EspecializacionDao especializacionDao) {
        this.atletaEspecializacionDao = atletaEspecializacionDao;
        this.especializacionDao = especializacionDao;
    }

    public void assignSpecializations(int atletaId, List<Integer> especializacionIds) {
        atletaEspecializacionDao.deleteByAtletaId(atletaId);
        for (int espId : especializacionIds) {
            atletaEspecializacionDao.insert(atletaId, espId);
        }
    }

    public List<Specialization> getSpecializations(int atletaId) {
        List<EspecializacionEntity> entities = atletaEspecializacionDao
                .findEspecializacionesByAtletaId(atletaId);
        return entities.stream().map(this::mapToSpecializationModel).toList();
    }

    public List<Specialization> getAllSpecializations() {
        return especializacionDao.findAll().stream()
                .map(this::mapToSpecializationModel)
                .toList();
    }

    public List<Specialization> getByTipo(String tipo) {
        return especializacionDao.findByTipo(tipo).stream()
                .map(this::mapToSpecializationModel)
                .toList();
    }

    public long createSpecialization(String nombre, String tipo) {
        EspecializacionEntity entity = new EspecializacionEntity();
        entity.setNombre(nombre);
        entity.setTipo(tipo);
        return especializacionDao.insert(entity);
    }

    public void updateSpecialization(int id, String nombre, String tipo) {
        EspecializacionEntity entity = especializacionDao.findById(id);
        if (entity == null) {
            throw new IllegalArgumentException("Especialización no encontrada");
        }
        entity.setNombre(nombre);
        entity.setTipo(tipo);
        especializacionDao.update(entity);
    }

    public void deleteSpecialization(int id) {
        especializacionDao.delete(id);
    }

    private Specialization mapToSpecializationModel(EspecializacionEntity entity) {
        Specialization s = new Specialization();
        s.setId(entity.getId());
        s.setNombre(entity.getNombre());
        s.setTipo(entity.getTipo());
        return s;
    }
}
