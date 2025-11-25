package com.example.proyectofinal.model;

import com.google.gson.annotations.SerializedName;

// Esta clase representa el JSON que ENVIAMOS al servidor
public class LoginRequest {
    @SerializedName("email")
    String email;
    @SerializedName("password")
    String password;

    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }
}