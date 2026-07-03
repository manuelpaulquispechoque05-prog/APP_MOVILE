package com.paulquispe.clubatletismo.business.validators;

public class AthleteValidator {

    public void validateNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del atleta es obligatorio");
        }
        if (nombre.length() < 3) {
            throw new IllegalArgumentException("El nombre debe tener al menos 3 caracteres");
        }
    }

    public void validateDocumento(String documento) {
        if (documento == null || documento.trim().isEmpty()) {
            throw new IllegalArgumentException("El documento es obligatorio");
        }
        if (documento.length() < 6) {
            throw new IllegalArgumentException("El documento debe tener al menos 6 digitos");
        }
    }

    public void validateEdad(int edad) {
        if (edad <= 0) {
            throw new IllegalArgumentException("La edad debe ser un valor positivo");
        }
        if (edad > 120) {
            throw new IllegalArgumentException("Edad fuera de rango");
        }
    }

    public void validatePeso(double pesoKg) {
        if (pesoKg <= 0) {
            throw new IllegalArgumentException("El peso debe ser mayor a cero");
        }
        if (pesoKg > 300) {
            throw new IllegalArgumentException("Peso fuera de rango");
        }
    }

    public void validateEstatura(double estaturaM) {
        if (estaturaM <= 0) {
            throw new IllegalArgumentException("La estatura debe ser mayor a cero");
        }
        if (estaturaM > 3) {
            throw new IllegalArgumentException("Estatura fuera de rango");
        }
    }

    public boolean esMenorDeEdad(int edad) {
        return edad < 18;
    }
}
