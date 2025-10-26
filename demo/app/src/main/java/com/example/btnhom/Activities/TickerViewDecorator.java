package com.example.btnhom.Activities;

import android.content.Context;
import com.example.btnhom.Model.ItemModel;

public abstract class TickerViewDecorator implements TickerView {
    protected TickerView decoratedView;

    public TickerViewDecorator(TickerView decoratedView) {
        this.decoratedView = decoratedView;
    }

    @Override
    public void initialize(Context context, ItemModel itemModel) {
        decoratedView.initialize(context, itemModel);
    }
}