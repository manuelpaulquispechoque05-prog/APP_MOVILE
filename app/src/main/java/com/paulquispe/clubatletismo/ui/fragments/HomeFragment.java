package com.paulquispe.clubatletismo.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.paulquispe.clubatletismo.R;
import com.paulquispe.clubatletismo.ui.activities.DashboardActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private TextView tvWelcomeName;
    private TextView tvWelcomeDate;
    private TextView tvCalendarMonth;

    private View cardCronometro;
    private View cardPlanilla;
    private View cardAtletas;
    private View cardMulticarril;
    private View cardWelcome;

    public HomeFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        bindViews(view);

        setupWelcome();
        setupCalendar();
        setupQuickAccess();

        return view;
    }

    private void bindViews(View view) {
        tvWelcomeName = view.findViewById(R.id.tvWelcomeName);
        tvWelcomeDate = view.findViewById(R.id.tvWelcomeDate);
        tvCalendarMonth = view.findViewById(R.id.tvCalendarMonth);

        cardCronometro = view.findViewById(R.id.cardCronometro);
        cardPlanilla = view.findViewById(R.id.cardPlanilla);
        cardAtletas = view.findViewById(R.id.cardAtletas);
        cardMulticarril = view.findViewById(R.id.cardMulticarril);
        cardWelcome = view.findViewById(R.id.cardWelcome);

        view.findViewById(R.id.btnIrCalendario).setOnClickListener(v ->
                navigateToCalendar());

        view.findViewById(R.id.cardCalendario).setOnClickListener(v ->
                navigateToCalendar());
    }

    private void setupWelcome() {
        tvWelcomeName.setText(R.string.home_welcome);

        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", Locale.getDefault());
        tvWelcomeDate.setText(sdf.format(new Date()));
    }

    private void setupCalendar() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        String mesActual = sdf.format(new Date());
        tvCalendarMonth.setText(mesActual.substring(0, 1).toUpperCase() + mesActual.substring(1));
    }

    private void setupQuickAccess() {
        cardCronometro.setOnClickListener(v ->
                navigateToStopwatch());

        cardPlanilla.setOnClickListener(v ->
                navigateToPlanilla());

        cardAtletas.setOnClickListener(v ->
                navigateToAthleteList());

        cardMulticarril.setOnClickListener(v ->
                navigateToMultiLane());

        cardWelcome.setOnClickListener(v ->
                navigateToProfile());
    }

    private void navigateToCalendar() {
        if (getActivity() instanceof DashboardActivity) {
            ((DashboardActivity) getActivity()).navigateToCalendar();
        }
    }

    private void navigateToStopwatch() {
        if (getActivity() instanceof DashboardActivity) {
            ((DashboardActivity) getActivity()).navigateToStopwatch();
        }
    }

    private void navigateToPlanilla() {
        if (getActivity() instanceof DashboardActivity) {
            ((DashboardActivity) getActivity()).navigateToPlanilla();
        }
    }

    private void navigateToAthleteList() {
        if (getActivity() instanceof DashboardActivity) {
            ((DashboardActivity) getActivity()).navigateToAthleteList();
        }
    }

    private void navigateToMultiLane() {
        if (getActivity() instanceof DashboardActivity) {
            ((DashboardActivity) getActivity()).navigateToMultiLane();
        }
    }

    private void navigateToProfile() {
        if (getActivity() instanceof DashboardActivity) {
            ((DashboardActivity) getActivity()).navigateToProfile();
        }
    }
}
