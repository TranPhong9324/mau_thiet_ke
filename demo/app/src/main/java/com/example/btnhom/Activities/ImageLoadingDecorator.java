package com.example.btnhom.Activities;

import android.content.Context;
import com.bumptech.glide.Glide;
import com.example.btnhom.Model.ItemModel;
import com.example.btnhom.R;
import com.example.btnhom.databinding.ActivityTickerBinding;

public class ImageLoadingDecorator extends TickerViewDecorator {
    private ActivityTickerBinding binding;

    public ImageLoadingDecorator(TickerView decoratedView, ActivityTickerBinding binding) {
        super(decoratedView);
        this.binding = binding;
    }

    @Override
    public void initialize(Context context, ItemModel itemModel) {
        super.initialize(context, itemModel);
        Glide.with(context)
                .load(itemModel.getPic())
                .placeholder(R.drawable.ic_user) // Thêm placeholder nếu cần
                .error(R.drawable.ic_user) // Thêm error image nếu cần
                .into(binding.pic);
        Glide.with(context)
                .load(itemModel.getTourGuidePic())
                .placeholder(R.drawable.ic_user)
                .error(R.drawable.ic_user)
                .into(binding.profile);
    }
}
