package com.example.proyectofinal;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.example.proyectofinal.databinding.ActivityHomeBinding;
import com.example.proyectofinal.model.Equipment;
import com.example.proyectofinal.network.ApiService;
import com.example.proyectofinal.network.RetrofitClient;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// PASO 1: Asegúrate de que tu clase "implemente" la interfaz del listener
public class HomeActivity extends AppCompatActivity implements EquipmentAdapter.OnEquipmentClickListener {

    private ActivityHomeBinding binding;
    private ApiService apiService;
    private EquipmentAdapter equipmentAdapter; // El adaptador para la lista

    private static final String TAG = "HomeActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 1. Inicializar ApiService
        apiService = RetrofitClient.getInstance();

        // 2. Configurar el RecyclerView (llama a setupRecyclerView)
        setupRecyclerView();

        // 3. Configurar el botón flotante (+)
        binding.fabAddEquipment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Ir a la pantalla de formulario (MODO CREAR)
                Intent intent = new Intent(HomeActivity.this, EquipmentFormActivity.class);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Carga/refresca los datos cada vez que la pantalla se vuelve visible
        fetchEquipment();
    }

    private void setupRecyclerView() {
        equipmentAdapter = new EquipmentAdapter();
        binding.rvEquipment.setLayoutManager(new LinearLayoutManager(this));
        binding.rvEquipment.setAdapter(equipmentAdapter);

        // --- ¡¡PASO 2: ESTA ES LA LÍNEA MÁS IMPORTANTE!! ---
        // Sin esta línea, el adaptador no sabe a quién notificar.
        equipmentAdapter.setOnEquipmentClickListener(this);
    }

    private void fetchEquipment() {
        Log.d(TAG, "Obteniendo lista de equipos...");
        apiService.getAllEquipment().enqueue(new Callback<List<Equipment>>() {
            @Override
            public void onResponse(Call<List<Equipment>> call, Response<List<Equipment>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Log.i(TAG, "Equipos cargados: " + response.body().size());
                    equipmentAdapter.setEquipmentList(response.body());
                } else {
                    Log.e(TAG, "Error al cargar equipos, código: " + response.code());
                    Toast.makeText(HomeActivity.this, "Error al cargar equipos", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Equipment>> call, Throwable t) {
                Log.e(TAG, "Fallo de red al cargar equipos", t);
                Toast.makeText(HomeActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- ¡¡PASO 3: ESTE MÉTODO DEBE EXISTIR!! ---
    // Este método es requerido por la interfaz que "implementamos"
    @Override
    public void onEquipmentClick(Equipment equipment) {
        Log.d(TAG, "Clic detectado en: " + equipment.getName());

        // Abrir el formulario en MODO EDITAR
        Intent intent = new Intent(HomeActivity.this, EquipmentFormActivity.class);

        // Pasamos el objeto 'equipment' completo a la siguiente actividad
        intent.putExtra("equipment", equipment);
        startActivity(intent);
    }
}