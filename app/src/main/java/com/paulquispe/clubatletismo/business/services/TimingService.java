package com.paulquispe.clubatletismo.business.services;

import com.paulquispe.clubatletismo.business.calculators.Top2Filter;
import com.paulquispe.clubatletismo.business.model.TimeRecord;
import com.paulquispe.clubatletismo.data.dao.TiempoDao;
import com.paulquispe.clubatletismo.data.model.TiempoEntity;

import java.util.List;
import java.util.stream.Collectors;

public class TimingService {

    private final TiempoDao tiempoDao;
    private final Top2Filter top2Filter;

    public TimingService(TiempoDao tiempoDao, Top2Filter top2Filter) {
        this.tiempoDao = tiempoDao;
        this.top2Filter = top2Filter;
    }

    public long recordTime(int atletaId, String prueba, long tiempoMillis, int carril) {
        TiempoEntity entity = new TiempoEntity(atletaId, prueba, tiempoMillis, carril);

        List<TiempoEntity> existing = tiempoDao.findByAtletaId(atletaId);
        entity.setEsTop(existing.isEmpty());

        long id = tiempoDao.insert(entity);
        if (id == -1) {
            return -1;
        }

        List<TiempoEntity> all = tiempoDao.findByAtletaId(atletaId);
        List<TiempoEntity> top2 = top2Filter.getTop2(all);

        for (TiempoEntity t : all) {
            t.setEsTop(top2.contains(t));
            tiempoDao.update(t);
        }

        return id;
    }

    public List<TimeRecord> getTop2ByAtleta(int atletaId) {
        List<TiempoEntity> entities = tiempoDao.findTop2ByAtletaId(atletaId);
        return entities.stream().map(this::mapToTimeRecordModel).toList();
    }

    public List<TimeRecord> getAllTimes() {
        return tiempoDao.findAll().stream()
                .map(this::mapToTimeRecordModel)
                .toList();
    }

    public List<TimeRecord> getTimesByAtleta(int atletaId) {
        return tiempoDao.findByAtletaId(atletaId).stream()
                .map(this::mapToTimeRecordModel)
                .toList();
    }

    public void updateTime(int timeId, String prueba, long tiempoMillis) {
        TiempoEntity entity = tiempoDao.findById(timeId);
        if (entity == null) {
            throw new IllegalArgumentException("Tiempo no encontrado");
        }
        entity.setPrueba(prueba);
        entity.setTiempoMillis(tiempoMillis);
        tiempoDao.update(entity);
    }

    public void deleteTime(int timeId) {
        tiempoDao.delete(timeId);
    }

    private TimeRecord mapToTimeRecordModel(TiempoEntity entity) {
        TimeRecord r = new TimeRecord();
        r.setId(entity.getId());
        r.setAtletaId(entity.getAtletaId() != null ? entity.getAtletaId() : 0);
        r.setPrueba(entity.getPrueba());
        r.setTiempoMillis(entity.getTiempoMillis());
        r.setCarril(entity.getCarril());
        r.setEsTop(entity.isEsTop());
        r.setFechaRegistro(entity.getFechaRegistro());
        return r;
    }
}
