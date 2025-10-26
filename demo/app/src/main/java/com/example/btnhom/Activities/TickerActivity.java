package com.example.btnhom.Activities;

import android.content.Intent;
import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import com.example.btnhom.Model.ItemModel;
import com.example.btnhom.databinding.ActivityTickerBinding;

public class TickerActivity extends AppCompatActivity {
    private ActivityTickerBinding binding;
    private ItemModel object;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityTickerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getIntentExtra();
        setVariable();
    }

    private void setVariable() {
        if (object == null) {
            finish(); // Thoát nếu object null
            return;
        }
        // Tạo chuỗi decorator
        TickerView tickerView = new BasicTickerView(binding);
        tickerView = new ImageLoadingDecorator(tickerView, binding);
        tickerView = new TextSettingDecorator(tickerView, binding);
        tickerView = new ButtonActionDecorator(tickerView, binding, this);
        // Khởi tạo giao diện
        tickerView.initialize(this, object);
    }
    private void getIntentExtra() {
        object = (ItemModel) getIntent().getSerializableExtra("object");
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}