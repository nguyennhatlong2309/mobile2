package com.example.myproject;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    private String[] names;
    private int[] icons;
    private int[] bgColors;
    private OnCategorySelectedListener listener;

    public interface OnCategorySelectedListener {
        void onCategorySelected(String name);
    }

    public void setOnCategorySelectedListener(OnCategorySelectedListener listener) {
        this.listener = listener;
    }

    public CategoryAdapter(String[] names, int[] icons, int[] bgColors) {
        this.names = names;
        this.icons = icons;
        this.bgColors = bgColors;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        holder.textView.setText(names[position]);
        holder.imageView.setImageResource(icons[position]);
        holder.cardView.setCardBackgroundColor(bgColors[position]);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCategorySelected(names[position]);
            }
        });
    }

    @Override
    public int getItemCount() { return names.length; }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView textView;
        CardView cardView;

        public ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imgIcon);
            textView = itemView.findViewById(R.id.txtCategoryName);
            cardView = itemView.findViewById(R.id.cardIcon);
        }
    }
}
