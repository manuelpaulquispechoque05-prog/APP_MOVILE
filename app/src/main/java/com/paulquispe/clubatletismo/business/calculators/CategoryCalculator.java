package com.paulquispe.clubatletismo.business.calculators;

import com.paulquispe.clubatletismo.data.model.CategoriaEntity;

import java.util.List;

public class CategoryCalculator {

    public CategoriaEntity calculate(int edad, List<CategoriaEntity> categorias) {
        for (CategoriaEntity c : categorias) {
            if (edad >= c.getEdadMin() && edad <= c.getEdadMax()) {
                return c;
            }
        }
        if (!categorias.isEmpty()) {
            return categorias.get(categorias.size() - 1);
        }
        return null;
    }
}
