package com.example.proyectofinal.network;

import com.example.proyectofinal.model.Equipment;
import com.example.proyectofinal.model.Laboratory;
import com.example.proyectofinal.model.LoginRequest;
import com.example.proyectofinal.model.LoginResponse;
import com.example.proyectofinal.model.RegisterRequest;
import com.example.proyectofinal.model.RegisterResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {

    // --- AUTH ---
    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest loginRequest);

    @POST("auth/register")
    Call<RegisterResponse> register(@Body RegisterRequest registerRequest);


    // --- LABORATORIES (Solo el GET para el Spinner) ---
    @GET("labs")
    Call<List<Laboratory>> getLabs();


    // --- EQUIPMENT (CRUD Completo) ---

    // GET /api/equipment/ (Listar todos)
    @GET("equipment")
    Call<List<Equipment>> getAllEquipment(); // <--- ¡¡ESTE ERA EL QUE FALTABA!!

    // GET /api/equipment/:id (Obtener uno)
    @GET("equipment/{id}")
    Call<Equipment> getEquipmentById(@Path("id") int equipmentId);

    // POST /api/equipment/ (Crear)
    @POST("equipment")
    Call<Equipment> createEquipment(@Body Equipment equipment);

    // PUT /api/equipment/:id (Actualizar)
    @PUT("equipment/{id}")
    Call<Void> updateEquipment(@Path("id") int equipmentId, @Body Equipment equipment);

    // DELETE /api/equipment/:id (Eliminar)
    @DELETE("equipment/{id}")
    Call<Void> deleteEquipment(@Path("id") int equipmentId);

    // GET /api/equipment/lab/:labId (Equipos por lab)
    @GET("equipment/lab/{labId}")
    Call<List<Equipment>> getEquipmentForLab(@Path("labId") int labId);

}