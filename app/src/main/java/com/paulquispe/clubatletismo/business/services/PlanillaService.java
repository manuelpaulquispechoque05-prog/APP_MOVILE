package com.paulquispe.clubatletismo.business.services;

import com.paulquispe.clubatletismo.business.model.PlanillaRow;
import com.paulquispe.clubatletismo.data.dao.PlanillaContingenciaDao;
import com.paulquispe.clubatletismo.data.model.PlanillaContingenciaEntity;

import java.util.List;
import java.util.stream.Collectors;

public class PlanillaService {

    private final PlanillaContingenciaDao planillaDao;

    public PlanillaService(PlanillaContingenciaDao planillaDao) {
        this.planillaDao = planillaDao;
    }

    public long addRow(String atletaNombre, String prueba, String tiempoManual) {
        PlanillaContingenciaEntity entity = new PlanillaContingenciaEntity(
                atletaNombre, prueba, tiempoManual);
        return planillaDao.insert(entity);
    }

    public List<PlanillaRow> getAllRows() {
        return planillaDao.findAll().stream()
                .map(this::mapToPlanillaRowModel)
                .toList();
    }

    public List<PlanillaRow> getUnsyncedRows() {
        return planillaDao.findBySincronizado(false).stream()
                .map(this::mapToPlanillaRowModel)
                .toList();
    }

    public void markSynced(int rowId) {
        planillaDao.marcarSincronizado(rowId);
    }

    public long addRowFromTiming(int atletaId, String atletaNombre, String prueba, long tiempoMillis) {
        long minutes = tiempoMillis / 60000;
        long seconds = (tiempoMillis % 60000) / 1000;
        long centis = (tiempoMillis % 1000) / 10;
        String tiempoFormateado = String.format("%02d:%02d.%02d", minutes, seconds, centis);

        PlanillaContingenciaEntity entity = new PlanillaContingenciaEntity(atletaNombre, prueba, tiempoFormateado);
        entity.setAtletaId(atletaId);
        return planillaDao.insert(entity);
    }

    public List<PlanillaRow> getRowsByAthleteId(int athleteId) {
        return planillaDao.findByAtletaId(athleteId).stream()
                .map(this::mapToPlanillaRowModel)
                .toList();
    }

    public void deleteRow(int id) {
        planillaDao.delete(id);
    }

    private PlanillaRow mapToPlanillaRowModel(PlanillaContingenciaEntity entity) {
        PlanillaRow r = new PlanillaRow();
        r.setId(entity.getId());
        r.setAtletaId(entity.getAtletaId() != null ? entity.getAtletaId() : 0);
        r.setAtletaNombre(entity.getAtletaNombre());
        r.setPrueba(entity.getPrueba());
        r.setTiempoManual(entity.getTiempoManual());
        r.setSincronizado(entity.isSincronizado());
        r.setFechaRegistro(entity.getFechaRegistro());
        return r;
    }
}
