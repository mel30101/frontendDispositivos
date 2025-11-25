package com.example.proyectofinal;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.proyectofinal.databinding.ItemEquipmentBinding; // Binding para la fila
import com.example.proyectofinal.model.Equipment;
import java.util.ArrayList;
import java.util.List;

public class EquipmentAdapter extends RecyclerView.Adapter<EquipmentAdapter.EquipmentViewHolder> {

    private List<Equipment> equipmentList = new ArrayList<>();

    // Define la interfaz del Listener
    public interface OnEquipmentClickListener {
        void onEquipmentClick(Equipment equipment);
    }

    // Variable para guardar el listener
    private OnEquipmentClickListener clickListener;

    // Método para que la Activity se "registre" como listener
    public void setOnEquipmentClickListener(OnEquipmentClickListener listener) {
        this.clickListener = listener;
    }

    // --- ViewHolder ---
    public static class EquipmentViewHolder extends RecyclerView.ViewHolder {
        private final ItemEquipmentBinding binding;

        public EquipmentViewHolder(ItemEquipmentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Equipment equipment, OnEquipmentClickListener listener) {
            binding.tvEquipmentName.setText(equipment.getName());
            binding.tvEquipmentBrand.setText(equipment.getBrand());
            binding.tvEquipmentStatus.setText(equipment.getStatus());
            binding.tvEquipmentLabName.setText(equipment.getLab_name());

            // Configura el OnClick en la vista raíz del item
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onEquipmentClick(equipment);
                    }
                }
            });
        }
    }

    // --- Métodos del Adapter ---

    @NonNull
    @Override
    public EquipmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEquipmentBinding binding = ItemEquipmentBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new EquipmentViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull EquipmentViewHolder holder, int position) {
        Equipment equipment = equipmentList.get(position);
        // Pasa el listener al método bind
        holder.bind(equipment, clickListener);
    }

    @Override
    public int getItemCount() {
        return equipmentList.size();
    }

    public void setEquipmentList(List<Equipment> newEquipmentList) {
        this.equipmentList = newEquipmentList;
        notifyDataSetChanged();
    }
}