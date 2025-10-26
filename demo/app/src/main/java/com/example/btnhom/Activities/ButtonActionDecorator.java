package com.example.btnhom.Activities;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.example.btnhom.Model.ItemModel;
import com.example.btnhom.databinding.ActivityTickerBinding;

public class ButtonActionDecorator extends TickerViewDecorator {
    private ActivityTickerBinding binding;
    private TickerActivity activity;
    private static final int CALL_PERMISSION_REQUEST_CODE = 100;
    private static final int SMS_PERMISSION_REQUEST_CODE = 101;

    public ButtonActionDecorator(TickerView decoratedView, ActivityTickerBinding binding, TickerActivity activity) {
        super(decoratedView);
        this.binding = binding;
        this.activity = activity;
    }
    @Override
    public void initialize(Context context, ItemModel itemModel) {
        super.initialize(context, itemModel);

        // Nút back
        binding.backBtn.setOnClickListener(v -> activity.onBackPressed());

        // Nút message
        binding.messageBtn.setOnClickListener(view -> {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED) {
                Intent sendIntent = new Intent(Intent.ACTION_VIEW);
                sendIntent.setData(Uri.parse("sms:" + itemModel.getTourGuidePhone()));
                sendIntent.putExtra("sms_body", "type tour message");
                context.startActivity(sendIntent);
            } else {
                ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_REQUEST_CODE);
            }
        });
        // Nút call
        binding.callBtn.setOnClickListener(view -> {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
                String phone = itemModel.getTourGuidePhone();
                Intent intent = new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null));
                context.startActivity(intent);
            } else {
                ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.CALL_PHONE}, CALL_PERMISSION_REQUEST_CODE);
            }
        });

        // Nút download ticket (button2)
        binding.button2.setOnClickListener(view -> {
            // TODO: Thêm logic để tải vé (ví dụ: tạo PDF, lưu vào bộ nhớ, hoặc mở link tải)
            Toast.makeText(context, "Download ticket clicked", Toast.LENGTH_SHORT).show();
        });
    }
}
