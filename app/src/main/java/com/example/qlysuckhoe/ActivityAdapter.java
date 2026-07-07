package com.example.qlysuckhoe;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;

public class ActivityAdapter extends RecyclerView.Adapter<ActivityAdapter.ViewHolder> {

    private List<ActivityModel> activityList;
    private Context context;

    public ActivityAdapter(Context context, List<ActivityModel> list) {
        this.context = context;
        this.activityList = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_activity, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ActivityModel activity = activityList.get(position);

        holder.tvTitle.setText(activity.getTitle());
        holder.tvDuration.setText("Thời gian: " + activity.getDuration());
        holder.tvRun.setText("Đã chạy được: " + activity.getDistance() + " ");
        holder.tvNote.setText("Ghi chú: " + activity.getNotes());
        holder.tvDate.setText("Ngày: " + activity.getDate());

        // 🟢 Nhấn để xem chi tiết
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetailActivity.class);
            intent.putExtra("activityType", activity.getActivityType());
            intent.putExtra("start", activity.getStartTime());
            intent.putExtra("duration", activity.getDuration());
            intent.putExtra("intensity", activity.getIntensity());
            intent.putExtra("distance", activity.getDistance());
            intent.putExtra("energy", activity.getEnergy());
            intent.putExtra("steps", activity.getSteps());
            intent.putExtra("notes", activity.getNotes());
            intent.putExtra("date", activity.getDate());
            context.startActivity(intent);

        });

        // 🟡 Nút SỬA
        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditActivity.class);
            intent.putExtra("activityId", activity.getKey()); // ✅ truyền đúng tên key
            context.startActivity(intent);
        });

        // 🔴 Nút XÓA
        holder.btnDelete.setOnClickListener(v -> {
            new android.app.AlertDialog.Builder(context)
                    .setTitle("Xóa hoạt động")
                    .setMessage("Bạn có chắc muốn xóa hoạt động này không?")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        String userID = FirebaseAuth.getInstance().getCurrentUser().getUid();
                        DatabaseReference ref = FirebaseDatabase.getInstance()
                                .getReference("activities")
                                .child(userID)
                                .child(activity.getKey());
                        ref.removeValue()
                                .addOnSuccessListener(unused -> Toast.makeText(context, "Đã xóa!", Toast.LENGTH_SHORT).show())
                                .addOnFailureListener(e -> Toast.makeText(context, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return activityList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDuration, tvRun, tvNote, tvDate;
        ImageButton btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvActivityTitle);
            tvDuration = itemView.findViewById(R.id.tvActivityDuration);
            tvRun = itemView.findViewById(R.id.tvRun);
            tvNote = itemView.findViewById(R.id.tvNote);
            tvDate = itemView.findViewById(R.id.tvActivityDate);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
