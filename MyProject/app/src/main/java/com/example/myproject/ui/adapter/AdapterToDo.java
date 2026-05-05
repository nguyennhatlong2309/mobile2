package com.example.myproject.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myproject.R;
import com.example.myproject.data.model.ToDo;

import java.util.List;

public class AdapterToDo extends RecyclerView.Adapter<AdapterToDo.ToDoViewHolder> {

    private List<ToDo> toDoList;
    private OnTodoActionListener listener;

    public interface OnTodoActionListener {
        void onCheckChanged(int position, boolean isChecked);
        void onEditClick(int position);
        void onDeleteClick(int position);
    }

    public void setOnTodoActionListener(OnTodoActionListener listener) {
        this.listener = listener;
    }

    public AdapterToDo(List<ToDo> toDoList) {
        this.toDoList = toDoList;
    }

    @NonNull
    @Override
    public ToDoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_todo_list, parent, false);
        return new ToDoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ToDoViewHolder holder, int position) {
        ToDo currentItem = toDoList.get(position);

        holder.tvTitle.setText(currentItem.getTitle());
        holder.tvTime.setText(currentItem.getTime());
        holder.tvCategory.setText(currentItem.getCategory());
        holder.tvPriority.setText(String.valueOf(currentItem.getPriority()));
        holder.radioBtn.setChecked(currentItem.isDone());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(position);
            }
        });

        holder.radioBtn.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCheckChanged(position, holder.radioBtn.isChecked());
            }
        });
    }

    @Override
    public int getItemCount() {
        return toDoList.size();
    }

    public static class ToDoViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvTime, tvCategory, tvPriority;
        RadioButton radioBtn;

        public ToDoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            radioBtn = itemView.findViewById(R.id.radioBtn);
        }
    }
}
