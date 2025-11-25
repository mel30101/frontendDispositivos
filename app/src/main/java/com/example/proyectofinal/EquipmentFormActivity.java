package com.example.proyectofinal;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.DialogInterface;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.proyectofinal.databinding.ActivityEquipmentFormBinding;
import com.example.proyectofinal.model.Equipment;
import com.example.proyectofinal.model.Laboratory;
import com.example.proyectofinal.network.ApiService;
import com.example.proyectofinal.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EquipmentFormActivity extends AppCompatActivity {

    private ActivityEquipmentFormBinding binding;
    private ApiService apiService;
    private static final String TAG = "EquipmentFormActivity";

    // Variables para manejar la lógica
    private boolean isEditMode = false;
    private Equipment currentEquipment = null;
    private List<Laboratory> labList; // Para guardar la lista de laboratorios
    private String[] statusOptions = {"operativo", "en_mantenimiento", "roto"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEquipmentFormBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        apiService = RetrofitClient.getInstance();

        // Cargar los spinners
        loadLabSpinner();
        loadStatusSpinner();

        // Comprobar si estamos en modo CREAR o EDITAR
        if (getIntent().hasExtra("equipment")) {
            isEditMode = true;
            currentEquipment = (Equipment) getIntent().getSerializableExtra("equipment");
            binding.tvFormTitle.setText(R.string.form_title_edit);

            // --- ¡CAMBIO! Hacer visible el botón de Eliminar ---
            binding.btnDeleteEquipment.setVisibility(View.VISIBLE);

        } else {
            isEditMode = false;
            binding.tvFormTitle.setText(R.string.form_title_create);
        }

        // Configurar el botón de Guardar
        binding.btnSaveEquipment.setOnClickListener(v -> handleSave());

        // --- ¡NUEVO! Configurar el botón de Eliminar ---
        binding.btnDeleteEquipment.setOnClickListener(v -> showDeleteConfirmationDialog());
    }

    // --- Carga de Spinners (Desplegables) ---

    private void loadStatusSpinner() {
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statusOptions
        );
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerStatus.setAdapter(statusAdapter);
    }

    private void loadLabSpinner() {
        apiService.getLabs().enqueue(new Callback<List<Laboratory>>() {
            @Override
            public void onResponse(Call<List<Laboratory>> call, Response<List<Laboratory>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    labList = response.body();
                    ArrayAdapter<Laboratory> labAdapter = new ArrayAdapter<>(
                            EquipmentFormActivity.this,
                            android.R.layout.simple_spinner_item,
                            labList
                    ); // (Usará el .toString() de la clase Laboratory)
                    labAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    binding.spinnerLab.setAdapter(labAdapter);

                    // Si estamos en Modo Editar, pre-llenamos los campos
                    if (isEditMode) {
                        populateFieldsForEdit();
                    }
                } else {
                    Toast.makeText(EquipmentFormActivity.this, "Error al cargar laboratorios", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<List<Laboratory>> call, Throwable t) {
                Toast.makeText(EquipmentFormActivity.this, "Fallo de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- Lógica de Edición ---

    private void populateFieldsForEdit() {
        if (currentEquipment == null) return;

        binding.etEquipmentName.setText(currentEquipment.getName());
        binding.etEquipmentBrand.setText(currentEquipment.getBrand());
        binding.etEquipmentNSerie.setText(currentEquipment.getN_serie());

        // Seleccionar el estado correcto en el spinner
        int statusPosition = 0;
        for (int i = 0; i < statusOptions.length; i++) {
            if (statusOptions[i].equals(currentEquipment.getStatus())) {
                statusPosition = i;
                break;
            }
        }
        binding.spinnerStatus.setSelection(statusPosition);

        // Seleccionar el laboratorio correcto en el spinner
        int labPosition = 0;
        for (int i = 0; i < labList.size(); i++) {
            if (labList.get(i).getId() == currentEquipment.getLab_id()) {
                labPosition = i;
                break;
            }
        }
        binding.spinnerLab.setSelection(labPosition);
    }

    // --- Lógica de Guardado ---

    private void handleSave() {
        String name = binding.etEquipmentName.getText().toString().trim();
        String brand = binding.etEquipmentBrand.getText().toString().trim();
        String nSerie = binding.etEquipmentNSerie.getText().toString().trim();

        // Obtener el ID del laboratorio y el estado de los Spinners
        Laboratory selectedLab = (Laboratory) binding.spinnerLab.getSelectedItem();
        String selectedStatus = (String) binding.spinnerStatus.getSelectedItem();

        if (name.isEmpty() || selectedLab == null) {
            Toast.makeText(this, "Nombre y Laboratorio son requeridos", Toast.LENGTH_SHORT).show();
            return;
        }

        int labId = selectedLab.getId();

        // Crear el objeto Equipment
        Equipment equipmentToSave = new Equipment(name, brand, nSerie, selectedStatus, labId);

        if (isEditMode) {
            // --- MODO EDITAR (PUT) ---
            callUpdateApi(currentEquipment.getId(), equipmentToSave);
        } else {
            // --- MODO CREAR (POST) ---
            callCreateApi(equipmentToSave);
        }
    }

    private void callCreateApi(Equipment equipment) {
        apiService.createEquipment(equipment).enqueue(new Callback<Equipment>() {
            @Override
            public void onResponse(Call<Equipment> call, Response<Equipment> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(EquipmentFormActivity.this, "Equipo creado", Toast.LENGTH_SHORT).show();
                    finish(); // Regresa a la lista (HomeActivity)
                } else {
                    Toast.makeText(EquipmentFormActivity.this, "Error al crear", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<Equipment> call, Throwable t) {
                Toast.makeText(EquipmentFormActivity.this, "Fallo de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void callUpdateApi(int id, Equipment equipment) {
        apiService.updateEquipment(id, equipment).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(EquipmentFormActivity.this, "Equipo actualizado", Toast.LENGTH_SHORT).show();
                    finish(); // Regresa a la lista (HomeActivity)
                } else {
                    Toast.makeText(EquipmentFormActivity.this, "Error al actualizar", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(EquipmentFormActivity.this, "Fallo de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- ===== MÉTODOS NUEVOS (DELETE) ===== ---

    /**
     * Muestra un diálogo de confirmación antes de eliminar.
     */
    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_dialog_title)
                .setMessage(R.string.delete_dialog_message)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton(R.string.dialog_yes, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // El usuario confirmó, llamar a la API
                        callDeleteApi();
                    }
                })
                .setNegativeButton(R.string.dialog_no, null) // "No" no hace nada
                .show();
    }

    /**
     * Llama al endpoint de DELETE en el backend.
     */
    private void callDeleteApi() {
        // Doble chequeo de seguridad
        if (!isEditMode || currentEquipment == null) {
            return;
        }

        int id = currentEquipment.getId();
        Log.d(TAG, "Iniciando eliminación del equipo ID: " + id);

        apiService.deleteEquipment(id).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Log.i(TAG, "Equipo eliminado exitosamente");
                    Toast.makeText(EquipmentFormActivity.this, "Equipo eliminado", Toast.LENGTH_SHORT).show();
                    finish(); // Regresa a la lista (HomeActivity)
                } else {
                    Log.e(TAG, "Error al eliminar, código: " + response.code());
                    Toast.makeText(EquipmentFormActivity.this, "Error al eliminar el equipo", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e(TAG, "Fallo de red al eliminar", t);
                Toast.makeText(EquipmentFormActivity.this, "Fallo de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}