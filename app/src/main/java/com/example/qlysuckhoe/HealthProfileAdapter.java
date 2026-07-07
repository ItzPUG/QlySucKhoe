package com.example.qlysuckhoe;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class HealthProfileAdapter extends RecyclerView.Adapter<HealthProfileAdapter.VH> {

    public interface OnItemActionListener {
        void onEdit(HealthProfile profile);
        void onDelete(HealthProfile profile);
    }

    private List<HealthProfile> data;
    private OnItemActionListener listener;

    public HealthProfileAdapter(List<HealthProfile> data, OnItemActionListener listener) {
        this.data = data;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_health_profile, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        HealthProfile p = data.get(position);
        holder.tvName.setText(p.getFullName());
        String detail = "Tuổi: " + p.getAge() +
                " | Giới tính: " + p.getGender() +
                " | BMI: " + p.getBmi();
        holder.tvDetail.setText(detail);

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(p);
        });

        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Xác nhận xóa")
                    .setMessage("Bạn có chắc chắn muốn xóa hồ sơ này không?")
                    .setPositiveButton("Có", (dialog, which) -> {
                        if (listener != null) listener.onDelete(p);
                    })
                    .setNegativeButton("Không", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvDetail;
        ImageButton btnEdit, btnDelete; // 🟢 Đổi từ Button → ImageButton

        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvDetail = itemView.findViewById(R.id.tvDetail);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
