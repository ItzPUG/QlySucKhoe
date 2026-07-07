package com.example.qlysuckhoe;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {

    private RecyclerView rvMessages;
    private EditText etMessage;
    private ImageButton btnSend, btnAttach;
    private MessageAdapter adapter;
    private List<MessageModel> messageList = new ArrayList<>();

    private DatabaseReference chatRef, userRef;
    private FirebaseAuth auth;
    private ProgressDialog dialog;

    private String uid, name, role, imageUrl;

    private static final int PICK_FILE_REQUEST = 100;
    private Uri fileUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        rvMessages = findViewById(R.id.rvMessages);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        btnAttach = findViewById(R.id.btnAttach);

        rvMessages.setLayoutManager(new LinearLayoutManager(this));

        auth = FirebaseAuth.getInstance();
        uid = auth.getCurrentUser().getUid();

        chatRef = FirebaseDatabase.getInstance().getReference("GroupChats")
                .child("group1").child("messages");
        userRef = FirebaseDatabase.getInstance().getReference("users").child(uid);

        dialog = new ProgressDialog(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> finish());


        // Lấy thông tin user
        userRef.get().addOnSuccessListener(snapshot -> {
            name = snapshot.child("name").getValue(String.class);
            role = snapshot.child("role").getValue(String.class);
            imageUrl = snapshot.child("imageUrl").getValue(String.class);

            adapter = new MessageAdapter(this, messageList, uid, "admin".equals(role));
            rvMessages.setAdapter(adapter);

            loadMessages();
        });

        btnSend.setOnClickListener(v -> sendTextMessage());
        btnAttach.setOnClickListener(v -> openFileChooser());
    }

    private void loadMessages() {
        chatRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                messageList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    MessageModel msg = snap.getValue(MessageModel.class);
                    msg.setMessageId(snap.getKey());
                    messageList.add(msg);
                }

                adapter.notifyDataSetChanged();
                rvMessages.scrollToPosition(messageList.size() - 1);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    private void sendTextMessage() {
        String messageText = etMessage.getText().toString().trim();
        if (messageText.isEmpty()) return;

        String messageId = chatRef.push().getKey();
        long timestamp = System.currentTimeMillis();

        MessageModel message = new MessageModel(
                uid,
                name != null ? name : "Người dùng",
                imageUrl != null ? imageUrl : "",
                messageText,
                timestamp,
                role != null ? role : "user"
        );
        message.setMessageId(messageId);
        chatRef.child(messageId).setValue(message)
                .addOnCompleteListener(task -> etMessage.setText(""));
    }

    private void openFileChooser() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        String[] mimeTypes = {"image/*", "application/pdf"};
        intent.putExtra(Intent.EXTRA_MIME_TYPES, mimeTypes);
        startActivityForResult(Intent.createChooser(intent, "Chọn ảnh hoặc PDF"), PICK_FILE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_FILE_REQUEST && resultCode == RESULT_OK && data != null) {
            fileUri = data.getData();
            if (fileUri != null) uploadFileBase64(fileUri);
        }
    }

    private void uploadFileBase64(Uri uri) {
        dialog.setMessage("Đang tải file...");
        dialog.setCancelable(false);
        dialog.show();

        new Thread(() -> {
            try {
                InputStream inputStream = getContentResolver().openInputStream(uri);
                byte[] bytes = new byte[inputStream.available()];
                inputStream.read(bytes);
                inputStream.close();

                String base64 = Base64.encodeToString(bytes, Base64.DEFAULT);
                String mimeType = getContentResolver().getType(uri);
                String type = mimeType != null && mimeType.startsWith("image") ? "image" : "pdf";

                runOnUiThread(() -> sendFileMessage(base64, type));
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    dialog.dismiss();
                    Toast.makeText(ChatActivity.this, "Lỗi đọc file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void sendFileMessage(String base64, String type) {
        String messageId = chatRef.push().getKey();
        long timestamp = System.currentTimeMillis();

        MessageModel message = new MessageModel(
                uid,
                name != null ? name : "Người dùng",
                imageUrl != null ? imageUrl : "",
                "", // không có text
                timestamp,
                role != null ? role : "user"
        );

        message.setFileBase64(base64);
        message.setFileType(type);
        message.setMessageId(messageId);
        chatRef.child(messageId).setValue(message)
                .addOnCompleteListener(task -> {
                    dialog.dismiss();
                    Toast.makeText(this, "Đã gửi file!", Toast.LENGTH_SHORT).show();
                });
    }
}
