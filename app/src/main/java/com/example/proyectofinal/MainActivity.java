package com.example.proyectofinal;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

// Importamos las clases de ViewBinding
import com.example.proyectofinal.databinding.ActivityMainBinding;

// --- Imports de Red (Nuevos) ---
import com.example.proyectofinal.model.LoginRequest;
import com.example.proyectofinal.model.LoginResponse;
import com.example.proyectofinal.network.ApiService;
import com.example.proyectofinal.network.RetrofitClient;

// --- Imports de Retrofit (Nuevos) ---
import java.io.IOException; // Import para leer el error
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private ApiService apiService;

    // Agregamos una etiqueta (Tag) para el Logcat
    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 1. Inicializar la instancia de ApiService
        apiService = RetrofitClient.getInstance();
        Log.d(TAG, "ApiService inicializado.");

        // 2. Configurar el listener para el botón de Login
        binding.btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "Botón de Login presionado.");
                handleLogin();
            }
        });

        // 3. Configurar el listener para el texto de "Registrarse"
        binding.tvGoToRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d(TAG, "Botón de 'Ir a Registrarse' presionado.");
                // (Esto dará error hasta que creemos RegisterActivity.java)
                Intent intent = new Intent(MainActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });
    }

    // --- FUNCIÓN NUEVA PARA MANEJAR EL LOGIN ---
    private void handleLogin() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Email y contraseña son requeridos", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.i(TAG, "Iniciando llamada de login para: " + email);
        LoginRequest loginRequest = new LoginRequest(email, password);

        apiService.login(loginRequest).enqueue(new Callback<LoginResponse>() {

            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {

                // --- MANEJO DE RESPUESTA MEJORADO ---
                if (response.isSuccessful()) {
                    // Éxito (Código 200-299)
                    LoginResponse loginResponse = response.body();

                    // ¡COMPROBACIÓN DE NULIDAD! (Esta es la causa más probable del fallo)
                    if (loginResponse != null && loginResponse.getUser() != null) {
                        String welcomeMsg = "¡Bienvenido " + loginResponse.getUser().getName() + "!";
                        Log.i(TAG, "Login exitoso: " + welcomeMsg);
                        Toast.makeText(MainActivity.this, welcomeMsg, Toast.LENGTH_LONG).show();


                        Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                        startActivity(intent);
                        finish();

                    } else {
                        // Recibimos 200 OK, pero el cuerpo (body) era nulo o no coincidía (Error de Gson)
                        Log.e(TAG, "onResponse: Respuesta 200 OK, pero el cuerpo es nulo o no se pudo parsear.");
                        Log.e(TAG, "Asegúrate que las clases Java (LoginResponse, User) coincidan 100% con el JSON del backend.");
                        Toast.makeText(MainActivity.this, "Error: Respuesta inesperada del servidor (JSON Mismatch)", Toast.LENGTH_SHORT).show();
                    }

                } else {
                    // Error del servidor (Código 400, 401, 500, etc.)
                    String errorMsg = "Error: Email o contraseña incorrectos";
                    try {
                        // Intenta leer el mensaje de error exacto del backend
                        String errorBody = response.errorBody().string();
                        Log.e(TAG, "onResponse Error: Código " + response.code() + " | Cuerpo: " + errorBody);
                        // Aquí podrías parsear 'errorBody' si es un JSON
                    } catch (IOException e) {
                        Log.e(TAG, "onResponse Error: Código " + response.code() + " (No se pudo leer el errorBody)");
                    }
                    Toast.makeText(MainActivity.this, errorMsg + " (Código " + response.code() + ")", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                // Error de red (sin internet, ngrok caído, URL mal escrita, etc.)
                Log.e(TAG, "onFailure: Fallo de red. ¿URL de ngrok correcta? ¿Hay internet?", t);
                Toast.makeText(MainActivity.this, "Error de red. Revisa tu conexión o ngrok.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}