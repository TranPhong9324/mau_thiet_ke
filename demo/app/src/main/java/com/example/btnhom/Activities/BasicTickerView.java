package com.example.btnhom.Activities;

import android.content.Context;
import com.example.btnhom.Model.ItemModel;
import com.example.btnhom.databinding.ActivityTickerBinding;

public class BasicTickerView implements TickerView {
    protected ActivityTickerBinding binding;
    protected ItemModel itemModel;

    public BasicTickerView(ActivityTickerBinding binding) {
        this.binding = binding;
    }

    @Override
    public void initialize(Context context, ItemModel itemModel) {
        this.itemModel = itemModel;
    }
}
