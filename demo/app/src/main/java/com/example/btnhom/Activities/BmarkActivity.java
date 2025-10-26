package com.example.btnhom.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.btnhom.Adapter.PopularAdapter;
import com.example.btnhom.Model.ItemModel;
import com.example.btnhom.R;
import com.example.btnhom.databinding.ActivityBmarkBinding;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;

public class BmarkActivity extends BaseActivity {

    private ActivityBmarkBinding binding;
    private BottomNavigationView bottomNavigationBar;
    private DatabaseReference bookmarksRef;
    private DatabaseReference ticketsRef; // Tham chiếu tới "Tickets" trong Firebase

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBmarkBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Cài đặt bottom navigation
        bottomNavigationBar = binding.navView;
        setupBottomNavigation();

        // Lấy userId từ Firebase
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Tham chiếu tới "Bookmarks" và "Tickets" của người dùng
        bookmarksRef = FirebaseDatabase.getInstance().getReference("Bookmarks").child(userId);
        ticketsRef = FirebaseDatabase.getInstance().getReference("Tickets").child(userId);

        // Load dữ liệu bookmark và vé đã mua
        initBookmarks();

    }

    private void setupBottomNavigation() {
        bottomNavigationBar.setSelectedItemId(R.id.bookmark);

        bottomNavigationBar.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.bookmark) {
                return true;
            } else if (itemId == R.id.home) {
                startActivity(new Intent(this, MainActivity.class));
            } else if (itemId == R.id.profile) {
                startActivity(new Intent(this, ProfileActivity.class));
            } else if (itemId == R.id.explorer) {
                startActivity(new Intent(this, ExplorerActivity.class));
            }

            overridePendingTransition(0, 0);
            return true;
        });
    }

    // Hàm để tải danh sách bookmark từ Firebase
    private void initBookmarks() {
        binding.progressBarBookmark.setVisibility(View.VISIBLE);
        ArrayList<ItemModel> list = new ArrayList<>();

        bookmarksRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                binding.progressBarBookmark.setVisibility(View.GONE);
                if (snapshot.exists()) {
                    for (DataSnapshot item : snapshot.getChildren()) {
                        ItemModel model = item.getValue(ItemModel.class);
                        if (model != null) list.add(model);
                    }

                    // Hiển thị dữ liệu bookmark vào RecyclerView
                    if (!list.isEmpty()) {
                        binding.favoritesViewCategory.setLayoutManager(
                                new LinearLayoutManager(BmarkActivity.this, LinearLayoutManager.HORIZONTAL, false)
                        );
                        RecyclerView.Adapter adapter = new PopularAdapter(list);
                        binding.favoritesViewCategory.setAdapter(adapter);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                binding.progressBarBookmark.setVisibility(View.GONE);
            }
        });
    }
}




