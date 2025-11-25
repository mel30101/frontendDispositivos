package com.example.proyectofinal.model;

import com.google.gson.annotations.SerializedName;

// Modelo simple para listar laboratorios en el Spinner
public class Laboratory {

    @SerializedName("id")
    int id;

    @SerializedName("name")
    String name;

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }

    // --- ¡IMPORTANTE para el Spinner! ---
    // El 'SpinnerAdapter' usará este método toString()
    // para mostrar el nombre del laboratorio en la lista.
    @Override
    public String toString() {
        return name; // Muestra el nombre, no "com.example.model.Laboratory@123abc"
    }
}