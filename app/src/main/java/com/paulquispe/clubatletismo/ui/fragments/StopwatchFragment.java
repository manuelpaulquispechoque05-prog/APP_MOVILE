package com.paulquispe.clubatletismo.ui.fragments;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.paulquispe.clubatletismo.R;
import com.paulquispe.clubatletismo.business.engine.CronometroEngine;
import com.paulquispe.clubatletismo.business.model.Athlete;
import com.paulquispe.clubatletismo.business.services.AthleteService;
import com.paulquispe.clubatletismo.business.services.PlanillaService;
import com.paulquispe.clubatletismo.business.services.TimingService;

import java.util.List;

public class StopwatchFragment extends Fragment {

    private static final String KEY_ELAPSED = "elapsed";
    private static final String KEY_RUNNING = "running";

    private TextView tvCronometroPrincipal;
    private MaterialButton btnIniciarCrono;
    private MaterialButton btnDetenerCrono;
    private MaterialButton btnResetCrono;
    private MaterialButton btnGuardarCrono;
    private TextView tvAthleteName;
    private AutoCompleteTextView actAtleta;
    private Spinner spAtletas;
    private ArrayAdapter<String> atletaAdapter;
    private ArrayAdapter<String> spinnerAdapter;

    private TimingService timingService;
    private AthleteService athleteService;
    private PlanillaService planillaService;
    private int athleteId = -1;
    private String athleteName = "";
    private List<Athlete> athleteList;
    private List<Athlete> currentAthleteList;

    private CronometroEngine engine;
    private Handler handler;
    private Runnable runnable;

    public StopwatchFragment() {
    }

    public void setTimingService(TimingService service) {
        this.timingService = service;
    }

    public void setAthleteService(AthleteService service) {
        this.athleteService = service;
    }

    public void setPlanillaService(PlanillaService service) {
        this.planillaService = service;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stopwatch, container, false);
        bindViews(view);

        engine = new CronometroEngine();
        handler = new Handler(Looper.getMainLooper());

        resolveDefaultAthlete();

        if (savedInstanceState != null) {
            engine.setRunning(savedInstanceState.getBoolean(KEY_RUNNING, false));
            engine.setElapsedAndSync(savedInstanceState.getLong(KEY_ELAPSED, 0));
            tvCronometroPrincipal.setText(CronometroEngine.formatTime(engine.getElapsed()));
            if (engine.isRunning()) {
                btnIniciarCrono.setText(R.string.stopwatch_corriendo);
                btnIniciarCrono.setEnabled(false);
            }
        }

        setupListeners();

        return view;
    }

    private void resolveDefaultAthlete() {
        if (athleteService == null) return;

        athleteList = athleteService.findAll();

        if (athleteList.isEmpty()) {
            athleteId = -1;
            athleteName = "";
            actAtleta.setVisibility(View.GONE);
            spAtletas.setVisibility(View.GONE);
            tvAthleteName.setVisibility(View.VISIBLE);
            tvAthleteName.setText(R.string.stopwatch_no_athlete);
            btnIniciarCrono.setEnabled(false);
            btnDetenerCrono.setEnabled(false);
            btnResetCrono.setEnabled(false);
            return;
        }

        tvAthleteName.setVisibility(View.GONE);
        actAtleta.setVisibility(View.VISIBLE);
        spAtletas.setVisibility(View.VISIBLE);

        athleteId = -1;
        athleteName = "";
        btnIniciarCrono.setEnabled(false);
        btnDetenerCrono.setEnabled(false);
        btnResetCrono.setEnabled(false);

        currentAthleteList = new java.util.ArrayList<>(athleteList);

        String[] items = buildAthleteDisplayList(athleteList);
        atletaAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_dropdown_item_1line, items);
        actAtleta.setAdapter(atletaAdapter);

        spinnerAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, items);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spAtletas.setAdapter(spinnerAdapter);

        spAtletas.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectAthlete(currentAthleteList.get(position));
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        actAtleta.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                String query = s.toString().toLowerCase();
                if (query.isEmpty()) {
                    currentAthleteList = new java.util.ArrayList<>(athleteList);
                    spinnerAdapter = new ArrayAdapter<>(
                            requireContext(), android.R.layout.simple_spinner_item,
                            buildAthleteDisplayList(currentAthleteList));
                    spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spAtletas.setAdapter(spinnerAdapter);
                    athleteId = -1;
                    athleteName = "";
                    btnIniciarCrono.setEnabled(false);
                    btnDetenerCrono.setEnabled(false);
                    btnResetCrono.setEnabled(false);
                } else {
                    List<Athlete> filtered = new java.util.ArrayList<>();
                    for (Athlete a : athleteList) {
                        if (a.getNombre().toLowerCase().contains(query) ||
                            a.getDocumento().toLowerCase().contains(query)) {
                            filtered.add(a);
                        }
                    }
                    currentAthleteList = filtered;
                    String[] filteredItems = buildAthleteDisplayList(filtered);
                    spinnerAdapter = new ArrayAdapter<>(
                            requireContext(), android.R.layout.simple_spinner_item, filteredItems);
                    spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spAtletas.setAdapter(spinnerAdapter);
                }
            }
        });
    }

    private void selectAthlete(Athlete athlete) {
        athleteId = athlete.getId();
        athleteName = athlete.getNombre();
        btnIniciarCrono.setEnabled(true);
        btnDetenerCrono.setEnabled(true);
        btnResetCrono.setEnabled(true);
    }

    private String[] buildAthleteDisplayList(List<Athlete> athletes) {
        String[] items = new String[athletes.size()];
        for (int i = 0; i < athletes.size(); i++) {
            Athlete a = athletes.get(i);
            items[i] = a.getNombre() + " - Doc: " + a.getDocumento();
        }
        return items;
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(KEY_ELAPSED, engine.getElapsed());
        outState.putBoolean(KEY_RUNNING, engine.isRunning());
    }

    @Override
    public void onPause() {
        super.onPause();
        if (handler != null && runnable != null) {
            handler.removeCallbacks(runnable);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (engine.isRunning()) {
            engine.setElapsedAndSync(engine.getElapsed());
            runnable = new Runnable() {
                @Override
                public void run() {
                    if (engine.isRunning()) {
                        engine.tick();
                        tvCronometroPrincipal.setText(CronometroEngine.formatTime(engine.getElapsed()));
                        handler.postDelayed(this, 10);
                    }
                }
            };
            handler.post(runnable);
        }
    }

    private void bindViews(View view) {
        tvCronometroPrincipal = view.findViewById(R.id.tvCronometroPrincipal);
        btnIniciarCrono = view.findViewById(R.id.btnIniciarCrono);
        btnDetenerCrono = view.findViewById(R.id.btnDetenerCrono);
        btnResetCrono = view.findViewById(R.id.btnResetCrono);
        btnGuardarCrono = view.findViewById(R.id.btnGuardarCrono);
        tvAthleteName = view.findViewById(R.id.tvAthleteName);
        actAtleta = view.findViewById(R.id.actAtleta);
        spAtletas = view.findViewById(R.id.spAtletas);
    }

    private void setupListeners() {
        btnIniciarCrono.setOnClickListener(v -> startTimer());
        btnDetenerCrono.setOnClickListener(v -> stopTimer());
        btnResetCrono.setOnClickListener(v -> resetTimer());
        btnGuardarCrono.setOnClickListener(v -> guardarTiempo());
    }

    private void startTimer() {
        if (engine.isRunning() || athleteId <= 0) return;
        engine.start();
        btnIniciarCrono.setText(R.string.stopwatch_corriendo);
        btnIniciarCrono.setEnabled(false);

        runnable = new Runnable() {
            @Override
            public void run() {
                if (engine.isRunning()) {
                    engine.tick();
                    tvCronometroPrincipal.setText(CronometroEngine.formatTime(engine.getElapsed()));
                    handler.postDelayed(this, 10);
                }
            }
        };
        handler.post(runnable);
    }

    private void stopTimer() {
        if (!engine.isRunning()) return;
        engine.stop();
        handler.removeCallbacks(runnable);
        btnIniciarCrono.setText(R.string.stopwatch_iniciar);
        btnIniciarCrono.setEnabled(true);

        if (engine.getElapsed() > 0 && athleteId > 0) {
            btnGuardarCrono.setEnabled(true);
        }
    }

    private void resetTimer() {
        engine.reset();
        if (handler != null && runnable != null) {
            handler.removeCallbacks(runnable);
        }
        tvCronometroPrincipal.setText(CronometroEngine.formatTime(0));
        btnIniciarCrono.setText(R.string.stopwatch_iniciar);
        btnIniciarCrono.setEnabled(true);
        btnGuardarCrono.setEnabled(false);
    }

    private void guardarTiempo() {
        if (timingService != null && engine.getElapsed() > 0 && athleteId > 0) {
            timingService.recordTime(athleteId, "Cronometro", engine.getElapsed(), 1);
            if (planillaService != null && !athleteName.isEmpty()) {
                planillaService.addRowFromTiming(athleteId, athleteName, "STOPWATCH", engine.getElapsed());
            }
            btnGuardarCrono.setEnabled(false);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (handler != null && runnable != null) {
            handler.removeCallbacks(runnable);
        }
    }
}
