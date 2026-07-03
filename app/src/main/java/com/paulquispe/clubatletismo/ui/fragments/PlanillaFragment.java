package com.paulquispe.clubatletismo.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.paulquispe.clubatletismo.R;
import com.paulquispe.clubatletismo.business.model.PlanillaRow;
import com.paulquispe.clubatletismo.business.services.PlanillaService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlanillaFragment extends Fragment {

    private MaterialButton btnAtras;
    private ListView lvHistorial;

    private PlanillaService planillaService;
    private int selectedAthleteId = -1;

    public PlanillaFragment() {
    }

    public void setPlanillaService(PlanillaService planillaService) {
        this.planillaService = planillaService;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_planilla, container, false);
        bindViews(view);

        setupListeners();

        if (planillaService != null && selectedAthleteId <= 0) {
            List<PlanillaRow> allRows = planillaService.getAllRows();
            showAthleteList(allRows);
        }

        return view;
    }

    private void bindViews(View view) {
        btnAtras = view.findViewById(R.id.btnAtras);
        lvHistorial = view.findViewById(R.id.lvHistorial);
    }

    private void setupListeners() {
        btnAtras.setOnClickListener(v -> {
            selectedAthleteId = -1;
            List<PlanillaRow> allRows = planillaService.getAllRows();
            showAthleteList(allRows);
        });
    }

    private void showAthleteList(List<PlanillaRow> allRows) {
        Map<Integer, List<PlanillaRow>> grouped = new HashMap<>();

        for (PlanillaRow row : allRows) {
            if (row.getAtletaId() <= 0) continue;
            List<PlanillaRow> list = grouped.get(row.getAtletaId());
            if (list == null) {
                list = new ArrayList<>();
                grouped.put(row.getAtletaId(), list);
            }
            list.add(row);
        }

        List<Integer> athleteIdsList = new ArrayList<>();
        List<String> items = new ArrayList<>();

        for (Map.Entry<Integer, List<PlanillaRow>> entry : grouped.entrySet()) {
            List<PlanillaRow> records = entry.getValue();
            String name = records.get(0).getAtletaNombre();
            int count = records.size();
            String label = name + " \u2014 " + count + " registro" + (count > 1 ? "s" : "");
            items.add(label);
            athleteIdsList.add(entry.getKey());
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, items);
        lvHistorial.setAdapter(adapter);

        lvHistorial.setOnItemClickListener((parent, view, position, id) -> {
            selectedAthleteId = athleteIdsList.get(position);
            List<PlanillaRow> all = planillaService.getAllRows();
            showAthleteRecords(all);
        });

        btnAtras.setVisibility(View.GONE);
    }

    private void showAthleteRecords(List<PlanillaRow> allRows) {
        List<PlanillaRow> athleteRows = new ArrayList<>();
        for (PlanillaRow row : allRows) {
            if (row.getAtletaId() == selectedAthleteId) {
                athleteRows.add(row);
            }
        }

        Collections.sort(athleteRows, new Comparator<PlanillaRow>() {
            @Override
            public int compare(PlanillaRow a, PlanillaRow b) {
                return parseTimeToMillis(a.getTiempoManual()) - parseTimeToMillis(b.getTiempoManual());
            }
        });

        List<String> items = new ArrayList<>();

        int count = 0;
        for (PlanillaRow row : athleteRows) {
            String fecha = row.getFechaRegistro() != null ? row.getFechaRegistro() : "";
            String prefix;
            if (count == 0) {
                prefix = getString(R.string.planilla_mejor_1);
            } else if (count == 1) {
                prefix = getString(R.string.planilla_mejor_2);
            } else {
                prefix = "";
            }
            items.add(prefix + "  " + row.getPrueba() + "  |  " + row.getTiempoManual() + "  |  " + fecha);
            count++;
        }

        if (items.isEmpty()) {
            items.add(getString(R.string.planilla_sin_registros));
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1, items);
        lvHistorial.setAdapter(adapter);

        lvHistorial.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= athleteRows.size()) return;
            PlanillaRow selected = athleteRows.get(position);
            new AlertDialog.Builder(requireContext())
                    .setTitle(selected.getPrueba() + " - " + selected.getTiempoManual())
                    .setMessage(getString(R.string.calendar_delete_confirm))
                    .setPositiveButton(R.string.calendar_btn_eliminar, (d, w) -> {
                        planillaService.deleteRow(selected.getId());
                        showAthleteRecords(planillaService.getAllRows());
                    })
                    .setNegativeButton(R.string.calendar_btn_cancelar, null)
                    .show();
        });

        btnAtras.setVisibility(View.VISIBLE);
    }

    private int parseTimeToMillis(String tiempo) {
        try {
            String[] parts = tiempo.split("[:.]");
            int minutes = Integer.parseInt(parts[0]);
            int seconds = Integer.parseInt(parts[1]);
            int centis = Integer.parseInt(parts[2]);
            return minutes * 60000 + seconds * 1000 + centis * 10;
        } catch (Exception e) {
            return Integer.MAX_VALUE;
        }
    }
}
