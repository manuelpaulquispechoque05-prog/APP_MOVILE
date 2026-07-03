package com.paulquispe.clubatletismo.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.paulquispe.clubatletismo.R;
import com.paulquispe.clubatletismo.business.model.Athlete;
import com.paulquispe.clubatletismo.business.services.AthleteService;
import com.paulquispe.clubatletismo.ui.activities.AthleteRegistrationActivity;
import com.paulquispe.clubatletismo.ui.activities.DashboardActivity;

import java.util.List;

public class AthleteListFragment extends Fragment {

    private TextInputEditText etBuscarNombre;
    private ListView lvAtletas;
    private FloatingActionButton fabAgregarAtleta;

    private AthleteService athleteService;
    private List<Athlete> currentList;

    public AthleteListFragment() {
    }

    public void setAthleteService(AthleteService athleteService) {
        this.athleteService = athleteService;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_athlete_list, container, false);
        bindViews(view);

        if (athleteService != null) {
            loadAllAthletes();
        }

        etBuscarNombre.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    loadAllAthletes();
                } else {
                    currentList = athleteService.searchByNombre(query);
                    updateList();
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        lvAtletas.setOnItemClickListener((parent, view1, position, id) -> {
            Athlete athlete = currentList.get(position);
            if (getActivity() instanceof DashboardActivity) {
                ((DashboardActivity) getActivity()).navigateToAthleteDetail(athlete.getId());
            }
        });

        fabAgregarAtleta.setOnClickListener(v -> {
            startActivity(new Intent(getActivity(), AthleteRegistrationActivity.class));
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (athleteService != null) {
            loadAllAthletes();
        }
    }

    private void bindViews(View view) {
        etBuscarNombre = view.findViewById(R.id.etBuscarNombre);
        lvAtletas = view.findViewById(R.id.lvAtletas);
        fabAgregarAtleta = view.findViewById(R.id.fabAgregarAtleta);
    }

    private void loadAllAthletes() {
        currentList = athleteService.findAll();
        updateList();
    }

    private void updateList() {
        String[] items = new String[currentList.size()];
        for (int i = 0; i < currentList.size(); i++) {
            Athlete a = currentList.get(i);
            items[i] = a.getNombre() + "\nDoc: " + a.getDocumento() + " | " + a.getCategoriaNombre();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_list_item_2,
                android.R.id.text1, items) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View row = super.getView(position, convertView, parent);
                TextView text1 = row.findViewById(android.R.id.text1);
                TextView text2 = row.findViewById(android.R.id.text2);
                Athlete a = currentList.get(position);
                text1.setText(a.getNombre());
                text1.setTextSize(16);
                text2.setText("Doc: " + a.getDocumento() + " | " + a.getCategoriaNombre());
                return row;
            }
        };

        lvAtletas.setAdapter(adapter);

        if (currentList.isEmpty()) {
            Toast.makeText(getContext(), R.string.athlete_list_empty, Toast.LENGTH_SHORT).show();
        }
    }
}
