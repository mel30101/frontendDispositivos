package com.example.proyectofinal.model;

import com.google.gson.annotations.SerializedName;

// Esta clase representa el objeto "user" ANIDADO en la respuesta
// Los nombres de las variables DEBEN coincidir con el JSON del backend
// (Usamos @SerializedName si no coinciden, pero aquí sí coinciden)
public class User {
    @SerializedName("id")
    int id;
    @SerializedName("name")
    String name;
    @SerializedName("lastName")
    String lastName;
    @SerializedName("rol")
    String rol;
    @SerializedName("email")
    String email;

    // Getters (opcional, pero útil para acceder)
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLastName() {
        return lastName;
    }

    public String getRol() {
        return rol;
    }

    public String getEmail() {
        return email;
    }
}