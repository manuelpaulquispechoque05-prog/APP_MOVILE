package com.paulquispe.clubatletismo.ui.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CalendarView;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.paulquispe.clubatletismo.R;
import com.paulquispe.clubatletismo.business.model.TrainingSession;
import com.paulquispe.clubatletismo.business.services.TrainingSessionService;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CalendarFragment extends Fragment {

    private CalendarView calendarView;
    private MaterialButton btnNuevoEntrenamiento;
    private TextView tvFechaSeleccionada;
    private TextView tvEmpty;
    private LinearLayout layoutEntrenamientos;

    private TrainingSessionService trainingSessionService;

    private String fechaSeleccionada;

    public CalendarFragment() {
    }

    public void setTrainingSessionService(TrainingSessionService service) {
        this.trainingSessionService = service;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_calendar, container, false);
        bindViews(view);

        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        fechaSeleccionada = sdf.format(cal.getTime());
        tvFechaSeleccionada.setText(getString(R.string.calendar_entrenamientos_title) + " " + formatDateDisplay(fechaSeleccionada));
        loadEntrenamientos();

        calendarView.setOnDateChangeListener((cv, year, month, dayOfMonth) -> {
            Calendar c = Calendar.getInstance();
            c.set(year, month, dayOfMonth);
            fechaSeleccionada = sdf.format(c.getTime());
            tvFechaSeleccionada.setText(getString(R.string.calendar_entrenamientos_title) + " " + formatDateDisplay(fechaSeleccionada));
            loadEntrenamientos();
        });

        btnNuevoEntrenamiento.setOnClickListener(v -> showDialog(false, null));

        return view;
    }

    private void bindViews(View view) {
        calendarView = view.findViewById(R.id.calendarView);
        btnNuevoEntrenamiento = view.findViewById(R.id.btnNuevoEntrenamiento);
        tvFechaSeleccionada = view.findViewById(R.id.tvFechaSeleccionada);
        tvEmpty = view.findViewById(R.id.tvEmptyEntrenamientos);
        layoutEntrenamientos = view.findViewById(R.id.layoutEntrenamientos);
    }

    private void loadEntrenamientos() {
        layoutEntrenamientos.removeAllViews();
        if (trainingSessionService == null || fechaSeleccionada == null) return;

        List<TrainingSession> sessions = trainingSessionService.getByDate(fechaSeleccionada);

        if (sessions.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            return;
        }

        tvEmpty.setVisibility(View.GONE);

        for (TrainingSession s : sessions) {
            View card = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_entrenamiento, layoutEntrenamientos, false);

            TextView tvHora = card.findViewById(R.id.tvItemHora);
            TextView tvTipo = card.findViewById(R.id.tvItemTipo);
            TextView tvAtleta = card.findViewById(R.id.tvItemAtleta);
            TextView tvObservaciones = card.findViewById(R.id.tvItemObservaciones);

            tvHora.setText(s.getHora());
            tvTipo.setText(s.getTipo());
            String atletaText = s.getAtletaNombre() != null ? s.getAtletaNombre() : "General";
            tvAtleta.setText(atletaText);
            tvObservaciones.setText(s.getObservaciones() != null && !s.getObservaciones().isEmpty()
                    ? s.getObservaciones() : "");

            card.setOnClickListener(v -> showDialog(true, s));
            card.setOnLongClickListener(v -> {
                showDeleteConfirm(s);
                return true;
            });

            layoutEntrenamientos.addView(card);
        }
    }

    private void showDialog(boolean editing, TrainingSession existing) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_entrenamiento, null);
        builder.setView(dialogView);

        MaterialButton btnHora = dialogView.findViewById(R.id.btnSeleccionarHora);
        Spinner spinnerTipo = dialogView.findViewById(R.id.spinnerDialogTipo);
        TextInputEditText etObservaciones = dialogView.findViewById(R.id.etDialogObservaciones);

        if (editing && existing != null) {
            builder.setTitle(R.string.calendar_dialog_editar);
            btnHora.setText(existing.getHora());
            etObservaciones.setText(existing.getObservaciones());
        } else {
            builder.setTitle(R.string.calendar_dialog_titulo);
        }

        btnHora.setOnClickListener(v -> {
            int hour, minute;
            String hint = getString(R.string.calendar_hint_hora);
            String currentText = btnHora.getText().toString().trim();
            if (!currentText.equals(hint) && !currentText.isEmpty() && currentText.contains(":")) {
                String[] parts = currentText.split(":");
                try {
                    hour = Integer.parseInt(parts[0]);
                    minute = Integer.parseInt(parts[1]);
                } catch (NumberFormatException e) {
                    Calendar cal = Calendar.getInstance();
                    hour = cal.get(Calendar.HOUR_OF_DAY);
                    minute = cal.get(Calendar.MINUTE);
                }
            } else {
                Calendar cal = Calendar.getInstance();
                hour = cal.get(Calendar.HOUR_OF_DAY);
                minute = cal.get(Calendar.MINUTE);
            }

            AlertDialog.Builder timeBuilder = new AlertDialog.Builder(requireContext());
            View pickerView = getLayoutInflater().inflate(R.layout.dialog_time_picker, null);

            NumberPicker npHour = pickerView.findViewById(R.id.npHour);
            NumberPicker npMinute = pickerView.findViewById(R.id.npMinute);

            npHour.setMinValue(0);
            npHour.setMaxValue(23);
            npHour.setValue(hour);
            npHour.setFormatter(value -> String.format(Locale.getDefault(), "%02d", value));

            npMinute.setMinValue(0);
            npMinute.setMaxValue(59);
            npMinute.setValue(minute);
            npMinute.setFormatter(value -> String.format(Locale.getDefault(), "%02d", value));

            timeBuilder.setTitle(R.string.calendar_hint_hora);
            timeBuilder.setView(pickerView);
            timeBuilder.setPositiveButton(R.string.calendar_btn_guardar, (dialog, which) -> {
                String horaStr = String.format(Locale.getDefault(), "%02d:%02d",
                        npHour.getValue(), npMinute.getValue());
                btnHora.setText(horaStr);
            });
            timeBuilder.setNegativeButton(R.string.calendar_btn_cancelar, null);
            timeBuilder.show();
        });

        List<String> tipos = trainingSessionService.getTypes();
        ArrayAdapter<String> tipoAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, tipos);
        tipoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTipo.setAdapter(tipoAdapter);

        if (editing && existing != null) {
            for (int i = 0; i < tipos.size(); i++) {
                if (tipos.get(i).equals(existing.getTipo())) {
                    spinnerTipo.setSelection(i);
                    break;
                }
            }
        }

        builder.setPositiveButton(R.string.calendar_btn_guardar, null);

        if (editing) {
            builder.setNeutralButton(R.string.calendar_btn_cancelar, (d, w) -> {});
        } else {
            builder.setNegativeButton(R.string.calendar_btn_cancelar, (d, w) -> {});
        }

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String hora = btnHora.getText().toString().trim();
            String tipo = spinnerTipo.getSelectedItem() != null
                    ? spinnerTipo.getSelectedItem().toString() : "";
            String observaciones = etObservaciones.getText().toString().trim();

            if (hora.equals(getString(R.string.calendar_hint_hora)) || !hora.contains(":")) {
                Toast.makeText(getContext(), R.string.calendar_error_hora, Toast.LENGTH_SHORT).show();
                return;
            }

            if (TextUtils.isEmpty(tipo)) {
                Toast.makeText(getContext(), R.string.calendar_error_tipo, Toast.LENGTH_SHORT).show();
                return;
            }

            if (editing && existing != null) {
                existing.setHora(hora);
                existing.setTipo(tipo);
                existing.setAtletaId(null);
                existing.setObservaciones(observaciones);
                trainingSessionService.update(existing);
                Toast.makeText(getContext(), R.string.calendar_actualizado, Toast.LENGTH_SHORT).show();
            } else {
                TrainingSession session = new TrainingSession();
                session.setFecha(fechaSeleccionada);
                session.setHora(hora);
                session.setTipo(tipo);
                session.setAtletaId(null);
                session.setObservaciones(observaciones);
                trainingSessionService.create(session);
                Toast.makeText(getContext(), R.string.calendar_creado, Toast.LENGTH_SHORT).show();
            }

            dialog.dismiss();
            loadEntrenamientos();
        });
    }

    private void showDeleteConfirm(TrainingSession session) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.calendar_delete_confirm)
                .setMessage(session.getHora() + " - " + session.getTipo())
                .setPositiveButton(R.string.calendar_btn_eliminar, (d, w) -> {
                    trainingSessionService.delete(session.getId());
                    Toast.makeText(getContext(), R.string.calendar_eliminado, Toast.LENGTH_SHORT).show();
                    loadEntrenamientos();
                })
                .setNegativeButton(R.string.calendar_btn_cancelar, null)
                .show();
    }

    private String formatDateDisplay(String yyyyMMdd) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            java.util.Date date = sdf.parse(yyyyMMdd);
            SimpleDateFormat display = new SimpleDateFormat("d 'de' MMMM 'de' yyyy", Locale.getDefault());
            return display.format(date);
        } catch (Exception e) {
            return yyyyMMdd;
        }
    }
}
