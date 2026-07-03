package com.paulquispe.clubatletismo.business.services;

import com.paulquispe.clubatletismo.business.model.Alert;
import com.paulquispe.clubatletismo.data.dao.AlertaControlDao;
import com.paulquispe.clubatletismo.data.dao.RegistroFisicoDao;
import com.paulquispe.clubatletismo.data.model.AlertaControlEntity;
import com.paulquispe.clubatletismo.data.model.RegistroFisicoEntity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AlertService {

    private static final int DIAS_ALERTA = 7;

    private final AlertaControlDao alertaDao;
    private final RegistroFisicoDao registroFisicoDao;

    public AlertService(AlertaControlDao alertaDao,
                        RegistroFisicoDao registroFisicoDao) {
        this.alertaDao = alertaDao;
        this.registroFisicoDao = registroFisicoDao;
    }

    public List<Alert> checkAndCreateAlert(int atletaId) {
        List<Alert> created = new ArrayList<>();

        RegistroFisicoEntity ultimoRegistro = registroFisicoDao.findUltimoByAtletaId(atletaId);
        boolean tieneRegistroReciente = false;
        if (ultimoRegistro != null) {
            Calendar hace7Dias = Calendar.getInstance();
            hace7Dias.add(Calendar.DAY_OF_YEAR, -DIAS_ALERTA);
            Calendar fechaRegistro = parseDate(ultimoRegistro.getFechaRegistro());
            if (fechaRegistro != null && fechaRegistro.after(hace7Dias)) {
                tieneRegistroReciente = true;
            }
        }

        if (tieneRegistroReciente) {
            return created;
        }

        AlertaControlEntity existing = findExistingAlert(atletaId);
        if (existing != null) {
            return created;
        }

        AlertaControlEntity alertaEntity = new AlertaControlEntity(atletaId);
        long id = alertaDao.insert(alertaEntity);
        alertaEntity.setId((int) id);

        created.add(mapToAlertModel(alertaEntity));
        return created;
    }

    public List<Alert> getPendingAlerts(int atletaId) {
        List<AlertaControlEntity> entities = alertaDao.findPendientesByAtletaId(atletaId);
        List<Alert> alerts = new ArrayList<>();
        for (AlertaControlEntity e : entities) {
            alerts.add(mapToAlertModel(e));
        }
        return alerts;
    }

    public void markAlertAttended(int alertId) {
        alertaDao.marcarAtendida(alertId);
    }

    private AlertaControlEntity findExistingAlert(int atletaId) {
        List<AlertaControlEntity> pendientes = alertaDao.findPendientesByAtletaId(atletaId);
        if (!pendientes.isEmpty()) {
            return pendientes.get(0);
        }
        return null;
    }

    private Calendar parseDate(String dateStr) {
        if (dateStr == null) return null;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
            java.util.Date date = sdf.parse(dateStr);
            if (date == null) {
                sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                date = sdf.parse(dateStr);
            }
            if (date != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(date);
                return cal;
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    private Alert mapToAlertModel(AlertaControlEntity entity) {
        Alert alert = new Alert();
        alert.setId(entity.getId());
        alert.setAtletaId(entity.getAtletaId());
        alert.setAtendida(entity.isAtendida());
        return alert;
    }
}
