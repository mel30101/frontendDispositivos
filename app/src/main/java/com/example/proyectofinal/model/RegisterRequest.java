package com.example.proyectofinal.model;

import com.google.gson.annotations.SerializedName;

// Esta clase representa el JSON que ENVIAMOS para el registro
public class RegisterRequest {

    @SerializedName("name")
    String name;

    @SerializedName("lastName")
    String lastName;

    @SerializedName("rol")
    String rol;

    @SerializedName("email")
    String email;

    @SerializedName("password")
    String password;

    public RegisterRequest(String name, String lastName, String rol, String email, String password) {
        this.name = name;
        this.lastName = lastName;
        this.rol = rol;
        this.email = email;
        this.password = password;
    }
}