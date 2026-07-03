package com.paulquispe.clubatletismo.ui.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.paulquispe.clubatletismo.R;
import com.paulquispe.clubatletismo.business.calculators.CategoryCalculator;
import com.paulquispe.clubatletismo.business.calculators.Top2Filter;

import com.paulquispe.clubatletismo.business.services.AlertService;
import com.paulquispe.clubatletismo.business.services.AthleteService;
import com.paulquispe.clubatletismo.business.services.AuthService;
import com.paulquispe.clubatletismo.business.services.PlanillaService;
import com.paulquispe.clubatletismo.business.services.SpecializationService;
import com.paulquispe.clubatletismo.business.services.TimingService;
import com.paulquispe.clubatletismo.business.services.TrainingSessionService;
import com.paulquispe.clubatletismo.business.validators.AthleteValidator;
import com.paulquispe.clubatletismo.data.database.DatabaseManager;
import com.paulquispe.clubatletismo.data.dao.impl.SQLiteAlertaControlDao;
import com.paulquispe.clubatletismo.data.dao.impl.SQLiteAtletaEspecializacionDao;
import com.paulquispe.clubatletismo.data.dao.impl.SQLiteAthleteDao;
import com.paulquispe.clubatletismo.data.dao.impl.SQLiteCategoriaDao;
import com.paulquispe.clubatletismo.data.dao.impl.SQLiteEspecializacionDao;
import com.paulquispe.clubatletismo.data.dao.impl.SQLitePlanEntrenamientoDao;
import com.paulquispe.clubatletismo.data.dao.impl.SQLitePlanillaContingenciaDao;
import com.paulquispe.clubatletismo.data.dao.impl.SQLiteRegistroFisicoDao;
import com.paulquispe.clubatletismo.data.dao.impl.SQLiteTiempoDao;
import com.paulquispe.clubatletismo.data.dao.impl.SQLiteUsuarioDao;
import com.paulquispe.clubatletismo.ui.fragments.AthleteDetailFragment;
import com.paulquispe.clubatletismo.ui.fragments.CalendarFragment;
import com.paulquispe.clubatletismo.ui.fragments.HomeFragment;
import com.paulquispe.clubatletismo.ui.fragments.MultiLaneFragment;
import com.paulquispe.clubatletismo.ui.fragments.PlanillaFragment;
import com.paulquispe.clubatletismo.ui.fragments.ProfileFragment;
import com.paulquispe.clubatletismo.ui.fragments.SpecializationFragment;
import com.paulquispe.clubatletismo.ui.fragments.StopwatchFragment;
import com.paulquispe.clubatletismo.ui.fragments.AthleteListFragment;

public class DashboardActivity extends AppCompatActivity {

    public static final String EXTRA_USER_ID = "userId";
    public static final String EXTRA_USER_NOMBRE = "userNombre";

    private Toolbar toolbar;
    private BottomNavigationView bottomNavigation;

    private AuthService authService;
    private AthleteService athleteService;
    private SpecializationService specializationService;
    private TimingService timingService;
    private PlanillaService planillaService;
    private AlertService alertService;
    private TrainingSessionService trainingSessionService;

    private int userId = -1;
    private String userNombre = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        Intent intent = getIntent();
        userId = intent.getIntExtra(EXTRA_USER_ID, -1);
        userNombre = intent.getStringExtra(EXTRA_USER_NOMBRE);

        initServices();
        bindViews();
        setupToolbar();
        setupBottomNavigation();

        navigateToHome();
    }

    private void initServices() {
        authService = new AuthService(
                new SQLiteUsuarioDao(DatabaseManager.getInstance(this)));

        athleteService = new AthleteService(
                new SQLiteAthleteDao(DatabaseManager.getInstance(this)),
                new SQLiteCategoriaDao(DatabaseManager.getInstance(this)),
                new AthleteValidator(),
                new CategoryCalculator());

        specializationService = new SpecializationService(
                new SQLiteAtletaEspecializacionDao(DatabaseManager.getInstance(this)),
                new SQLiteEspecializacionDao(DatabaseManager.getInstance(this)));

        timingService = new TimingService(
                new SQLiteTiempoDao(DatabaseManager.getInstance(this)),
                new Top2Filter());

        planillaService = new PlanillaService(
                new SQLitePlanillaContingenciaDao(DatabaseManager.getInstance(this)));

        alertService = new AlertService(
                new SQLiteAlertaControlDao(DatabaseManager.getInstance(this)),
                new SQLiteRegistroFisicoDao(DatabaseManager.getInstance(this)));

        trainingSessionService = new TrainingSessionService(
                new SQLitePlanEntrenamientoDao(DatabaseManager.getInstance(this)),
                new SQLiteAthleteDao(DatabaseManager.getInstance(this)));
    }

    private void bindViews() {
        toolbar = findViewById(R.id.toolbar);
        bottomNavigation = findViewById(R.id.bottom_navigation);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
    }

    private void setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                navigateToHome();
                return true;
            } else if (id == R.id.nav_cronometro) {
                navigateToStopwatch();
                return true;
            } else if (id == R.id.nav_planilla) {
                navigateToPlanilla();
                return true;
            } else if (id == R.id.nav_perfil) {
                navigateToProfile();
                return true;
            }
            return false;
        });
    }

    public void navigateToHome() {
        HomeFragment hf = new HomeFragment();
        replaceFragment(hf, "Inicio");
    }

    public void navigateToPlanilla() {
        PlanillaFragment pf = new PlanillaFragment();
        pf.setPlanillaService(planillaService);
        replaceFragment(pf, "Planilla de Resultados");
    }


    public void navigateToStopwatch() {
        StopwatchFragment swf = new StopwatchFragment();
        swf.setTimingService(timingService);
        swf.setAthleteService(athleteService);
        swf.setPlanillaService(planillaService);
        replaceFragment(swf, "Cronometro");
    }

    public void navigateToAthleteDetail(int athleteId) {
        AthleteDetailFragment adf = new AthleteDetailFragment();
        adf.setAthleteService(athleteService);
        adf.setAlertService(alertService);
        Bundle args = new Bundle();
        args.putInt("athleteId", athleteId);
        adf.setArguments(args);
        replaceFragment(adf, "Ficha del Atleta");
    }

    public void navigateToProfile() {
        ProfileFragment pf = new ProfileFragment();
        pf.setAuthService(authService);
        Bundle args = new Bundle();
        args.putInt("userId", userId);
        pf.setArguments(args);
        replaceFragment(pf, "Mi Perfil");
    }

    public void loadSpecializationFragment(int athleteId) {
        SpecializationFragment sf = new SpecializationFragment();
        sf.setSpecializationService(specializationService);
        Bundle args = new Bundle();
        args.putInt("athleteId", athleteId);
        sf.setArguments(args);
        replaceFragment(sf, "Especializaciones");
    }

    public void navigateToCalendar() {
        CalendarFragment cf = new CalendarFragment();
        cf.setTrainingSessionService(trainingSessionService);
        replaceFragment(cf, "Calendario de Entrenamientos");
    }

    public void navigateToAthleteList() {
        AthleteListFragment alf = new AthleteListFragment();
        alf.setAthleteService(athleteService);
        replaceFragment(alf, "Atletas");
    }

    public void navigateToMultiLane() {
        MultiLaneFragment mlf = new MultiLaneFragment();
        mlf.setTimingService(timingService);
        mlf.setAthleteService(athleteService);
        mlf.setPlanillaService(planillaService);
        replaceFragment(mlf, "Multicarril");
    }

    private void replaceFragment(Fragment fragment, String title) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title);
        }
    }
}
