package com.paulquispe.clubatletismo.ui.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.paulquispe.clubatletismo.R;
import com.paulquispe.clubatletismo.business.model.Alert;
import com.paulquispe.clubatletismo.business.model.Athlete;
import com.paulquispe.clubatletismo.business.model.Category;
import com.paulquispe.clubatletismo.business.services.AlertService;
import com.paulquispe.clubatletismo.business.services.AthleteService;
import com.paulquispe.clubatletismo.business.services.RegistroFisicoService;
import com.paulquispe.clubatletismo.business.services.TimingService;
import com.paulquispe.clubatletismo.business.model.TimeRecord;
import com.paulquispe.clubatletismo.data.dao.impl.SQLiteRegistroFisicoDao;
import com.paulquispe.clubatletismo.data.dao.impl.SQLiteTiempoDao;
import com.paulquispe.clubatletismo.data.database.DatabaseManager;
import com.paulquispe.clubatletismo.data.model.RegistroFisicoEntity;
import com.paulquispe.clubatletismo.ui.activities.DashboardActivity;

import java.util.ArrayList;
import java.util.List;

public class AthleteDetailFragment extends Fragment {

    private Spinner spinnerCategoria;
    private View layoutAlertaControlPeso;
    private TextView tvNombreAtleta;
    private TextView tvDocumentoAtleta;
    private TextView tvTelefonoAtleta;
    private TextView tvAlertaControlPeso;
    private MaterialButton btnIrEspecializaciones;
    private MaterialButton btnGestionarCategorias;
    private TextInputEditText etPesoAtleta;
    private TextInputEditText etEstaturaAtleta;
    private MaterialButton btnGuardarFisico;
    private ListView lvHistorialFisico;
    private ListView lvHistorialTiempos;

    private View layoutMinorInfo;
    private TextView tvTelefonoEmergenciaDisplay;
    private MaterialButton btnVerPermiso;
    private MaterialButton btnEditarAtleta;
    private MaterialButton btnEliminarAtleta;

    private AthleteService athleteService;
    private AlertService alertService;
    private RegistroFisicoService registroFisicoService;
    private TimingService timingService;
    private Athlete currentAthlete;
    private int athleteId;
    private List<Category> categories;
    private boolean spinnerInitializing = true;
    private List<RegistroFisicoEntity> historialFisicoList;

    public AthleteDetailFragment() {
    }

    public void setAthleteService(AthleteService athleteService) {
        this.athleteService = athleteService;
    }

    public void setAlertService(AlertService alertService) {
        this.alertService = alertService;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_athlete_detail, container, false);
        bindViews(view);

        if (getArguments() != null) {
            athleteId = getArguments().getInt("athleteId", -1);
        }

        registroFisicoService = new RegistroFisicoService(
                new SQLiteRegistroFisicoDao(DatabaseManager.getInstance(requireContext())));

        timingService = new TimingService(
                new SQLiteTiempoDao(DatabaseManager.getInstance(requireContext())),
                null);

        if (athleteService != null && athleteId > 0) {
            categories = athleteService.getAllCategories();
            loadAthlete();
        }

        btnGuardarFisico.setOnClickListener(v -> guardarFisico());
        btnEditarAtleta.setOnClickListener(v -> showEditDialog());
        btnEliminarAtleta.setOnClickListener(v -> confirmDeleteAthlete());
        btnVerPermiso.setOnClickListener(v -> openPermiso());
        btnGestionarCategorias.setOnClickListener(v -> showCategoryManagementDialog());

        return view;
    }

    private void bindViews(View view) {
        tvNombreAtleta = view.findViewById(R.id.tvNombreAtleta);
        tvDocumentoAtleta = view.findViewById(R.id.tvDocumentoAtleta);
        tvTelefonoAtleta = view.findViewById(R.id.tvTelefonoAtleta);
        spinnerCategoria = view.findViewById(R.id.spinnerCategoria);
        layoutAlertaControlPeso = view.findViewById(R.id.layoutAlertaControlPeso);
        tvAlertaControlPeso = view.findViewById(R.id.tvAlertaControlPeso);
        btnIrEspecializaciones = view.findViewById(R.id.btnIrEspecializaciones);
        btnGestionarCategorias = view.findViewById(R.id.btnGestionarCategorias);
        etPesoAtleta = view.findViewById(R.id.etPesoAtleta);
        etEstaturaAtleta = view.findViewById(R.id.etEstaturaAtleta);
        btnGuardarFisico = view.findViewById(R.id.btnGuardarFisico);
        lvHistorialFisico = view.findViewById(R.id.lvHistorialFisico);
        lvHistorialTiempos = view.findViewById(R.id.lvHistorialTiempos);
        layoutMinorInfo = view.findViewById(R.id.layoutMinorInfo);
        tvTelefonoEmergenciaDisplay = view.findViewById(R.id.tvTelefonoEmergenciaDisplay);
        btnVerPermiso = view.findViewById(R.id.btnVerPermiso);
        btnEditarAtleta = view.findViewById(R.id.btnEditarAtleta);
        btnEliminarAtleta = view.findViewById(R.id.btnEliminarAtleta);
    }

    private void loadAthlete() {
        currentAthlete = athleteService.findById(athleteId);

        if (currentAthlete != null) {
            tvNombreAtleta.setText(currentAthlete.getNombre());
            tvDocumentoAtleta.setText(getString(R.string.athlete_detail_doc_prefix) + " " + currentAthlete.getDocumento());

            String telefono = currentAthlete.getTelefonoEmergencia();
            if (telefono != null && !telefono.isEmpty()) {
                tvTelefonoAtleta.setText("\u260E " + telefono);
                tvTelefonoAtleta.setVisibility(View.VISIBLE);
            } else {
                tvTelefonoAtleta.setVisibility(View.GONE);
            }

            setupSpinner();
            etPesoAtleta.setText(String.valueOf(currentAthlete.getPesoInicialKg()));
            etEstaturaAtleta.setText(String.valueOf(currentAthlete.getEstaturaInicialM()));
            if (alertService != null) {
                alertService.checkAndCreateAlert(currentAthlete.getId());
                checkAlerts();
            }
            cargarHistorialFisico();
            cargarHistorialTiempos();

            if (currentAthlete.esMenorDeEdad()) {
                String telefonoEmergencia = currentAthlete.getTelefonoEmergencia();
                tvTelefonoEmergenciaDisplay.setText("\u260E " +
                        (telefonoEmergencia != null && !telefonoEmergencia.isEmpty()
                                ? telefonoEmergencia : getString(R.string.athlete_sin_telefono)));
                layoutMinorInfo.setVisibility(View.VISIBLE);
            } else {
                layoutMinorInfo.setVisibility(View.GONE);
            }
        }

        btnIrEspecializaciones.setOnClickListener(v -> {
            if (currentAthlete != null && getActivity() instanceof DashboardActivity) {
                ((DashboardActivity) getActivity()).loadSpecializationFragment(currentAthlete.getId());
            }
        });
    }

    private void setupSpinner() {
        String[] displayNames = new String[categories.size() + 1];
        displayNames[0] = "Seleccionar categoria";
        for (int i = 0; i < categories.size(); i++) {
            displayNames[i + 1] = categories.get(i).getNombre();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, displayNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoria.setAdapter(adapter);

        if (currentAthlete != null && currentAthlete.getCategoriaNombre() != null) {
            for (int i = 0; i < categories.size(); i++) {
                if (categories.get(i).getNombre().equals(currentAthlete.getCategoriaNombre())) {
                    spinnerCategoria.setSelection(i + 1);
                    break;
                }
            }
        }

        spinnerCategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (spinnerInitializing) {
                    spinnerInitializing = false;
                    return;
                }
                if (currentAthlete == null || position == 0) return;
                Category selected = categories.get(position - 1);
                athleteService.updateCategoria(currentAthlete.getId(), selected.getId());
                currentAthlete.setCategoriaNombre(selected.getNombre());
                Toast.makeText(getContext(), getString(R.string.athlete_detail_categoria_actualizada) + ": " + selected.getNombre(),
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void guardarFisico() {
        if (currentAthlete == null) return;
        try {
            double peso = Double.parseDouble(etPesoAtleta.getText().toString().trim());
            double estatura = Double.parseDouble(etEstaturaAtleta.getText().toString().trim());
            athleteService.updateFisico(currentAthlete.getId(), peso, estatura);
            registroFisicoService.save(currentAthlete.getId(), peso, estatura);
            currentAthlete.setPesoInicialKg(peso);
            currentAthlete.setEstaturaInicialM(estatura);
            Toast.makeText(getContext(), R.string.athlete_detail_fisico_guardado, Toast.LENGTH_SHORT).show();
            cargarHistorialFisico();
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), R.string.athlete_detail_error_numeros, Toast.LENGTH_SHORT).show();
        }
    }

    private void cargarHistorialFisico() {
        if (currentAthlete == null || registroFisicoService == null || athleteId <= 0) return;

        historialFisicoList = registroFisicoService.getHistory(currentAthlete.getId());
        List<String> items = new ArrayList<>();
        for (RegistroFisicoEntity r : historialFisicoList) {
            String fecha = r.getFechaRegistro() != null ? r.getFechaRegistro() : "";
            String estatura = r.getEstaturaM() != null ? String.format("%.2f", r.getEstaturaM()) : "N/A";
            items.add(fecha + "  |  " + String.format("%.2f", r.getPesoKg()) + " kg  |  " + estatura + " m");
        }

        if (items.isEmpty()) {
            items.add("Sin registros f\u00edsicos");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, items);
        lvHistorialFisico.setAdapter(adapter);

        lvHistorialFisico.setOnItemClickListener((parent, view, position, id) -> {
            if (historialFisicoList != null && position < historialFisicoList.size()) {
                showEditFisicoDialog(historialFisicoList.get(position));
            }
        });

        lvHistorialFisico.setOnItemLongClickListener((parent, view, position, id) -> {
            if (historialFisicoList != null && position < historialFisicoList.size()) {
                confirmDeleteFisico(historialFisicoList.get(position));
                return true;
            }
            return false;
        });
    }

    private void showEditFisicoDialog(RegistroFisicoEntity record) {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 24);

        EditText etPeso = new EditText(requireContext());
        etPeso.setHint("Peso (kg)");
        etPeso.setText(String.valueOf(record.getPesoKg()));
        etPeso.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etPeso);

        EditText etEstatura = new EditText(requireContext());
        etEstatura.setHint("Estatura (m)");
        etEstatura.setText(record.getEstaturaM() != null ? String.valueOf(record.getEstaturaM()) : "");
        etEstatura.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etEstatura);

        new AlertDialog.Builder(requireContext())
                .setTitle("Editar Registro F\u00edsico")
                .setView(layout)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    try {
                        double peso = Double.parseDouble(etPeso.getText().toString().trim());
                        Double estatura = etEstatura.getText().toString().trim().isEmpty() ? null :
                                Double.parseDouble(etEstatura.getText().toString().trim());
                        registroFisicoService.updateRecord(record.getId(), peso, estatura);
                        Toast.makeText(getContext(), "Registro actualizado", Toast.LENGTH_SHORT).show();
                        cargarHistorialFisico();
                    } catch (NumberFormatException e) {
                        Toast.makeText(getContext(), "Ingrese valores v\u00e1lidos", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void confirmDeleteFisico(RegistroFisicoEntity record) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Eliminar Registro")
                .setMessage("\u00bfEliminar este registro f\u00edsico?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    registroFisicoService.deleteRecord(record.getId());
                    Toast.makeText(getContext(), "Registro eliminado", Toast.LENGTH_SHORT).show();
                    cargarHistorialFisico();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void cargarHistorialTiempos() {
        if (currentAthlete == null || timingService == null) return;

        List<TimeRecord> tiempos = timingService.getTimesByAtleta(currentAthlete.getId());
        List<String> items = new ArrayList<>();
        List<TimeRecord> tiemposFinal = tiempos;

        for (TimeRecord t : tiempos) {
            String fecha = t.getFechaRegistro() != null ? t.getFechaRegistro() : "";
            String tiempo = String.format("%02d:%02d.%02d",
                    t.getTiempoMillis() / 60000,
                    (t.getTiempoMillis() % 60000) / 1000,
                    (t.getTiempoMillis() % 1000) / 10);
            items.add(t.getPrueba() + "  |  " + tiempo + "  |  " + fecha);
        }

        if (items.isEmpty()) {
            items.add("Sin tiempos registrados");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, items);
        lvHistorialTiempos.setAdapter(adapter);

        lvHistorialTiempos.setOnItemClickListener((parent, view, position, id) -> {
            if (tiemposFinal != null && position < tiemposFinal.size()) {
                showEditTimeDialog(tiemposFinal.get(position));
            }
        });

        lvHistorialTiempos.setOnItemLongClickListener((parent, view, position, id) -> {
            if (tiemposFinal != null && position < tiemposFinal.size()) {
                confirmDeleteTime(tiemposFinal.get(position));
                return true;
            }
            return false;
        });
    }

    private void showEditTimeDialog(TimeRecord record) {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 24);

        EditText etPrueba = new EditText(requireContext());
        etPrueba.setHint("Prueba");
        etPrueba.setText(record.getPrueba());
        layout.addView(etPrueba);

        long millis = record.getTiempoMillis();
        int minutos = (int) (millis / 60000);
        int segundos = (int) ((millis % 60000) / 1000);
        int centesimas = (int) ((millis % 1000) / 10);

        EditText etMinutos = new EditText(requireContext());
        etMinutos.setHint("Minutos");
        etMinutos.setText(String.valueOf(minutos));
        etMinutos.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etMinutos);

        EditText etSegundos = new EditText(requireContext());
        etSegundos.setHint("Segundos");
        etSegundos.setText(String.valueOf(segundos));
        etSegundos.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etSegundos);

        EditText etCentesimas = new EditText(requireContext());
        etCentesimas.setHint("Cent\u00e9simas");
        etCentesimas.setText(String.valueOf(centesimas));
        etCentesimas.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etCentesimas);

        new AlertDialog.Builder(requireContext())
                .setTitle("Editar Tiempo")
                .setView(layout)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    try {
                        String prueba = etPrueba.getText().toString().trim();
                        int min = Integer.parseInt(etMinutos.getText().toString().trim());
                        int seg = Integer.parseInt(etSegundos.getText().toString().trim());
                        int cent = Integer.parseInt(etCentesimas.getText().toString().trim());
                        long newMillis = min * 60000L + seg * 1000L + cent * 10L;
                        timingService.updateTime(record.getId(), prueba, newMillis);
                        Toast.makeText(getContext(), "Tiempo actualizado", Toast.LENGTH_SHORT).show();
                        cargarHistorialTiempos();
                    } catch (NumberFormatException e) {
                        Toast.makeText(getContext(), "Ingrese valores v\u00e1lidos", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void confirmDeleteTime(TimeRecord record) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Eliminar Tiempo")
                .setMessage("\u00bfEliminar este tiempo?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    timingService.deleteTime(record.getId());
                    Toast.makeText(getContext(), "Tiempo eliminado", Toast.LENGTH_SHORT).show();
                    cargarHistorialTiempos();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void checkAlerts() {
        if (alertService != null && currentAthlete != null) {
            List<Alert> alerts = alertService.getPendingAlerts(currentAthlete.getId());
            if (!alerts.isEmpty()) {
                tvAlertaControlPeso.setText("Control de peso pendiente");
                layoutAlertaControlPeso.setVisibility(View.VISIBLE);
            } else {
                layoutAlertaControlPeso.setVisibility(View.GONE);
            }
        }
    }

    private void showCategoryManagementDialog() {
        List<Category> cats = athleteService.getAllCategories();
        String[] nombres = new String[cats.size()];
        for (int i = 0; i < cats.size(); i++) {
            nombres[i] = cats.get(i).getNombre() + " (" + cats.get(i).getEdadMin() + "-" + cats.get(i).getEdadMax() + " a\u00f1os)";
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Gestionar Categor\u00edas")
                .setItems(nombres, (dialog, which) -> {
                    Category selected = cats.get(which);
                    showEditCategoryDialog(selected);
                })
                .setPositiveButton("Agregar", (dialog, which) -> showCreateCategoryDialog())
                .setNegativeButton("Cerrar", null)
                .show();
    }

    private void showCreateCategoryDialog() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 24);

        EditText etNombre = new EditText(requireContext());
        etNombre.setHint("Nombre");
        layout.addView(etNombre);

        EditText etEdadMin = new EditText(requireContext());
        etEdadMin.setHint("Edad m\u00ednima");
        etEdadMin.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etEdadMin);

        EditText etEdadMax = new EditText(requireContext());
        etEdadMax.setHint("Edad m\u00e1xima");
        etEdadMax.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etEdadMax);

        new AlertDialog.Builder(requireContext())
                .setTitle("Nueva Categor\u00eda")
                .setView(layout)
                .setPositiveButton("Crear", (dialog, which) -> {
                    String nombre = etNombre.getText().toString().trim();
                    String minStr = etEdadMin.getText().toString().trim();
                    String maxStr = etEdadMax.getText().toString().trim();
                    if (nombre.isEmpty() || minStr.isEmpty() || maxStr.isEmpty()) {
                        Toast.makeText(getContext(), "Complete todos los campos", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        int edadMin = Integer.parseInt(minStr);
                        int edadMax = Integer.parseInt(maxStr);
                        athleteService.createCategory(nombre, edadMin, edadMax);
                        Toast.makeText(getContext(), "Categor\u00eda creada", Toast.LENGTH_SHORT).show();
                        categories = athleteService.getAllCategories();
                        spinnerInitializing = true;
                        setupSpinner();
                    } catch (NumberFormatException e) {
                        Toast.makeText(getContext(), "Edades inv\u00e1lidas", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void showEditCategoryDialog(Category category) {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 24);

        EditText etNombre = new EditText(requireContext());
        etNombre.setHint("Nombre");
        etNombre.setText(category.getNombre());
        layout.addView(etNombre);

        EditText etEdadMin = new EditText(requireContext());
        etEdadMin.setHint("Edad m\u00ednima");
        etEdadMin.setText(String.valueOf(category.getEdadMin()));
        etEdadMin.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etEdadMin);

        EditText etEdadMax = new EditText(requireContext());
        etEdadMax.setHint("Edad m\u00e1xima");
        etEdadMax.setText(String.valueOf(category.getEdadMax()));
        etEdadMax.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etEdadMax);

        new AlertDialog.Builder(requireContext())
                .setTitle("Editar Categor\u00eda")
                .setView(layout)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String nombre = etNombre.getText().toString().trim();
                    String minStr = etEdadMin.getText().toString().trim();
                    String maxStr = etEdadMax.getText().toString().trim();
                    if (nombre.isEmpty() || minStr.isEmpty() || maxStr.isEmpty()) {
                        Toast.makeText(getContext(), "Complete todos los campos", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        athleteService.updateCategory(category.getId(), nombre,
                                Integer.parseInt(minStr), Integer.parseInt(maxStr));
                        Toast.makeText(getContext(), "Categor\u00eda actualizada", Toast.LENGTH_SHORT).show();
                        categories = athleteService.getAllCategories();
                        spinnerInitializing = true;
                        setupSpinner();
                    } catch (NumberFormatException e) {
                        Toast.makeText(getContext(), "Edades inv\u00e1lidas", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .setNeutralButton("Eliminar", (dialog, which) -> {
                    new AlertDialog.Builder(requireContext())
                            .setTitle("Eliminar Categor\u00eda")
                            .setMessage("\u00bfEliminar " + category.getNombre() + "?")
                            .setPositiveButton("Eliminar", (d, w) -> {
                                athleteService.deleteCategory(category.getId());
                                Toast.makeText(getContext(), "Categor\u00eda eliminada", Toast.LENGTH_SHORT).show();
                                categories = athleteService.getAllCategories();
                                spinnerInitializing = true;
                                setupSpinner();
                            })
                            .setNegativeButton("Cancelar", null)
                            .show();
                })
                .show();
    }

    private void showEditDialog() {
        if (currentAthlete == null) return;

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 24);

        EditText etNombre = new EditText(requireContext());
        etNombre.setHint(getString(R.string.hint_nombre));
        etNombre.setText(currentAthlete.getNombre());
        layout.addView(etNombre);

        EditText etDocumento = new EditText(requireContext());
        etDocumento.setHint(getString(R.string.hint_documento));
        etDocumento.setText(currentAthlete.getDocumento());
        etDocumento.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        layout.addView(etDocumento);

        EditText etTelefono = new EditText(requireContext());
        etTelefono.setHint(getString(R.string.hint_telefono));
        String tel = currentAthlete.getTelefonoEmergencia();
        if (tel != null && !tel.isEmpty()) {
            etTelefono.setText(tel);
        }
        etTelefono.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        layout.addView(etTelefono);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.athlete_detail_edit_title)
                .setView(layout)
                .setPositiveButton(R.string.btn_guardar_cambios, (dialog, which) -> {
                    String nombre = etNombre.getText().toString().trim();
                    String documento = etDocumento.getText().toString().trim();
                    String telefono = etTelefono.getText().toString().trim();
                    if (nombre.isEmpty() || documento.isEmpty()) {
                        Toast.makeText(getContext(), R.string.athlete_reg_campos_obligatorios, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        athleteService.updateAthlete(currentAthlete.getId(), nombre, documento,
                                telefono.isEmpty() ? null : telefono);
                        Toast.makeText(getContext(), R.string.athlete_detail_edit_success, Toast.LENGTH_SHORT).show();
                        loadAthlete();
                    } catch (IllegalArgumentException e) {
                        Toast.makeText(getContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.btn_cancelar, null)
                .show();
    }

    private void confirmDeleteAthlete() {
        if (currentAthlete == null) return;
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.athlete_detail_delete_title)
                .setMessage(String.format(getString(R.string.athlete_detail_delete_msg), currentAthlete.getNombre()))
                .setPositiveButton(R.string.btn_eliminar_atleta, (dialog, which) -> {
                    athleteService.deleteAthlete(currentAthlete.getId());
                    Toast.makeText(getContext(), R.string.athlete_detail_delete_success, Toast.LENGTH_SHORT).show();
                    if (getActivity() != null) {
                        getActivity().onBackPressed();
                    }
                })
                .setNegativeButton(R.string.btn_cancelar, null)
                .show();
    }

    private void openPermiso() {
        if (currentAthlete == null) return;
        String path = currentAthlete.getPermisoAdjuntoPath();
        if (path == null || path.isEmpty()) {
            Toast.makeText(getContext(), R.string.athlete_permiso_no_disponible, Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(Uri.parse(path), "*/*");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(getContext(), R.string.athlete_permiso_no_disponible, Toast.LENGTH_SHORT).show();
        }
    }
}
