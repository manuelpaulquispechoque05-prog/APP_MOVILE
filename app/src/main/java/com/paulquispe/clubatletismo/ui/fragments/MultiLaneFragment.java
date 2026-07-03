package com.paulquispe.clubatletismo.ui.fragments;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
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

public class MultiLaneFragment extends Fragment {

    private static final String KEY_ELAPSED_A = "elapsedA";
    private static final String KEY_RUNNING_A = "runningA";
    private static final String KEY_ELAPSED_B = "elapsedB";
    private static final String KEY_RUNNING_B = "runningB";

    private TextView tvCarril1Tiempo;
    private TextView tvCarril2Tiempo;
    private MaterialButton btnDetenerA;
    private MaterialButton btnDetenerB;
    private MaterialButton btnIniciarAmbos;
    private MaterialButton btnReiniciar;
    private MaterialButton btnGuardarMulticarril;
    private Spinner spinnerCarrilA;
    private Spinner spinnerCarrilB;

    private TimingService timingService;
    private AthleteService athleteService;
    private PlanillaService planillaService;

    private CronometroEngine engineA;
    private CronometroEngine engineB;
    private int athleteIdA = -1;
    private int athleteIdB = -1;
    private String athleteNameA = "";
    private String athleteNameB = "";
    private List<Athlete> athleteList;

    private Handler handler;
    private Runnable runnableA;
    private Runnable runnableB;

    public MultiLaneFragment() {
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
        View view = inflater.inflate(R.layout.fragment_multilane, container, false);
        bindViews(view);

        engineA = new CronometroEngine();
        engineB = new CronometroEngine();
        handler = new Handler(Looper.getMainLooper());

        resolveAthletes();

        if (savedInstanceState != null) {
            engineA.setRunning(savedInstanceState.getBoolean(KEY_RUNNING_A, false));
            engineA.setElapsedAndSync(savedInstanceState.getLong(KEY_ELAPSED_A, 0));
            engineB.setRunning(savedInstanceState.getBoolean(KEY_RUNNING_B, false));
            engineB.setElapsedAndSync(savedInstanceState.getLong(KEY_ELAPSED_B, 0));

            tvCarril1Tiempo.setText(CronometroEngine.formatTime(engineA.getElapsed()));
            tvCarril2Tiempo.setText(CronometroEngine.formatTime(engineB.getElapsed()));

            updateButtons();
        }

        setupListeners();
        updateButtons();

        return view;
    }

    private void resolveAthletes() {
        if (athleteService == null) return;

        athleteList = athleteService.findAll();

        if (athleteList.isEmpty()) {
            athleteIdA = -1;
            athleteNameA = "";
            athleteIdB = -1;
            athleteNameB = "";
            updateButtons();
            return;
        }

        String[] items = buildAthleteDisplayList(athleteList);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerCarrilA.setAdapter(adapter);
        spinnerCarrilA.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                athleteIdA = athleteList.get(pos).getId();
                athleteNameA = athleteList.get(pos).getNombre();
                updateButtons();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        spinnerCarrilA.setSelection(0);

        spinnerCarrilB.setAdapter(adapter);
        spinnerCarrilB.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                athleteIdB = athleteList.get(pos).getId();
                athleteNameB = athleteList.get(pos).getNombre();
                updateButtons();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        spinnerCarrilB.setSelection(Math.min(1, athleteList.size() - 1));

        updateButtons();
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
        outState.putLong(KEY_ELAPSED_A, engineA.getElapsed());
        outState.putBoolean(KEY_RUNNING_A, engineA.isRunning());
        outState.putLong(KEY_ELAPSED_B, engineB.getElapsed());
        outState.putBoolean(KEY_RUNNING_B, engineB.isRunning());
    }

    @Override
    public void onPause() {
        super.onPause();
        if (handler != null) {
            if (runnableA != null) handler.removeCallbacks(runnableA);
            if (runnableB != null) handler.removeCallbacks(runnableB);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (engineA.isRunning()) {
            engineA.setElapsedAndSync(engineA.getElapsed());
            runnableA = createLaneRunnable(1);
            handler.post(runnableA);
        }
        if (engineB.isRunning()) {
            engineB.setElapsedAndSync(engineB.getElapsed());
            runnableB = createLaneRunnable(2);
            handler.post(runnableB);
        }
    }

    private void bindViews(View view) {
        tvCarril1Tiempo = view.findViewById(R.id.tvCarril1Tiempo);
        tvCarril2Tiempo = view.findViewById(R.id.tvCarril2Tiempo);
        btnDetenerA = view.findViewById(R.id.btnDetenerA);
        btnDetenerB = view.findViewById(R.id.btnDetenerB);
        btnIniciarAmbos = view.findViewById(R.id.btnIniciarAmbos);
        btnReiniciar = view.findViewById(R.id.btnReiniciar);
        btnGuardarMulticarril = view.findViewById(R.id.btnGuardarMulticarril);
        spinnerCarrilA = view.findViewById(R.id.spinnerCarrilA);
        spinnerCarrilB = view.findViewById(R.id.spinnerCarrilB);
    }

    private void setupListeners() {
        btnIniciarAmbos.setOnClickListener(v -> iniciarAmbos());
        btnDetenerA.setOnClickListener(v -> detenerA());
        btnDetenerB.setOnClickListener(v -> detenerB());
        btnReiniciar.setOnClickListener(v -> reiniciarAmbos());
        btnGuardarMulticarril.setOnClickListener(v -> guardarTiempos());
    }

    private void iniciarAmbos() {
        if (athleteIdA > 0) {
            engineA.start();
            runnableA = createLaneRunnable(1);
            handler.post(runnableA);
        }
        if (athleteIdB > 0) {
            engineB.start();
            runnableB = createLaneRunnable(2);
            handler.post(runnableB);
        }
        updateButtons();
    }

    private void detenerA() {
        engineA.stop();
        handler.removeCallbacks(runnableA);
        updateButtons();
    }

    private void detenerB() {
        engineB.stop();
        handler.removeCallbacks(runnableB);
        updateButtons();
    }

    private void reiniciarAmbos() {
        engineA.reset();
        engineB.reset();
        if (runnableA != null) handler.removeCallbacks(runnableA);
        if (runnableB != null) handler.removeCallbacks(runnableB);
        tvCarril1Tiempo.setText(CronometroEngine.formatTime(0));
        tvCarril2Tiempo.setText(CronometroEngine.formatTime(0));
        updateButtons();
    }

    private void updateButtons() {
        boolean anyRunning = engineA.isRunning() || engineB.isRunning();
        boolean anyTime = (engineA.getElapsed() > 0 && athleteIdA > 0)
                       || (engineB.getElapsed() > 0 && athleteIdB > 0);
        boolean hasA = athleteIdA > 0;
        boolean hasB = athleteIdB > 0;

        btnIniciarAmbos.setEnabled(!anyRunning && (hasA || hasB));
        btnIniciarAmbos.setText(anyRunning
                ? getString(R.string.multilane_corriendo)
                : getString(R.string.multilane_iniciar_ambos));

        btnDetenerA.setEnabled(engineA.isRunning());
        btnDetenerB.setEnabled(engineB.isRunning());

        btnReiniciar.setEnabled(!anyRunning && anyTime);
        btnGuardarMulticarril.setEnabled(!anyRunning && anyTime);
    }

    private void guardarTiempos() {
        if (timingService == null || planillaService == null) return;

        if (athleteIdA > 0 && engineA.getElapsed() > 0) {
            timingService.recordTime(athleteIdA, "Carril A", engineA.getElapsed(), 1);
            planillaService.addRowFromTiming(athleteIdA, athleteNameA, "MULTILANE_A", engineA.getElapsed());
        }
        if (athleteIdB > 0 && engineB.getElapsed() > 0) {
            timingService.recordTime(athleteIdB, "Carril B", engineB.getElapsed(), 2);
            planillaService.addRowFromTiming(athleteIdB, athleteNameB, "MULTILANE_B", engineB.getElapsed());
        }

        btnGuardarMulticarril.setEnabled(false);
    }

    private Runnable createLaneRunnable(int lane) {
        return new Runnable() {
            @Override
            public void run() {
                if (lane == 1 && engineA.isRunning()) {
                    engineA.tick();
                    tvCarril1Tiempo.setText(CronometroEngine.formatTime(engineA.getElapsed()));
                    handler.postDelayed(this, 10);
                } else if (lane == 2 && engineB.isRunning()) {
                    engineB.tick();
                    tvCarril2Tiempo.setText(CronometroEngine.formatTime(engineB.getElapsed()));
                    handler.postDelayed(this, 10);
                }
            }
        };
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (handler != null) {
            if (runnableA != null) handler.removeCallbacks(runnableA);
            if (runnableB != null) handler.removeCallbacks(runnableB);
        }
    }
}
