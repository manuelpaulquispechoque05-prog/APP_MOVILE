package com.paulquispe.clubatletismo.business.services;

import com.paulquispe.clubatletismo.data.dao.RegistroFisicoDao;
import com.paulquispe.clubatletismo.data.model.RegistroFisicoEntity;

import java.util.List;

public class RegistroFisicoService {

    private final RegistroFisicoDao dao;

    public RegistroFisicoService(RegistroFisicoDao dao) {
        this.dao = dao;
    }

    public long save(int athleteId, double pesoKg, Double estaturaM) {
        RegistroFisicoEntity entity = new RegistroFisicoEntity(athleteId, pesoKg, estaturaM);
        return dao.insert(entity);
    }

    public List<RegistroFisicoEntity> getHistory(int athleteId) {
        return dao.findByAtletaId(athleteId);
    }

    public RegistroFisicoEntity getLast(int athleteId) {
        return dao.findUltimoByAtletaId(athleteId);
    }

    public void updateRecord(int recordId, double pesoKg, Double estaturaM) {
        RegistroFisicoEntity entity = new RegistroFisicoEntity();
        entity.setId(recordId);
        entity.setPesoKg(pesoKg);
        entity.setEstaturaM(estaturaM);
        dao.update(entity);
    }

    public void deleteRecord(int recordId) {
        dao.delete(recordId);
    }
}
