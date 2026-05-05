package com.example.myproject.ui.adapter;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myproject.data.model.NameNumOfDay;
import com.example.myproject.R;

import java.util.List;

public class AdapterNameNumDay extends RecyclerView.Adapter<AdapterNameNumDay.NameNumDayViewHolder> {

    private List<NameNumOfDay> list;
    private OnItemClickListener listener;
    private int selectedPosition = -1;

    public interface OnItemClickListener {
        void onItemClick(int position, NameNumOfDay model);
    }

    public AdapterNameNumDay(List<NameNumOfDay> list, OnItemClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public NameNumDayViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.adapter_name_num_day, parent, false);
        return new NameNumDayViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NameNumDayViewHolder holder, int position) {
        NameNumOfDay item = list.get(position);



        String dayName = item.getDate().getDayOfWeek().toString().substring(0,3);
        holder.tvDayName.setText(dayName);
        if (dayName.equals("SUN") || dayName.equals("SAT")){
            holder.tvDayName.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                    R.color.red));
        } else {
            holder.tvDayName.setTextColor(ContextCompat.getColor(
                    holder.itemView.getContext(), R.color.white));
        }

        holder.tvDateNumber.setText(String.valueOf(item.getDate().getDayOfMonth()));

        // Hiển thị chấm sự kiện (dotEvent)
        holder.dotEvent.setVisibility(item.isHasEvent() ? View.VISIBLE : View.GONE);

        // Xử lý trạng thái được chọn (Selected)
        if (item.isSelected()) {
            holder.itemView.setBackgroundResource(R.drawable.bg_selected_day);
            // Bạn nên tạo thêm drawable này
        } else {
            holder.itemView.setBackgroundResource(R.drawable.item_date_background);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(position, item);
                Log.d("Sendtask", "da click vao phan tu thu : " + position);
                setSlectedPossition(position,item);

            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class NameNumDayViewHolder extends RecyclerView.ViewHolder {
        TextView tvDayName, tvDateNumber;
        View dotEvent;
        public NameNumDayViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDayName = itemView.findViewById(R.id.tvDayName);
            tvDateNumber = itemView.findViewById(R.id.tvDateNumber);
            dotEvent = itemView.findViewById(R.id.dotEvent);

        }
    }

    public void setSlectedPossition(int newPosition, NameNumOfDay model){
        int oldPosition = selectedPosition;
        selectedPosition = newPosition;
        if (oldPosition != -1){
            this.list.get(oldPosition).setSelected(false);
            notifyItemChanged(oldPosition);
        }
        model.setSelected(true);
        notifyItemChanged(selectedPosition);
    }
}