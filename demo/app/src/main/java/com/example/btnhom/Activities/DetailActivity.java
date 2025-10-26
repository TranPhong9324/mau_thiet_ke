package com.example.btnhom.Activities;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.btnhom.Adapter.PicListAdapter;
import com.example.btnhom.Model.ItemModel;
import com.example.btnhom.databinding.ActivityDetailBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;

public class DetailActivity extends BaseActivity {
    ActivityDetailBinding binding;
    private ItemModel object;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getIntentExtra();
        setVariable();
        initList();
    }

    private void initList() {
        ArrayList<String> picList = new ArrayList<>(object.getPic());

        Glide.with(this).load(picList.get(0)).into(binding.pic);
        binding.picList.setAdapter(new PicListAdapter(picList, binding.pic));
        binding.picList.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
    }

    private void setVariable() {
        binding.titleTxt.setText(object.getTitle());
        binding.priceTxt.setText("$" + object.getPrice());
        binding.backBtn.setOnClickListener(v -> finish());
        binding.bedTxt.setText("" + object.getBed());
        binding.durationTxt.setText(object.getDuration());
        binding.distanceTxt.setText(object.getDistance());
        binding.descriptionTxt.setText(object.getDescription());
        binding.addressTxt.setText(object.getAddress());
        binding.ratingTxt.setText(object.getScore() + " Rating");
        binding.ratingBar.setRating((float) object.getScore());

        // Nhấn vào địa chỉ để mở Google Maps
        binding.addressTxt.setOnClickListener(v -> {
            Intent intent = new Intent(DetailActivity.this, ExplorerActivity.class);
            intent.putExtra("latitude", object.getLatitude());
            intent.putExtra("longitude", object.getLongitude());
            startActivity(intent);
        });

        // Nhấn để thêm vào giỏ
        binding.addToCartBtn.setOnClickListener(view -> {
            // Hiển thị hộp thoại xác nhận
            new AlertDialog.Builder(DetailActivity.this)
                    .setMessage("Bạn có chắc mua vé không?")
                    .setCancelable(false) // Không thể hủy bằng cách nhấn ngoài hộp thoại
                    .setPositiveButton("Có", (dialog, id) -> {
                        // Nếu người dùng chọn "Có", thêm dữ liệu vào Firebase
                        addTicketToFirebase();
                    })
                    .setNegativeButton("Không", (dialog, id) -> {
                        // Nếu người dùng chọn "Không", chỉ cần đóng hộp thoại
                        dialog.dismiss();
                    })
                    .create()
                    .show();
        });

        // Nhấn để thêm vào danh sách yêu thích
        binding.favBtn.setOnClickListener(view -> {
            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            DatabaseReference bookmarkRef = FirebaseDatabase.getInstance()
                    .getReference("Bookmarks")
                    .child(userId);

            bookmarkRef.orderByChild("title").equalTo(object.getTitle()) // Hoặc dùng object.getId() nếu có
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (snapshot.exists()) {
                                // Nếu đã có trong danh sách yêu thích => Xóa
                                for (DataSnapshot child : snapshot.getChildren()) {
                                    child.getRef().removeValue()
                                            .addOnSuccessListener(unused -> {
                                                Toast.makeText(DetailActivity.this, "Đã xóa khỏi yêu thích", Toast.LENGTH_SHORT).show();
                                            })
                                            .addOnFailureListener(e -> {
                                                Toast.makeText(DetailActivity.this, "Lỗi khi xóa", Toast.LENGTH_SHORT).show();
                                            });
                                }
                            } else {
                                // Nếu chưa có trong danh sách yêu thích => Thêm
                                bookmarkRef.push().setValue(object)
                                        .addOnSuccessListener(unused -> {
                                            Toast.makeText(DetailActivity.this, "Đã thêm vào yêu thích", Toast.LENGTH_SHORT).show();
                                        })
                                        .addOnFailureListener(e -> {
                                            Toast.makeText(DetailActivity.this, "Lỗi khi thêm", Toast.LENGTH_SHORT).show();
                                        });
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Toast.makeText(DetailActivity.this, "Lỗi kết nối Firebase", Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }

    // Hàm thêm dữ liệu vào Firebase
    private void addTicketToFirebase() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference ticketRef = FirebaseDatabase.getInstance()
                .getReference("Tickets") // Lưu dữ liệu vào "Tickets"
                .child(userId); // Mỗi người dùng sẽ có một ID riêng để lưu dữ liệu

        // Dữ liệu vé sẽ được thêm vào Firebase
        ticketRef.push().setValue(object) // Thêm thông tin của đối tượng ItemModel vào Firebase
                .addOnSuccessListener(unused -> {
                    Toast.makeText(DetailActivity.this, "Vé đã được thanh toán!", Toast.LENGTH_SHORT).show();
                    // Chuyển đến TicketActivity sau khi thanh toán
                    Intent intent = new Intent(DetailActivity.this, TickerActivity.class);
                    intent.putExtra("object", object);  // Truyền thông tin vé tới TicketActivity
                    startActivity(intent);
                    finish(); // Đóng DetailActivity
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(DetailActivity.this, "Lỗi khi thêm vé vào giỏ hàng!", Toast.LENGTH_SHORT).show();
                });
    }

    private void getIntentExtra() {
        object = (ItemModel) getIntent().getSerializableExtra("object");
    }
}
