package com.paulquispe.clubatletismo.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.paulquispe.clubatletismo.R;
import com.paulquispe.clubatletismo.business.model.User;
import com.paulquispe.clubatletismo.business.services.AuthService;
import com.paulquispe.clubatletismo.data.session.SessionManager;

public class ProfileFragment extends Fragment {

    private TextInputEditText etNombreCompleto;
    private TextInputEditText etCorreo;
    private TextInputEditText etContrasena;
    private MaterialButton btnGuardarPerfil;
    private MaterialButton btnCerrarSesion;

    private AuthService authService;
    private SessionManager sessionManager;
    private int userId = -1;
    private User currentUser;

    public ProfileFragment() {
    }

    public void setAuthService(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        bindViews(view);

        sessionManager = new SessionManager(requireContext());

        if (getArguments() != null) {
            userId = getArguments().getInt("userId", -1);
        }
        if (userId == -1) {
            userId = sessionManager.getUserId();
        }

        if (authService != null && userId > 0) {
            loadUser();
        }

        btnGuardarPerfil.setOnClickListener(v -> guardarPerfil());
        btnCerrarSesion.setOnClickListener(v -> cerrarSesion());

        return view;
    }

    private void bindViews(View view) {
        etNombreCompleto = view.findViewById(R.id.etNombreCompleto);
        etCorreo = view.findViewById(R.id.etCorreo);
        etContrasena = view.findViewById(R.id.etContrasena);
        btnGuardarPerfil = view.findViewById(R.id.btnGuardarPerfil);
        btnCerrarSesion = view.findViewById(R.id.btnCerrarSesion);
    }

    private void loadUser() {
        currentUser = authService.findById(userId);
        if (currentUser != null) {
            etNombreCompleto.setText(currentUser.getNombreCompleto());
            etCorreo.setText(currentUser.getCorreo());
        }
    }

    private void guardarPerfil() {
        if (currentUser == null || authService == null) return;

        String nuevoNombre = etNombreCompleto.getText().toString().trim();
        String nuevoCorreo = etCorreo.getText().toString().trim();
        String nuevaContrasena = etContrasena.getText().toString().trim();

        if (nuevoNombre.isEmpty()) {
            Toast.makeText(getContext(), "El nombre no puede estar vacio", Toast.LENGTH_SHORT).show();
            return;
        }
        if (nuevoCorreo.isEmpty()) {
            Toast.makeText(getContext(), "El correo no puede estar vacio", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            currentUser.setNombreCompleto(nuevoNombre);
            currentUser.setCorreo(nuevoCorreo);
            authService.updateUser(currentUser);

            if (!nuevaContrasena.isEmpty()) {
                authService.resetPassword(userId, nuevaContrasena);
            }

            View rootView = getView();
            if (rootView != null) {
                Snackbar.make(rootView, "Perfil actualizado correctamente", Snackbar.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "Error al actualizar el perfil", Toast.LENGTH_SHORT).show();
        }
    }

    private void cerrarSesion() {
        sessionManager.clearSession();
        Intent intent = new Intent(requireContext(), com.paulquispe.clubatletismo.ui.activities.LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}
