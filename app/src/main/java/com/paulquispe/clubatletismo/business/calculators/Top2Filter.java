package com.paulquispe.clubatletismo.business.calculators;

import com.paulquispe.clubatletismo.data.model.TiempoEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Top2Filter {

    public List<TiempoEntity> getTop2(List<TiempoEntity> tiempos) {
        if (tiempos == null || tiempos.isEmpty()) {
            return new ArrayList<>();
        }

        List<TiempoEntity> sorted = new ArrayList<>(tiempos);
        sorted.sort(Comparator.comparingLong(TiempoEntity::getTiempoMillis));

        if (sorted.size() > 2) {
            return sorted.subList(0, 2);
        }
        return sorted;
    }
}
