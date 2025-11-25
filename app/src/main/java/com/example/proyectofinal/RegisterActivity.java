package com.example.proyectofinal;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

// Importamos ViewBinding para esta actividad
import com.example.proyectofinal.databinding.ActivityRegisterBinding;

// Imports de Red
import com.example.proyectofinal.model.RegisterRequest;
import com.example.proyectofinal.model.RegisterResponse;
import com.example.proyectofinal.network.ApiService;
import com.example.proyectofinal.network.RetrofitClient;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding; // Binding para activity_register.xml
    private ApiService apiService;
    private static final String TAG = "RegisterActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Inicializar ApiService
        apiService = RetrofitClient.getInstance();

        // Configurar el botón de registro
        binding.btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                handleRegister();
            }
        });
    }

    private void handleRegister() {
        // Obtener todos los datos de los campos
        String name = binding.etName.getText().toString().trim();
        String lastName = binding.etLastName.getText().toString().trim();
        String rol = binding.etRol.getText().toString().trim();
        String email = binding.etEmailRegister.getText().toString().trim();
        String password = binding.etPasswordRegister.getText().toString().trim();

        // Validación simple
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(lastName) || TextUtils.isEmpty(rol) ||
                TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Todos los campos son requeridos", Toast.LENGTH_SHORT).show();
            return;
        }

        // Crear el objeto de solicitud
        RegisterRequest registerRequest = new RegisterRequest(name, lastName, rol, email, password);

        Log.d(TAG, "Enviando registro para: " + email);

        // Llamar a la API
        apiService.register(registerRequest).enqueue(new Callback<RegisterResponse>() {
            @Override
            public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                if (response.isSuccessful()) {
                    // Éxito (Código 201 Created)
                    RegisterResponse registerResponse = response.body();
                    Log.i(TAG, "Registro exitoso: " + registerResponse.getMsg());
                    Toast.makeText(RegisterActivity.this, "¡Registro exitoso! Ahora inicia sesión.", Toast.LENGTH_LONG).show();

                    // Cierra esta actividad (Registro) y vuelve a la anterior (Login)
                    finish();

                } else {
                    // Error del servidor (ej. 409 - Email duplicado)
                    String errorMsg = "Error al registrar";
                    try {
                        String errorBody = response.errorBody().string();
                        Log.e(TAG, "onResponse Error: Código " + response.code() + " | Cuerpo: " + errorBody);

                        // Tu backend envía un JSON, ej: {"msg":"El email ya está en uso."}
                        if (errorBody.contains("ER_DUP_ENTRY") || errorBody.contains("email ya está en uso")) {
                            errorMsg = "El email ya está en uso.";
                        }
                    } catch (IOException e) {
                        Log.e(TAG, "onResponse Error: Código " + response.code());
                    }
                    Toast.makeText(RegisterActivity.this, errorMsg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<RegisterResponse> call, Throwable t) {
                // Error de red
                Log.e(TAG, "onFailure: Fallo de red.", t);
                Toast.makeText(RegisterActivity.this, "Error de red. Revisa tu conexión o ngrok.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}