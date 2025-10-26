package com.example.btnhom.Adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.btnhom.Activities.DetailActivity;
import com.example.btnhom.Activities.ExplorerActivity;
import com.example.btnhom.Model.ItemModel;
import com.example.btnhom.databinding.ViewholderPopularBinding;

import java.util.ArrayList;
import java.util.List;

public class PopularAdapter extends RecyclerView.Adapter<PopularAdapter.Viewholder> {
    ViewholderPopularBinding binding;
    ArrayList<ItemModel> items;
    Context context;
    private ArrayList<ItemModel> list;

    public PopularAdapter(ArrayList<ItemModel> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public PopularAdapter.Viewholder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        binding = ViewholderPopularBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        context = parent.getContext();
        return new Viewholder(binding);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull PopularAdapter.Viewholder holder, int position) {
        ItemModel item = items.get(position);

        holder.binding.titleTxt.setText(item.getTitle());
        holder.binding.priceTxt.setText(item.getPrice() + "$/Night");
        holder.binding.addressTxt.setText(item.getAddress());
        holder.binding.scoreTxt.setText("" + item.getScore());

        Glide.with(context).load(item.getPic().get(0)).into(holder.binding.pic);

        // Mở DetailActivity khi nhấn vào item
        holder.itemView.setOnClickListener(view -> {
            Intent intent = new Intent(context, DetailActivity.class);
            intent.putExtra("object", item);
            context.startActivity(intent);
        });

        // Mở ExplorerActivity khi nhấn vào địa chỉ
        holder.binding.addressTxt.setOnClickListener(v -> {
            double latitude = item.getLatitude();
            double longitude = item.getLongitude();

            Intent intent = new Intent(context, ExplorerActivity.class);
            intent.putExtra("destination_lat", latitude);
            intent.putExtra("destination_lng", longitude);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public class Viewholder extends RecyclerView.ViewHolder {
        ViewholderPopularBinding binding;

        public Viewholder(ViewholderPopularBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
    public void updateData(List<ItemModel> newList) {
        this.list = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

}
