package com.example.pocketarcade;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pocketarcade.databinding.RowRandomItemBinding;

import java.util.List;

final class RandomizerAdapter extends RecyclerView.Adapter<RandomizerAdapter.ItemViewHolder> {
    interface OnItemLongClickListener {
        void onItemLongClick(int position);
    }

    private final List<RandomItem> items;
    private final OnItemLongClickListener longClickListener;

    RandomizerAdapter(List<RandomItem> items, OnItemLongClickListener longClickListener) {
        this.items = items;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        RowRandomItemBinding rowBinding = RowRandomItemBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ItemViewHolder(rowBinding);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        RandomItem item = items.get(position);
        holder.binding.itemValue.setText(item.value);
        holder.binding.itemCategory.setText(item.category);
        holder.binding.getRoot().setOnLongClickListener(view -> {
            int currentPosition = holder.getBindingAdapterPosition();
            if (currentPosition == RecyclerView.NO_POSITION) return true;
            longClickListener.onItemLongClick(currentPosition);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class ItemViewHolder extends RecyclerView.ViewHolder {
        final RowRandomItemBinding binding;

        ItemViewHolder(RowRandomItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
