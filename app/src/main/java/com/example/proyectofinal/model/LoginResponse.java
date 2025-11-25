package com.example.proyectofinal.model;

import com.google.gson.annotations.SerializedName;

// Esta clase representa la respuesta JSON que RECIBIMOS del servidor
public class LoginResponse {
    @SerializedName("msg")
    String msg;
    @SerializedName("user")
    User user;

    // Getters
    public String getMsg() {
        return msg;
    }

    public User getUser() {
        return user;
    }
}