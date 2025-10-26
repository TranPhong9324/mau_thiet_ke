package com.example.btnhom.Activities;

import android.content.Context;
import com.example.btnhom.Model.ItemModel;
import com.example.btnhom.databinding.ActivityTickerBinding;

public class TextSettingDecorator extends TickerViewDecorator {
    private ActivityTickerBinding binding;

    public TextSettingDecorator(TickerView decoratedView, ActivityTickerBinding binding) {
        super(decoratedView);
        this.binding = binding;
    }

    @Override
    public void initialize(Context context, ItemModel itemModel) {
        super.initialize(context, itemModel);
        binding.titleTxt.setText(itemModel.getTitle());
        binding.durationTxt.setText(itemModel.getDuration());
        binding.tourGuideNameTxt.setText(itemModel.getTourGuideName());
        binding.timeTxt.setText(itemModel.getTimeTour());
        binding.timeTourGuideTxt.setText(itemModel.getDateTour());
        // Nếu cần hiển thị số lượng khách, thêm vào ItemModel và set ở đây
        binding.guestTxt.setText("1"); // Giả sử số lượng khách là 1, thay bằng itemModel.getGuestCount() nếu có
    }
}