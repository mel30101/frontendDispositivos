package com.example.proyectofinal.network;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

// Esta clase "Singleton" crea y gestiona la instancia de Retrofit
public class RetrofitClient {

    // ===== ¡¡IMPORTANTE!! =====
    // Reemplaza esta URL con la URL de tu túnel de NGROK
    // Asegúrate de que termine con "/" y que incluya el "/api/"
    private static final String BASE_URL = "https://lauran-plucky-shanae.ngrok-free.dev/api/";

    private static Retrofit retrofit = null;

    // Método 'getInstance' para obtener la instancia de ApiService
    public static ApiService getInstance() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create()) // Usa Gson para convertir JSON
                    .build();
        }
        // Creamos la implementación de la interfaz
        return retrofit.create(ApiService.class);
    }
}