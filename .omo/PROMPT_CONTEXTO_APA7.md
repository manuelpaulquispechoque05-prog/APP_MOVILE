# PROMPT PARA GENERAR DOCUMENTO APA 7 — CLUBATLETISMO APP

---

## INSTRUCCIÓN PRINCIPAL

Genera un documento académico en formato Word (APA 7ª edición) que documente completa y detalladamente el proyecto de software descrito a continuación. El documento debe incluir: **Portada, Resumen, Palabras clave, Introducción, Marco Teórico, Metodología, Arquitectura del Sistema, Base de Datos, Módulos y Funcionalidades, Diseño de Interfaces, Conclusiones y Referencias bibliográficas en APA 7**. Usa un tono formal-académico. Extensión estimada: 25-35 páginas.

---

## DATOS GENERALES DEL PROYECTO

- **Nombre del proyecto:** ClubAtletismo — Sistema de Gestión de Club Deportivo
- **Tipo:** Aplicación Móvil Android nativa
- **Propósito:** Sistema integral para la gestión de atletas, entrenamientos, cronometraje, planillas de contingencia, dietas y control físico en clubes de atletismo. Permite al entrenador registrar atletas (con distinción entre menores y mayores de edad), asignar categorías por edad, registrar tiempos con cronómetro multicarril, programar entrenamientos en calendario, gestionar especializaciones deportivas con CRUD completo, llevar control de peso/estatura con historial editable, y administrar alertas de control físico.
- **Lenguaje de programación:** Java (Android)
- **SDK mínimo:** API 26 (Android 8.0 Oreo)
- **SDK objetivo:** API 36 (Android 16)
- **Arquitectura:** Capas (3-capas) con patrón DAO/Service/Model
- **Base de datos:** SQLite local (sin servidor externo), versión 6
- **IDE:** Android Studio
- **Sistema de build:** Gradle con Kotlin DSL (build.gradle.kts)
- **Almacenamiento de archivos:** Interno del dispositivo (para fotos/PDF de permisos familiares)

---

## ESTRUCTURA DEL PROYECTO (paquetes)

```
com.paulquispe.clubatletismo/
├── business/
│   ├── calculators/
│   │   ├── CategoryCalculator.java        # Calcula categoría según edad
│   │   └── Top2Filter.java                # Filtra mejores 2 tiempos por atleta/prueba
│   ├── model/
│   │   ├── Alert.java                     # Alerta de control de peso
│   │   ├── Athlete.java                   # Atleta (modelo de negocio)
│   │   ├── Category.java                  # Categoría deportiva
│   │   ├── CronometroEngine.java          # Motor de cronómetro (milis)
│   │   ├── Specialization.java            # Especialización deportiva
│   │   ├── TimeRecord.java                # Registro de tiempo cronometrado
│   │   ├── TrainingSession.java           # Sesión de entrenamiento
│   │   └── User.java                      # Usuario del sistema
│   ├── services/
│   │   ├── AlertService.java             # Alertas de control físico (sin competencias)
│   │   ├── AthleteService.java           # CRUD atletas + registro con tutor + CRUD categorías
│   │   ├── AuthService.java              # Autenticación (login/registro)
│   │   ├── PlanillaService.java          # Planilla de contingencia
│   │   ├── RegistroFisicoService.java    # Historial peso/estatura con update/delete
│   │   ├── SpecializationService.java    # CRUD completo de especializaciones
│   │   ├── TimingService.java            # Cronometraje y mejores tiempos con update/delete
│   │   └── TrainingSessionService.java   # Entrenamientos del calendario
│   └── validators/
│       └── AthleteValidator.java         # Validaciones de campos
├── data/
│   ├── dao/
│   │   ├── interfaces (8): AlertaControlDao, AthleteDao, AtletaEspecializacionDao,
│   │   │   CategoriaDao, EspecializacionDao, PlanEntrenamientoDao,
│   │   │   PlanillaContingenciaDao, RegistroFisicoDao, TiempoDao, UsuarioDao
│   │   └── impl/
│   │       └── SQLite*Dao.java (implementaciones SQLite de cada DAO)
│   ├── database/
│   │   ├── DatabaseHelper.java           # SQLiteOpenHelper (creación + seed data + migraciones)
│   │   └── DatabaseManager.java          # Singleton de conexión
│   ├── model/
│   │   ├── AlertaControlEntity.java
│   │   ├── AthleteEntity.java
│   │   ├── AtletaEspecializacionEntity.java
│   │   ├── CategoriaEntity.java
│   │   ├── EspecializacionEntity.java
│   │   ├── PlanEntrenamientoEntity.java
│   │   ├── PlanillaContingenciaEntity.java
│   │   ├── RegistroFisicoEntity.java
│   │   ├── TiempoEntity.java
│   │   └── UsuarioEntity.java
│   └── session/
│       └── SessionManager.java           # SharedPreferences para sesión
└── ui/
    ├── activities/
    │   ├── AthleteRegistrationActivity.java  # Registro de atleta
    │   ├── DashboardActivity.java            # Actividad principal con navegación
    │   ├── LoginActivity.java                # Inicio de sesión
    │   ├── MainActivity.java                 # Actividad base (herencia)
    │   └── RegistrationActivity.java         # Registro de usuario
    └── fragments/
        ├── AthleteDetailFragment.java        # Detalle del atleta (CRUD completo)
        ├── AthleteListFragment.java          # Lista de atletas con búsqueda
        ├── CalendarFragment.java             # Calendario de entrenamientos
        ├── HomeFragment.java                 # Dashboard / inicio
        ├── MultiLaneFragment.java            # Cronómetro multicarril (2 carriles)
        ├── PlanillaFragment.java             # Planilla de contingencia
        ├── ProfileFragment.java              # Perfil de usuario
        ├── SpecializationFragment.java       # CRUD completo de especializaciones
        └── StopwatchFragment.java            # Cronómetro simple
```

---

## ESQUEMA DE BASE DE DATOS (SQLite — 10 tablas, DB_VERSION = 6)

### 1. usuarios
| Columna | Tipo | Restricción |
|---|---|---|
| id | INTEGER | PRIMARY KEY AUTOINCREMENT |
| correo | TEXT | UNIQUE NOT NULL |
| contrasena_hash | TEXT | NOT NULL |
| nombre_completo | TEXT | NOT NULL |
| fecha_creacion | TEXT | DEFAULT CURRENT_TIMESTAMP |

### 2. categorias
| Columna | Tipo | Restricción |
|---|---|---|
| id | INTEGER | PRIMARY KEY AUTOINCREMENT |
| nombre | TEXT | NOT NULL |
| edad_min | INTEGER | NOT NULL |
| edad_max | INTEGER | NOT NULL |

**Seed data:** Pre-Infantil (6-10), Menores (11-15), Juvenil (15-17), Mayores (18-34)
**CRUD:** Crear, editar y eliminar categorías desde el detalle del atleta.

### 3. atletas
| Columna | Tipo | Restricción |
|---|---|---|
| id | INTEGER | PRIMARY KEY AUTOINCREMENT |
| usuario_id | INTEGER | REFERENCES usuarios(id) |
| documento | TEXT | UNIQUE NOT NULL |
| nombre | TEXT | NOT NULL |
| edad | INTEGER | NOT NULL |
| peso_inicial_kg | REAL | |
| estatura_inicial_m | REAL | |
| telefono_emergencia | TEXT | (para menores de edad) |
| permiso_adjunto_path | TEXT | (ruta a PDF/foto del permiso) |
| categoria_id | INTEGER | REFERENCES categorias(id) |
| invitacion_categoria_mayor | INTEGER | DEFAULT 0 |
| fecha_inscripcion | TEXT | DEFAULT CURRENT_TIMESTAMP |

### 4. especializaciones
| Columna | Tipo | Restricción |
|---|---|---|
| id | INTEGER | PRIMARY KEY AUTOINCREMENT |
| nombre | TEXT | NOT NULL |
| tipo | TEXT | NOT NULL CHECK(tipo IN ('Velocidad','Potencia','Medio Fondo','Fondo')) |

**Seed data (17 especializaciones):**
- **Velocidad:** 100m Planos, 200m Planos, 400m Planos, 100m Vallas, 110m Vallas, 400m Vallas
- **Potencia:** Salto de Longitud, Salto de Altura, Lanzamiento de Bala, Lanzamiento de Disco, Lanzamiento de Jabalina, Lanzamiento de Martillo
- **Medio Fondo:** 800m, 1500m
- **Fondo:** 3000m, 5000m, 10000m

**CRUD completo:** El entrenador puede crear nuevas especializaciones, editar existentes y eliminarlas desde la interfaz de especializaciones.

### 5. atleta_especializacion
| Columna | Tipo | Restricción |
|---|---|---|
| atleta_id | INTEGER | REFERENCES atletas(id) ON DELETE CASCADE |
| especializacion_id | INTEGER | REFERENCES especializaciones(id) ON DELETE CASCADE |
| PRIMARY KEY (atleta_id, especializacion_id) |

### 6. registros_fisicos
| Columna | Tipo | Restricción |
|---|---|---|
| id | INTEGER | PRIMARY KEY AUTOINCREMENT |
| atleta_id | INTEGER | NOT NULL REFERENCES atletas(id) |
| peso_kg | REAL | NOT NULL |
| estatura_m | REAL | |
| fecha_registro | TEXT | DEFAULT CURRENT_TIMESTAMP |

**Funcionalidad:** Tap para editar, long-press para eliminar un registro físico.

### 7. tiempos
| Columna | Tipo | Restricción |
|---|---|---|
| id | INTEGER | PRIMARY KEY AUTOINCREMENT |
| atleta_id | INTEGER | REFERENCES atletas(id) |
| prueba | TEXT | NOT NULL |
| tiempo_millis | INTEGER | NOT NULL |
| carril | INTEGER | DEFAULT 1 |
| es_top | INTEGER | DEFAULT 0 |
| fecha_registro | TEXT | DEFAULT CURRENT_TIMESTAMP |

**Funcionalidad:** ListView en detalle del atleta, tap para editar, long-press para eliminar.

### 8. alertas_control
| Columna | Tipo | Restricción |
|---|---|---|
| id | INTEGER | PRIMARY KEY AUTOINCREMENT |
| atleta_id | INTEGER | NOT NULL REFERENCES atletas(id) |
| atendida | INTEGER | DEFAULT 0 |
| fecha_creacion | TEXT | DEFAULT CURRENT_TIMESTAMP |

Las alertas verifican si el atleta tiene un registro físico en los últimos 7 días. Si no, genera una alerta automática. Ya no está vinculada a competencias.

### 9. planilla_contingencia
| Columna | Tipo | Restricción |
|---|---|---|
| id | INTEGER | PRIMARY KEY AUTOINCREMENT |
| atleta_id | INTEGER | REFERENCES atletas(id) |
| atleta_nombre | TEXT | NOT NULL |
| prueba | TEXT | NOT NULL |
| tiempo_manual | TEXT | NOT NULL |
| fecha_registro | TEXT | DEFAULT CURRENT_TIMESTAMP |
| sincronizado | INTEGER | DEFAULT 0 |

### 10. planes_entrenamiento
| Columna | Tipo | Restricción |
|---|---|---|
| id | INTEGER | PRIMARY KEY AUTOINCREMENT |
| atleta_id | INTEGER | REFERENCES atletas(id) |
| fecha | TEXT | NOT NULL |
| hora | TEXT | NOT NULL |
| tipo | TEXT | NOT NULL |
| observaciones | TEXT | DEFAULT '' |
| creado_por | INTEGER | REFERENCES usuarios(id) |

---

## DEPENDENCIAS (build.gradle.kts)

- **AppCompat** — Compatibilidad con versiones anteriores de Android
- **Material Components (Material 3)** — Diseño Material Design 3 (MaterialButton, TextInputEditText, MaterialTimePicker, NavigationView, FloatingActionButton)
- **ConstraintLayout** — Layouts flexibles
- **Activity KTX** — Extensiones Kotlin para actividades
- **JUnit / Espresso** — Testing

**Min SDK:** 26 | **Target SDK:** 36 | **Compile SDK:** 36 | **Java:** 11

---

## MÓDULOS FUNCIONALES (HISTORIAS DE USUARIO)

### HU1 — Login
- Pantalla de inicio de sesión con correo y contraseña
- Botón de inicio de sesión con Google (placeholder visual)
- Enlace a registro de nuevo usuario

### HU2 — Registro de Atleta (con distinción menor/mayor de edad)
- Formulario con: documento, nombre, edad, peso inicial, estatura inicial
- Si edad < 18: panel oculto se muestra con:
  - Campo de teléfono de emergencia del tutor
  - Botón "Adjuntar Permiso Firmado" (ACTION_OPEN_DOCUMENT, cualquier tipo de archivo)
  - Botón "Tomar Foto del Permiso" (MediaStore.ACTION_IMAGE_CAPTURE)
  - Validación: no se puede registrar menor sin permiso adjunto
- La edad determina automáticamente la categoría deportiva (CategoryCalculator)

### HU3 — Perfil y Categorización Automática con CRUD de Categorías
- Vista de detalle del atleta con foto de perfil, nombre, documento
- Spinner para cambiar de categoría manualmente
- Botón "Gestionar Categorías" que abre diálogo CRUD (crear/editar/eliminar categorías)
- Cálculo automático de IMC (getIMC())
- Sección de control físico editable (peso, estatura)
- Historial de registros físicos con tap para editar y long-press para eliminar
- Alertas de control de peso (verifica registro físico en últimos 7 días)

### HU4 — Especializaciones Deportivas (CRUD completo)
- Asignación de pruebas deportivas a cada atleta mediante checkboxes
- Cuatro tipos: Velocidad, Potencia, Medio Fondo, Fondo — 17 especializaciones en total
- Botón "+ Agregar" para crear nuevas especializaciones
- Long-press para editar o eliminar especialización existente
- Vista con CheckBoxes agrupadas por tipo deportivo

### HU5 — Calendario de Entrenamientos
- CalendarView para seleccionar fecha
- Lista de entrenamientos del día seleccionado (tarjetas con hora, tipo, atleta, observaciones)
- Diálogo para crear/editar entrenamiento:
  - Selector de hora con **NumberPicker dual** (Hora 0-23, Minuto 0-59)
  - Spinner con tipos de entrenamiento
  - Campo de observaciones
- Long-click para eliminar entrenamiento con confirmación

### HU6 — Cronómetro Simple
- Cronómetro con precisión de milisegundos
- Selector de atleta (AutoCompleteTextView + Spinner vinculados con filtro en tiempo real)
- Botones: Iniciar, Detener, Reiniciar, Guardar tiempo
- Al guardar: registra el tiempo en la tabla `tiempos` y lo añade a la planilla de contingencia

### HU7 — Cronómetro Multicarril (2 carriles)
- Dos cronómetros independientes (Carril A y Carril B)
- Selector de atleta independiente para cada carril
- Botón "Iniciar ambos" para arranque sincronizado
- Botones "Detener A", "Detener B", "Reiniciar"
- Guarda tiempos en `tiempos` y en planilla de contingencia

### HU8 — Planilla de Contingencia
- ListView con registros de: atleta, prueba, tiempo manual
- Formulario inferior para añadir registros manuales (nombre, prueba, tiempo manual)
- Click en registro existente: elimina con confirmación (AlertDialog)
- Botón "Guardar Planilla" (persiste en BD)
- Sincronización con tiempos del cronómetro (los tiempos guardados desde HU6/HU7 se agregan automáticamente)

### HU9 — Alertas de Control de Peso
- Al registrar un atleta, se verifica si tiene control físico en los últimos 7 días
- Si no hay registro reciente, se crea una alerta automática
- Visualización en la tarjeta de perfil del atleta (layout rojo de alerta)
- Marcar alerta como atendida

### HU10 — CRUD Completo de Atletas
- **Lista:** ListView con búsqueda por documento, FAB para agregar
- **Detalle:** Nombre, documento, teléfono, categoría, peso, estatura, historial físico, alertas, tiempos, especializaciones
- **Editar:** Diálogo con campos editables (nombre, documento, teléfono)
- **Eliminar:** Confirmación con AlertDialog → redirección atrás
- **Datos de menor:** Sección "Datos del Tutor" visible solo si es menor de edad (esMenorDeEdad()), muestra teléfono de emergencia y botón "Ver permiso adjunto" que abre el archivo con la app del sistema

### HU11 — Gestión de Usuarios
- Lista de usuarios con búsqueda por nombre o correo
- Filtros: Todos, Entrenadores, Atletas
- Editar nombre y correo
- Resetear contraseña
- Eliminar usuario

---

## DETALLES TÉCNICOS ADICIONALES

### Validaciones (AthleteValidator.java)
- Documento: obligatorio, mínimo 6 dígitos
- Nombre: obligatorio, mínimo 3 caracteres
- Edad: positiva, máximo 120
- Peso: mayor a 0, máximo 300 kg
- Estatura: mayor a 0, máximo 3 m
- Teléfono: obligatorio para menores de edad
- Permiso adjunto: obligatorio para menores de edad

### Arquitectura de Capas
```
UI (Activities/Fragments)
    ↓ Dependencia
Services (Lógica de negocio)
    ↓ Dependencia
DAOs (Acceso a datos)
    ↓ Dependencia
Entities (Modelo de datos)
```

### Patrón Singleton
- `DatabaseManager.getInstance(Context)` — única instancia de conexión SQLite

### Motor de Cronómetro (CronometroEngine.java)
- Basado en `SystemClock.elapsedRealtime()` (precisión de milisegundos)
- Estados: running/stopped
- Formato de visualización: `MM:SS.dd` (minutos, segundos, centésimas)
- Cálculo de elapsed = base + (currentTime - startTime) cuando está corriendo

### Categorización Automática (CategoryCalculator)
- Calcula la categoría según la edad del atleta
- Busca en la tabla `categorias` dónde `edad_min <= edad <= edad_max`

### Filtro de Mejores Tiempos (Top2Filter)
- Para cada atleta + prueba, mantiene los 2 mejores tiempos (menor milisegundos)
- Marca `es_top = 1` en los registros destacados

### Navegación (DashboardActivity)
- BottomNavigationView con 6 pestañas: Inicio, Atletas, Cronómetro, Planilla, Perfil
- FragmentManager para transiciones entre fragments
- Toolbar con navegación hacia atrás

### Seed Data (base de datos precargada)
- 4 categorías: Pre-Infantil (6-10), Menores (11-15), Juvenil (15-17), Mayores (18-34)
- 17 especializaciones: 6 de Velocidad, 6 de Potencia, 2 de Medio Fondo, 3 de Fondo
- 2 usuarios: 'entrenador@club.com' / 'ent123' y 'paulquispechoque2018@gmail.com' / '73149825'

### Historial de Migraciones (DB_VERSION 2 → 6)
- **v2:** Se agrega tabla `planes_entrenamiento`
- **v3:** Se agrega columna `atleta_id` a `planilla_contingencia`
- **v4:** Se recrea tabla `usuarios` con estructura final
- **v5:** Se elimina columna `competencia_id` de `alertas_control`; se insertan nuevas especializaciones (vallas, disco, jabalina, martillo, medio fondo, fondo)
- **v6:** Se corrige CHECK constraint de `especializaciones.tipo` para incluir 'Medio Fondo' y 'Fondo'; se recrea la tabla preservando datos existentes

### Selección de Hora en Calendario
- Reemplazo de MaterialTimePicker (rueda de reloj) por diálogo personalizado con dos NumberPicker
- Hour: 0-23 con formato `%02d`
- Minute: 0-59 con formato `%02d`
- Al aceptar: escribe `HH:mm` en el botón

### Manejo de Menores de Edad
- `Athlete.esMenorDeEdad()`: `return edad < 18`
- En registro: campos extra (teléfono + permiso) con validación obligatoria
- En detalle: sección informativa solo visible para menores, con botón para abrir el permiso adjunto
- Permiso adjunto: cualquier archivo (PDF/JPG/PNG) seleccionado del dispositivo o capturado con cámara
- Los datos persisten en columnas `telefono_emergencia` y `permiso_adjunto_path` de la tabla `atletas`

---

## REFERENCIAS BIBLIOGRÁFICAS RECOMENDADAS (generar en APA 7)

Para incluir en el documento, busca y cita apropiadamente las siguientes referencias:

1. Documentación oficial de Android Developers sobre:
   - Arquitectura de aplicaciones Android (Guide to App Architecture)
   - SQLiteDatabase y SQLiteOpenHelper
   - Material Design 3 (Material Components for Android)
   - Activity y Fragment lifecycle
   - Permisos en tiempo de ejecución

2. Libros/textos académicos sobre:
   - Ingeniería de software: Pressman, R. (2014). *Ingeniería del software: Un enfoque práctico* (7ª ed.). McGraw-Hill.
   - Patrones de diseño: Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). *Design Patterns: Elements of Reusable Object-Oriented Software*. Addison-Wesley.
   - Base de datos: Date, C. J. (2003). *An Introduction to Database Systems* (8th ed.). Addison-Wesley.

3. Estándares:
   - APA 7ª edición: American Psychological Association. (2020). *Publication Manual of the American Psychological Association* (7th ed.).
   - Reglamento de la IAAF (World Athletics) sobre categorías de edad en atletismo

4. Artículos académicos sobre:
   - Aplicaciones móviles para gestión deportiva
   - Control de rendimiento en atletas juveniles
   - Sistemas de cronometraje electrónico en deportes

---

## FORMATO DEL DOCUMENTO

- **Norma:** APA 7ª edición
- **Idioma:** Español
- **Formato de salida:** Word (.docx)
- **Estructura de secciones obligatoria:**
  1. Portada (título, autor, institución, fecha)
  2. Resumen (150-250 palabras) + Palabras clave (3-5)
  3. Introducción (contexto, problema, objetivos)
  4. Marco Teórico (tecnologías, patrones, fundamentos)
  5. Metodología (proceso de desarrollo, herramientas)
  6. Arquitectura del Sistema (capas, patrones, diagramas descriptivos)
  7. Diseño de la Base de Datos (modelo entidad-relación descrito, todas las tablas)
  8. Módulos y Funcionalidades (cada HU explicada con su lógica y UI)
  9. Diseño de Interfaces (describir las pantallas principales)
  10. Conclusiones
  11. Referencias (en formato APA 7)
- **Formato de figuras:** Cada pantalla/UI descrita debe mencionarse como "Figura 1: Pantalla de...", "Figura 2: ..." etc.
- **Formato de tablas:** Cada tabla de BD debe presentarse como "Tabla 1: Estructura de la tabla usuarios", etc.
- **Citas:** Usar citas parentéticas y narrativas APA 7 en todo el texto

---

## INSTRUCCIONES FINALES

Genera el documento Word (.docx) directamente, no un borrador Markdown. El documento debe ser completo, académicamente riguroso, con redacción formal y coherente. Incluye diagramas descriptivos (puedes describirlos textualmente). Asegúrate de que todas las referencias estén correctamente formateadas en APA 7ª edición. Extensión: 25-35 páginas aproximadamente.
