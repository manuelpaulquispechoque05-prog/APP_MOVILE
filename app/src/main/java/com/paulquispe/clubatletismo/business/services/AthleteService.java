package com.paulquispe.clubatletismo.business.services;

import com.paulquispe.clubatletismo.business.calculators.CategoryCalculator;
import com.paulquispe.clubatletismo.business.model.Athlete;
import com.paulquispe.clubatletismo.business.validators.AthleteValidator;
import com.paulquispe.clubatletismo.business.model.Category;
import com.paulquispe.clubatletismo.data.dao.AthleteDao;
import com.paulquispe.clubatletismo.data.dao.CategoriaDao;
import com.paulquispe.clubatletismo.data.model.AthleteEntity;
import com.paulquispe.clubatletismo.data.model.CategoriaEntity;

import java.util.List;

public class AthleteService {

    private final AthleteDao athleteDao;
    private final CategoriaDao categoriaDao;
    private final AthleteValidator validator;
    private final CategoryCalculator categoryCalculator;

    public AthleteService(AthleteDao athleteDao,
                          CategoriaDao categoriaDao,
                          AthleteValidator validator,
                          CategoryCalculator categoryCalculator) {
        this.athleteDao = athleteDao;
        this.categoriaDao = categoriaDao;
        this.validator = validator;
        this.categoryCalculator = categoryCalculator;
    }

    public Athlete register(String documento, String nombre, int edad,
                            double pesoInicialKg, double estaturaInicialM,
                            int usuarioId) {

        validator.validateDocumento(documento);
        validator.validateNombre(nombre);
        validator.validateEdad(edad);
        validator.validatePeso(pesoInicialKg);
        validator.validateEstatura(estaturaInicialM);

        if (athleteDao.findByDocumento(documento) != null) {
            throw new IllegalArgumentException("Ya existe un atleta con el documento " + documento);
        }

        List<CategoriaEntity> categorias = categoriaDao.findAll();
        CategoriaEntity categoria = categoryCalculator.calculate(edad, categorias);

        AthleteEntity entity = new AthleteEntity();
        entity.setUsuarioId(usuarioId);
        entity.setDocumento(documento);
        entity.setNombre(nombre);
        entity.setEdad(edad);
        entity.setPesoInicialKg(pesoInicialKg);
        entity.setEstaturaInicialM(estaturaInicialM);
        if (categoria != null) {
            entity.setCategoriaId(categoria.getId());
        }

        long id = athleteDao.insert(entity);
        if (id == -1) {
            throw new RuntimeException("Error al registrar el atleta en la base de datos");
        }
        AthleteEntity saved = athleteDao.findById((int) id);

        return mapToAthleteModel(saved, categoria);
    }

    public Athlete registerWithGuardian(String documento, String nombre, int edad,
                                        double pesoInicialKg, double estaturaInicialM,
                                        String telefonoEmergencia, String permisoAdjuntoPath,
                                        int usuarioId) {

        validator.validateDocumento(documento);
        validator.validateNombre(nombre);
        validator.validateEdad(edad);
        validator.validatePeso(pesoInicialKg);
        validator.validateEstatura(estaturaInicialM);

        if (!validator.esMenorDeEdad(edad)) {
            throw new IllegalArgumentException("El atleta no es menor de edad, no requiere datos del tutor");
        }

        if (telefonoEmergencia == null || telefonoEmergencia.trim().isEmpty()) {
            throw new IllegalArgumentException("El telefono de emergencia es obligatorio para menores");
        }

        if (athleteDao.findByDocumento(documento) != null) {
            throw new IllegalArgumentException("Ya existe un atleta con el documento " + documento);
        }

        List<CategoriaEntity> categorias = categoriaDao.findAll();
        CategoriaEntity categoria = categoryCalculator.calculate(edad, categorias);

        AthleteEntity entity = new AthleteEntity();
        entity.setUsuarioId(usuarioId);
        entity.setDocumento(documento);
        entity.setNombre(nombre);
        entity.setEdad(edad);
        entity.setPesoInicialKg(pesoInicialKg);
        entity.setEstaturaInicialM(estaturaInicialM);
        entity.setTelefonoEmergencia(telefonoEmergencia);
        entity.setPermisoAdjuntoPath(permisoAdjuntoPath);
        if (categoria != null) {
            entity.setCategoriaId(categoria.getId());
        }

        long id = athleteDao.insert(entity);
        if (id == -1) {
            throw new RuntimeException("Error al registrar el atleta en la base de datos");
        }
        AthleteEntity saved = athleteDao.findById((int) id);

        return mapToAthleteModel(saved, categoria);
    }

    public Athlete findByDocumento(String documento) {
        AthleteEntity entity = athleteDao.findByDocumento(documento);
        if (entity == null) return null;

        CategoriaEntity categoria = null;
        if (entity.getCategoriaId() != null) {
            categoria = categoriaDao.findById(entity.getCategoriaId());
        }

        return mapToAthleteModel(entity, categoria);
    }

    public Athlete findById(int id) {
        AthleteEntity entity = athleteDao.findById(id);
        if (entity == null) return null;

        CategoriaEntity categoria = null;
        if (entity.getCategoriaId() != null) {
            categoria = categoriaDao.findById(entity.getCategoriaId());
        }

        return mapToAthleteModel(entity, categoria);
    }

    public Athlete findByUserId(int userId) {
        AthleteEntity entity = athleteDao.findByUsuarioId(userId);
        if (entity == null) return null;

        CategoriaEntity categoria = null;
        if (entity.getCategoriaId() != null) {
            categoria = categoriaDao.findById(entity.getCategoriaId());
        }

        return mapToAthleteModel(entity, categoria);
    }

    public List<Athlete> searchByDocumento(String query) {
        List<AthleteEntity> entities = athleteDao.searchByDocumento(query);
        List<CategoriaEntity> categorias = categoriaDao.findAll();

        return entities.stream()
                .map(entity -> {
                    CategoriaEntity cat = categorias.stream()
                            .filter(c -> c.getId() == (entity.getCategoriaId() != null ? entity.getCategoriaId() : -1))
                            .findFirst().orElse(null);
                    return mapToAthleteModel(entity, cat);
                })
                .toList();
    }

    public List<Athlete> searchByNombre(String prefix) {
        List<AthleteEntity> entities = athleteDao.searchByNombre(prefix);
        List<CategoriaEntity> categorias = categoriaDao.findAll();

        return entities.stream()
                .map(entity -> {
                    CategoriaEntity cat = categorias.stream()
                            .filter(c -> c.getId() == (entity.getCategoriaId() != null ? entity.getCategoriaId() : -1))
                            .findFirst().orElse(null);
                    return mapToAthleteModel(entity, cat);
                })
                .toList();
    }

    public List<Athlete> findAll() {
        List<AthleteEntity> entities = athleteDao.findAll();
        List<CategoriaEntity> categorias = categoriaDao.findAll();

        return entities.stream()
                .map(entity -> {
                    CategoriaEntity cat = categorias.stream()
                            .filter(c -> c.getId() == (entity.getCategoriaId() != null ? entity.getCategoriaId() : -1))
                            .findFirst().orElse(null);
                    return mapToAthleteModel(entity, cat);
                })
                .toList();
    }

    public void updateCategoria(int atletaId, int categoriaId) {
        AthleteEntity entity = athleteDao.findById(atletaId);
        if (entity == null) {
            throw new IllegalArgumentException("Atleta no encontrado con id " + atletaId);
        }
        entity.setCategoriaId(categoriaId);
        athleteDao.update(entity);
    }

    public void updateFisico(int atletaId, double pesoKg, double estaturaM) {
        AthleteEntity entity = athleteDao.findById(atletaId);
        if (entity == null) {
            throw new IllegalArgumentException("Atleta no encontrado con id " + atletaId);
        }
        entity.setPesoInicialKg(pesoKg);
        entity.setEstaturaInicialM(estaturaM);
        athleteDao.update(entity);
    }

    public void updateFisicoAndTelefono(int atletaId, double pesoKg, double estaturaM, String telefono) {
        AthleteEntity entity = athleteDao.findById(atletaId);
        if (entity == null) {
            throw new IllegalArgumentException("Atleta no encontrado con id " + atletaId);
        }
        entity.setPesoInicialKg(pesoKg);
        entity.setEstaturaInicialM(estaturaM);
        entity.setTelefonoEmergencia(telefono);
        athleteDao.update(entity);
    }

    public void updateAthlete(int athleteId, String nombre, String documento, String telefono) {
        AthleteEntity entity = athleteDao.findById(athleteId);
        if (entity == null) {
            throw new IllegalArgumentException("Atleta no encontrado con id " + athleteId);
        }
        if (nombre != null) entity.setNombre(nombre);
        if (documento != null) entity.setDocumento(documento);
        if (telefono != null) entity.setTelefonoEmergencia(telefono);
        athleteDao.update(entity);
    }

    public void deleteAthlete(int athleteId) {
        athleteDao.delete(athleteId);
    }

    public void updateCategoriaInvitacion(int atletaId, boolean invitar) {
        AthleteEntity entity = athleteDao.findById(atletaId);
        if (entity == null) {
            throw new IllegalArgumentException("Atleta no encontrado con id " + atletaId);
        }
        entity.setInvitacionCategoriaMayor(invitar);
        athleteDao.update(entity);
    }

    // --- Category CRUD ---

    public List<Category> getAllCategories() {
        return categoriaDao.findAll().stream()
                .map(this::mapToCategoryModel)
                .toList();
    }

    public String getCategoriaNombre(int edad) {
        List<CategoriaEntity> categorias = categoriaDao.findAll();
        CategoriaEntity categoria = categoryCalculator.calculate(edad, categorias);
        return categoria != null ? categoria.getNombre() : "Sin categoria";
    }

    public long createCategory(String nombre, int edadMin, int edadMax) {
        CategoriaEntity entity = new CategoriaEntity();
        entity.setNombre(nombre);
        entity.setEdadMin(edadMin);
        entity.setEdadMax(edadMax);
        return categoriaDao.insert(entity);
    }

    public void updateCategory(int id, String nombre, int edadMin, int edadMax) {
        CategoriaEntity entity = categoriaDao.findById(id);
        if (entity == null) {
            throw new IllegalArgumentException("Categoría no encontrada");
        }
        entity.setNombre(nombre);
        entity.setEdadMin(edadMin);
        entity.setEdadMax(edadMax);
        categoriaDao.update(entity);
    }

    public void deleteCategory(int id) {
        categoriaDao.delete(id);
    }

    private Category mapToCategoryModel(CategoriaEntity entity) {
        Category c = new Category();
        c.setId(entity.getId());
        c.setNombre(entity.getNombre());
        c.setEdadMin(entity.getEdadMin());
        c.setEdadMax(entity.getEdadMax());
        return c;
    }

    private Athlete mapToAthleteModel(AthleteEntity entity, CategoriaEntity categoria) {
        Athlete athlete = new Athlete();
        athlete.setId(entity.getId());
        athlete.setUsuarioId(entity.getUsuarioId());
        athlete.setDocumento(entity.getDocumento());
        athlete.setNombre(entity.getNombre());
        athlete.setEdad(entity.getEdad());

        if (entity.getPesoInicialKg() != null) {
            athlete.setPesoInicialKg(entity.getPesoInicialKg());
        }
        if (entity.getEstaturaInicialM() != null) {
            athlete.setEstaturaInicialM(entity.getEstaturaInicialM());
        }

        athlete.setTelefonoEmergencia(entity.getTelefonoEmergencia());
        athlete.setPermisoAdjuntoPath(entity.getPermisoAdjuntoPath());
        athlete.setInvitacionCategoriaMayor(entity.isInvitacionCategoriaMayor());
        athlete.setFechaInscripcion(entity.getFechaInscripcion());

        if (categoria != null) {
            athlete.setCategoriaNombre(categoria.getNombre());
        } else {
            athlete.setCategoriaNombre("Sin categoria");
        }

        return athlete;
    }
}
