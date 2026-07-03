package com.paulquispe.clubatletismo.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.paulquispe.clubatletismo.R;
import com.paulquispe.clubatletismo.business.calculators.CategoryCalculator;
import com.paulquispe.clubatletismo.business.services.AthleteService;
import com.paulquispe.clubatletismo.business.validators.AthleteValidator;
import com.paulquispe.clubatletismo.data.database.DatabaseManager;
import com.paulquispe.clubatletismo.data.dao.impl.SQLiteAthleteDao;
import com.paulquispe.clubatletismo.data.dao.impl.SQLiteCategoriaDao;

public class AthleteRegistrationActivity extends AppCompatActivity {

    private TextInputEditText etDocumento;
    private TextInputEditText etNombre;
    private TextInputEditText etEdad;
    private TextInputEditText etPesoInicial;
    private TextInputEditText etEstaturaInicial;
    private TextInputEditText etTelefonoEmergencia;
    private MaterialButton btnAdjuntarPermiso;
    private MaterialButton btnTomarFotoPermiso;
    private MaterialButton btnRegistrar;
    private View layoutMinorPanel;
    private TextView tvPermisoAdjunto;

    private AthleteService athleteService;
    private String permisoAdjuntoPath;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_athlete_registration);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        athleteService = new AthleteService(
                new SQLiteAthleteDao(DatabaseManager.getInstance(this)),
                new SQLiteCategoriaDao(DatabaseManager.getInstance(this)),
                new AthleteValidator(),
                new CategoryCalculator());

        bindViews();
        setupListeners();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void bindViews() {
        etDocumento = findViewById(R.id.etDocumento);
        etNombre = findViewById(R.id.etNombre);
        etEdad = findViewById(R.id.etEdad);
        etPesoInicial = findViewById(R.id.etPesoInicial);
        etEstaturaInicial = findViewById(R.id.etEstaturaInicial);
        etTelefonoEmergencia = findViewById(R.id.etTelefonoEmergencia);
        btnAdjuntarPermiso = findViewById(R.id.btnAdjuntarPermiso);
        btnTomarFotoPermiso = findViewById(R.id.btnTomarFotoPermiso);
        btnRegistrar = findViewById(R.id.btnRegistrar);
        layoutMinorPanel = findViewById(R.id.layoutMinorPanel);
        tvPermisoAdjunto = findViewById(R.id.tvPermisoAdjunto);
    }

    private void setupListeners() {
        etEdad.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                String edadStr = etEdad.getText().toString().trim();
                if (!edadStr.isEmpty()) {
                    try {
                        int edad = Integer.parseInt(edadStr);
                        layoutMinorPanel.setVisibility(edad < 18 ? View.VISIBLE : View.GONE);
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        });

        btnAdjuntarPermiso.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            startActivityForResult(intent, REQUEST_SELECT_FILE);
        });

        btnTomarFotoPermiso.setOnClickListener(v -> {
            Intent intent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(intent, REQUEST_CAMERA);
            } else {
                Toast.makeText(this, R.string.athlete_reg_camara_no_disponible, Toast.LENGTH_SHORT).show();
            }
        });

        btnRegistrar.setOnClickListener(v -> registrarAtleta());
    }

    private void registrarAtleta() {
        String documento = etDocumento.getText().toString().trim();
        String nombre = etNombre.getText().toString().trim();
        String edadStr = etEdad.getText().toString().trim();
        String pesoStr = etPesoInicial.getText().toString().trim();
        String estaturaStr = etEstaturaInicial.getText().toString().trim();

        if (TextUtils.isEmpty(documento) || TextUtils.isEmpty(nombre)
                || TextUtils.isEmpty(edadStr)) {
            Toast.makeText(this, R.string.athlete_reg_campos_obligatorios, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int edad = Integer.parseInt(edadStr);
            double peso = pesoStr.isEmpty() ? 0.0 : Double.parseDouble(pesoStr);
            double estatura = estaturaStr.isEmpty() ? 0.0 : Double.parseDouble(estaturaStr);

            // Validar consentimiento para menores
            if (edad < 18 && TextUtils.isEmpty(permisoAdjuntoPath)) {
                Toast.makeText(this, R.string.registration_error_permiso, Toast.LENGTH_SHORT).show();
                return;
            }

            if (edad < 18) {
                String telefono = etTelefonoEmergencia.getText().toString().trim();
                athleteService.registerWithGuardian(
                        documento, nombre, edad, peso, estatura,
                        telefono, permisoAdjuntoPath, 0);
            } else {
                athleteService.register(documento, nombre, edad, peso, estatura, 0);
            }

            Toast.makeText(this, R.string.athlete_reg_exitoso, Toast.LENGTH_LONG).show();
            finish();
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.athlete_reg_error_numeros, Toast.LENGTH_SHORT).show();
        } catch (IllegalArgumentException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            if (requestCode == REQUEST_SELECT_FILE && data.getData() != null) {
                permisoAdjuntoPath = data.getData().toString();
                tvPermisoAdjunto.setVisibility(View.VISIBLE);
                tvPermisoAdjunto.setText(R.string.athlete_reg_permiso_adjuntado);
            } else if (requestCode == REQUEST_CAMERA) {
                permisoAdjuntoPath = "foto_capturada";
                tvPermisoAdjunto.setVisibility(View.VISIBLE);
                tvPermisoAdjunto.setText(R.string.athlete_reg_foto_capturada);
            }
        }
    }

    private static final int REQUEST_SELECT_FILE = 100;
    private static final int REQUEST_CAMERA = 101;
}
