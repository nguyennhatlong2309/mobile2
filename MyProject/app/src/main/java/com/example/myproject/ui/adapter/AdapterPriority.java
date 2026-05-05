package com.example.myproject.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myproject.R;

public class AdapterPriority extends RecyclerView.Adapter<AdapterPriority.ViewHolder> {

    private int selectedPosition = 0;
    private OnPrioritySelectedListener listener;

    public interface OnPrioritySelectedListener {
        void onPrioritySelected(int priority);
    }

    public void setOnPrioritySelectedListener(OnPrioritySelectedListener listener) {
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        int priorityValue = position + 1;
        holder.textView.setText(String.valueOf(priorityValue));
        holder.imageView.setImageResource(R.drawable.ic_flag);

        if (selectedPosition == position) {
            holder.cardView.setCardBackgroundColor(0xFF8687E7);
        } else {
            holder.cardView.setCardBackgroundColor(0xFF272727);
        }

        holder.itemView.setOnClickListener(v -> {
            int oldPosition = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(oldPosition);
            notifyItemChanged(selectedPosition);
            if (listener != null) {
                listener.onPrioritySelected(selectedPosition + 1);
            }
        });
    }

    @Override
    public int getItemCount() { return 10; }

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
