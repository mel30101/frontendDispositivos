package com.example.proyectofinal.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable; // Importante para pasar el objeto entre Actividades

// Implementa 'Serializable' para poder pasar este objeto entre Actividades
public class Equipment implements Serializable {

    @SerializedName("id")
    int id;

    @SerializedName("name")
    String name;

    @SerializedName("brand")
    String brand;

    @SerializedName("n_serie")
    String n_serie;

    @SerializedName("status")
    String status; // "operativo", "en_mantenimiento", "roto"

    @SerializedName("lab_id")
    int lab_id;

    // Este campo 'lab_name' solo viene con el GET /api/equipment/ (el del JOIN)
    @SerializedName("lab_name")
    String lab_name;

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getBrand() { return brand; }
    public String getN_serie() { return n_serie; }
    public String getStatus() { return status; }
    public int getLab_id() { return lab_id; }
    public String getLab_name() { return lab_name; }

    // Constructor para PUT/POST (Crear/Editar)
    // No incluimos 'id' ni 'lab_name'
    public Equipment(String name, String brand, String n_serie, String status, int lab_id) {
        this.name = name;
        this.brand = brand;
        this.n_serie = n_serie;
        this.status = status;
        this.lab_id = lab_id;
    }
}