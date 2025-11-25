package com.example.proyectofinal.model;

import com.google.gson.annotations.SerializedName;

// Esta clase representa la respuesta JSON que RECIBIMOS del registro
public class RegisterResponse {

    @SerializedName("msg")
    String msg;

    @SerializedName("userId")
    int userId;

    // Getters
    public String getMsg() {
        return msg;
    }

    public int getUserId() {
        return userId;
    }
}