package com.paulquispe.clubatletismo.ui.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.paulquispe.clubatletismo.R;
import com.paulquispe.clubatletismo.business.services.AuthService;
import com.paulquispe.clubatletismo.data.database.DatabaseManager;
import com.paulquispe.clubatletismo.data.dao.impl.SQLiteUsuarioDao;

public class RegistrationActivity extends AppCompatActivity {

    private TextInputEditText etNombre;
    private TextInputEditText etCorreo;
    private TextInputEditText etContrasena;
    private MaterialButton btnRegistrar;

    private AuthService authService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        authService = new AuthService(
                new SQLiteUsuarioDao(DatabaseManager.getInstance(this)));

        bindViews();
        setupListeners();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void bindViews() {
        etNombre = findViewById(R.id.etNombre);
        etCorreo = findViewById(R.id.etCorreo);
        etContrasena = findViewById(R.id.etContrasena);
        btnRegistrar = findViewById(R.id.btnRegistrar);
    }

    private void setupListeners() {
        btnRegistrar.setOnClickListener(v -> registrarUsuario());
    }

    private void registrarUsuario() {
        String nombre = etNombre.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String contrasena = etContrasena.getText().toString().trim();

        if (TextUtils.isEmpty(nombre)) {
            etNombre.setError("El nombre es obligatorio");
            return;
        }
        if (TextUtils.isEmpty(correo)) {
            etCorreo.setError("El correo es obligatorio");
            return;
        }
        if (TextUtils.isEmpty(contrasena)) {
            etContrasena.setError("La contraseña es obligatoria");
            return;
        }

        try {
            authService.register(correo, contrasena, nombre);
            Toast.makeText(this, "Usuario registrado exitosamente. Ya puede iniciar sesion.", Toast.LENGTH_LONG).show();
            finish();
        } catch (IllegalArgumentException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
