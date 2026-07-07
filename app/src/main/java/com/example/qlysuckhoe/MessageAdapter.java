package com.example.qlysuckhoe;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    private static final int MSG_TYPE_RIGHT = 1;
    private static final int MSG_TYPE_LEFT = 0;

    private Context context;
    private List<MessageModel> messageList;
    private String currentUserId;
    private boolean isAdmin;

    public MessageAdapter(Context context, List<MessageModel> messageList, String currentUserId, boolean isAdmin) {
        this.context = context;
        this.messageList = messageList;
        this.currentUserId = currentUserId;
        this.isAdmin = isAdmin;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        if (viewType == MSG_TYPE_RIGHT) {
            view = LayoutInflater.from(context).inflate(R.layout.item_message, parent, false);
        } else {
            view = LayoutInflater.from(context).inflate(R.layout.item_message_admin, parent, false);
        }
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        MessageModel message = messageList.get(position);

        // Tin nhắn text
        if (holder.tvMessage != null) {
            if (message.getMessage() != null && !message.getMessage().isEmpty()) {
                holder.tvMessage.setText(message.getMessage());
                holder.tvMessage.setVisibility(View.VISIBLE);
            } else {
                holder.tvMessage.setVisibility(View.GONE);
            }
        }
        // Hiện nút xóa nếu là admin
        if (isAdmin) {
            holder.btnDeleteMessage.setVisibility(View.VISIBLE);
        } else {
            holder.btnDeleteMessage.setVisibility(View.GONE);
        }

        holder.btnDeleteMessage.setOnClickListener(v -> {
            showDeleteDialog(message);
        });


        // Thời gian
        if (holder.tvTime != null)
            holder.tvTime.setText(formatTime(message.getTimestamp()));

        // Avatar
        if (holder.imgAvatar != null) {
            if (message.getSenderImage() != null && !message.getSenderImage().isEmpty()) {
                Picasso.get().load(message.getSenderImage()).into(holder.imgAvatar);
            } else {
                holder.imgAvatar.setImageResource(R.drawable.ic_person);
            }
        }
//        if (holder.btnDeleteMessage != null) {
//            if ("admin".equalsIgnoreCase(message.getRole())) {
//                holder.btnDeleteMessage.setVisibility(View.VISIBLE);
//            } else {
//                holder.btnDeleteMessage.setVisibility(View.GONE);
//            }
//
//            holder.btnDeleteMessage.setOnClickListener(v -> {
//                showDeleteDialog(message);
//            });
//        }

        // Tên người gửi
        if (holder.tvName != null)
            holder.tvName.setText(message.getSenderName());
        if (holder.tvSenderName != null)
            holder.tvSenderName.setText(message.getSenderName());

        // Icon admin
        if (holder.icVerified != null) {
            if ("admin".equalsIgnoreCase(message.getRole())) {
                holder.icVerified.setVisibility(View.VISIBLE);
            } else {
                holder.icVerified.setVisibility(View.GONE);
            }
        }

        // Hiển thị file Base64
        if (message.getFileBase64() != null) {
            if ("image".equals(message.getFileType())) {
                byte[] bytes = Base64.decode(message.getFileBase64(), Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                holder.imgFile.setImageBitmap(bitmap);
                holder.imgFile.setVisibility(View.VISIBLE);
                holder.tvFile.setVisibility(View.GONE);
            } else if ("pdf".equals(message.getFileType())) {
                holder.tvFile.setVisibility(View.VISIBLE);
                holder.imgFile.setVisibility(View.GONE);

                // Hiển thị tên file PDF
                holder.tvFile.setText(message.getFileName() != null ? message.getFileName() : "PDF File");

                holder.tvFile.setOnClickListener(v -> {
                    try {
                        // Decode Base64
                        byte[] pdfBytes = Base64.decode(message.getFileBase64(), Base64.DEFAULT);

                        // Tạo file tạm trong cache
                        File tempFile = File.createTempFile("temp", ".pdf", context.getCacheDir());
                        FileOutputStream fos = new FileOutputStream(tempFile);
                        fos.write(pdfBytes);
                        fos.close();

                        // Lấy URI qua FileProvider
                        Uri uri = FileProvider.getUriForFile(
                                context,
                                context.getPackageName() + ".provider",
                                tempFile
                        );

                        Intent intent = new Intent(Intent.ACTION_VIEW);
                        intent.setDataAndType(uri, "application/pdf");
                        intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY | Intent.FLAG_GRANT_READ_URI_PERMISSION);

                        context.startActivity(intent);
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(context, "Không thể mở file PDF", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        } else {
            holder.imgFile.setVisibility(View.GONE);
            holder.tvFile.setVisibility(View.GONE);
        }
    }
    private void showDeleteDialog(MessageModel message) {
        new android.app.AlertDialog.Builder(context)
                .setTitle("Xóa tin nhắn")
                .setMessage("Bạn có chắc muốn xóa tin nhắn này?")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    FirebaseDatabase.getInstance()
                            .getReference("GroupChats")
                            .child("group1")
                            .child("messages")
                            .child(message.getMessageId()) // nhớ thêm getter messageId
                            .removeValue();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void deleteMessage(MessageModel msg) {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("GroupChats")
                .child("group1")
                .child("messages")
                .child(msg.getMessageId());

        // Thay bằng text "đã xóa"
        ref.child("message").setValue("Tin nhắn đã bị quản trị viên xóa");
        ref.child("fileBase64").setValue(null);
        ref.child("fileType").setValue(null);
        ref.child("fileName").setValue(null);

        Toast.makeText(context, "Đã xóa tin nhắn!", Toast.LENGTH_SHORT).show();
    }
    private void removeFile(MessageModel msg) {
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("GroupChats")
                .child("group1")
                .child("messages")
                .child(msg.getMessageId());

        ref.child("fileBase64").setValue(null);
        ref.child("fileType").setValue(null);
        ref.child("fileName").setValue(null);

        Toast.makeText(context, "Đã xóa file đính kèm!", Toast.LENGTH_SHORT).show();
    }


    @Override
    public int getItemCount() {
        return messageList.size();
    }

    @Override
    public int getItemViewType(int position) {
        if (messageList.get(position).getSenderId().equals(currentUserId)) {
            return MSG_TYPE_RIGHT;
        } else {
            return MSG_TYPE_LEFT;
        }
    }

    public static class MessageViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage, tvTime, tvName, tvSenderName, tvFile;
        ImageView imgAvatar, icVerified, imgFile;
        ImageButton btnDeleteMessage;


        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tvMessage);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvName = itemView.findViewById(R.id.tvName);
            tvSenderName = itemView.findViewById(R.id.tvSenderName);
            imgAvatar = itemView.findViewById(R.id.imgAvatar);
            icVerified = itemView.findViewById(R.id.icVerified);
            imgFile = itemView.findViewById(R.id.imgFile);
            tvFile = itemView.findViewById(R.id.tvFile);
            btnDeleteMessage = itemView.findViewById(R.id.btnDeleteMessage);

        }
    }

    private String formatTime(long timestamp) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            return sdf.format(new Date(timestamp));
        } catch (Exception e) {
            return "";
        }
    }
}
