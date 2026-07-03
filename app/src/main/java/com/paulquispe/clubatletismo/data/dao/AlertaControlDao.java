package com.paulquispe.clubatletismo.data.dao;

import com.paulquispe.clubatletismo.data.model.AlertaControlEntity;

import java.util.List;

public interface AlertaControlDao {
    long insert(AlertaControlEntity alerta);
    List<AlertaControlEntity> findPendientesByAtletaId(int atletaId);
    int marcarAtendida(int id);
}
