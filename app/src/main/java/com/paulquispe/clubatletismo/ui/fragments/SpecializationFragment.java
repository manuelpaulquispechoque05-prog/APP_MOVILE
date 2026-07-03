package com.paulquispe.clubatletismo.ui.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.paulquispe.clubatletismo.R;
import com.paulquispe.clubatletismo.business.model.Specialization;
import com.paulquispe.clubatletismo.business.services.SpecializationService;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SpecializationFragment extends Fragment {

    private ListView lvEspecializaciones;
    private MaterialButton btnAgregar;

    private SpecializationService specializationService;
    private int athleteId;
    private List<Specialization> allSpecializations;
    private List<Specialization> athleteSpecializations;

    public SpecializationFragment() {
    }

    public void setSpecializationService(SpecializationService service) {
        this.specializationService = service;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_specialization, container, false);
        bindViews(view);

        if (getArguments() != null) {
            athleteId = getArguments().getInt("athleteId", 1);
        }

        btnAgregar.setOnClickListener(v -> showCreateDialog());

        if (specializationService != null) {
            loadData();
        }

        return view;
    }

    private void bindViews(View view) {
        lvEspecializaciones = view.findViewById(R.id.lvEspecializaciones);
        btnAgregar = view.findViewById(R.id.btnAgregarEspecializacion);
    }

    private void loadData() {
        allSpecializations = specializationService.getAllSpecializations();
        athleteSpecializations = specializationService.getSpecializations(athleteId);

        Set<Integer> athleteIds = new HashSet<>();
        for (Specialization s : athleteSpecializations) {
            athleteIds.add(s.getId());
        }

        List<String> items = new ArrayList<>();
        List<Specialization> displayList = new ArrayList<>();

        String lastTipo = "";
        for (Specialization s : allSpecializations) {
            if (!s.getTipo().equals(lastTipo)) {
                lastTipo = s.getTipo();
                items.add("--- " + s.getTipo() + " ---");
                displayList.add(null);
            }
            String checked = athleteIds.contains(s.getId()) ? "\u2611 " : "\u2610 ";
            items.add(checked + s.getNombre());
            displayList.add(s);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, items);
        lvEspecializaciones.setAdapter(adapter);

        lvEspecializaciones.setOnItemClickListener((parent, v, position, id) -> {
            Specialization selected = displayList.get(position);
            if (selected == null) return;

            if (athleteIds.contains(selected.getId())) {
                athleteIds.remove(selected.getId());
            } else {
                athleteIds.add(selected.getId());
            }

            saveAthleteSpecializations(new ArrayList<>(athleteIds));
        });

        lvEspecializaciones.setOnItemLongClickListener((parent, v, position, id) -> {
            Specialization selected = displayList.get(position);
            if (selected == null) return false;

            showEditDeleteDialog(selected);
            return true;
        });
    }

    private void saveAthleteSpecializations(List<Integer> selectedIds) {
        if (specializationService == null) return;
        specializationService.assignSpecializations(athleteId, selectedIds);
        loadData();
    }

    private void showCreateDialog() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 24);

        EditText etNombre = new EditText(requireContext());
        etNombre.setHint("Nombre de la disciplina");
        layout.addView(etNombre);

        Spinner spinnerTipo = new Spinner(requireContext());
        ArrayAdapter<String> tipoAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item,
                new String[]{"Velocidad", "Potencia", "Medio Fondo", "Fondo"});
        tipoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTipo.setAdapter(tipoAdapter);
        layout.addView(spinnerTipo);

        new AlertDialog.Builder(requireContext())
                .setTitle("Nueva Especializaci\u00f3n")
                .setView(layout)
                .setPositiveButton("Crear", (dialog, which) -> {
                    String nombre = etNombre.getText().toString().trim();
                    String tipo = (String) spinnerTipo.getSelectedItem();
                    if (nombre.isEmpty()) {
                        Toast.makeText(getContext(), "Ingrese un nombre", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    specializationService.createSpecialization(nombre, tipo);
                    Toast.makeText(getContext(), "Especializaci\u00f3n creada", Toast.LENGTH_SHORT).show();
                    loadData();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void showEditDeleteDialog(Specialization spec) {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 24);

        EditText etNombre = new EditText(requireContext());
        etNombre.setHint("Nombre");
        etNombre.setText(spec.getNombre());
        layout.addView(etNombre);

        Spinner spinnerTipo = new Spinner(requireContext());
        ArrayAdapter<String> tipoAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item,
                new String[]{"Velocidad", "Potencia", "Medio Fondo", "Fondo"});
        tipoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTipo.setAdapter(tipoAdapter);
        String[] tipos = {"Velocidad", "Potencia", "Medio Fondo", "Fondo"};
        for (int i = 0; i < tipos.length; i++) {
            if (tipos[i].equals(spec.getTipo())) {
                spinnerTipo.setSelection(i);
                break;
            }
        }
        layout.addView(spinnerTipo);

        new AlertDialog.Builder(requireContext())
                .setTitle("Editar Especializaci\u00f3n")
                .setView(layout)
                .setPositiveButton("Guardar", (dialog, which) -> {
                    String nombre = etNombre.getText().toString().trim();
                    String tipo = (String) spinnerTipo.getSelectedItem();
                    if (nombre.isEmpty()) {
                        Toast.makeText(getContext(), "Ingrese un nombre", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    specializationService.updateSpecialization(spec.getId(), nombre, tipo);
                    Toast.makeText(getContext(), "Especializaci\u00f3n actualizada", Toast.LENGTH_SHORT).show();
                    loadData();
                })
                .setNegativeButton("Cancelar", null)
                .setNeutralButton("Eliminar", (dialog, which) -> {
                    new AlertDialog.Builder(requireContext())
                            .setTitle("Eliminar Especializaci\u00f3n")
                            .setMessage("\u00bfEliminar " + spec.getNombre() + "?")
                            .setPositiveButton("Eliminar", (d, w) -> {
                                specializationService.deleteSpecialization(spec.getId());
                                Toast.makeText(getContext(), "Especializaci\u00f3n eliminada", Toast.LENGTH_SHORT).show();
                                loadData();
                            })
                            .setNegativeButton("Cancelar", null)
                            .show();
                })
                .show();
    }
}
