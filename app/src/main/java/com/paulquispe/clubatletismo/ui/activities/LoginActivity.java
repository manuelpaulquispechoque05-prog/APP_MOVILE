package com.paulquispe.clubatletismo.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.paulquispe.clubatletismo.R;
import com.paulquispe.clubatletismo.business.model.User;
import com.paulquispe.clubatletismo.business.services.AuthService;
import com.paulquispe.clubatletismo.data.database.DatabaseManager;
import com.paulquispe.clubatletismo.data.dao.impl.SQLiteUsuarioDao;
import com.paulquispe.clubatletismo.data.session.SessionManager;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etCorreo;
    private TextInputEditText etContrasena;
    private MaterialButton btnIniciarSesion;
    private MaterialButton btnIrRegistro;
    private AuthService authService;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        authService = new AuthService(
                new SQLiteUsuarioDao(DatabaseManager.getInstance(this)));

        sessionManager = new SessionManager(this);

        bindViews();
        setupListeners();
    }

    private void bindViews() {
        etCorreo = findViewById(R.id.etCorreo);
        etContrasena = findViewById(R.id.etContrasena);
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion);
        btnIrRegistro = findViewById(R.id.btnIrRegistro);
    }

    private void setupListeners() {
        btnIniciarSesion.setOnClickListener(v -> {
            String correo = etCorreo.getText().toString().trim();
            String contrasena = etContrasena.getText().toString().trim();

            try {
                User user = authService.login(correo, contrasena);
                sessionManager.saveSession(user.getId());

                Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                intent.putExtra("userId", user.getId());
                intent.putExtra("userNombre", user.getNombreCompleto());
                startActivity(intent);
                finish();
            } catch (IllegalArgumentException e) {
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        btnIrRegistro.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegistrationActivity.class);
            startActivity(intent);
        });

    }
}
