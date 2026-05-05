package com.example.myproject.ui.index;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myproject.R;
import com.example.myproject.data.model.ToDo;

import java.util.ArrayList;
import java.util.List;

public class IndexOverviewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_EMPTY = 1;
    private static final int TYPE_TASK = 2;

    private final List<Row> rows = new ArrayList<>();

    public void setRows(List<Row> newRows) {
        rows.clear();
        rows.addAll(newRows);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_HEADER) {
            View v = inflater.inflate(R.layout.index_section_header, parent, false);
            return new HeaderVH(v);
        }
        if (viewType == TYPE_EMPTY) {
            View v = inflater.inflate(R.layout.index_section_empty, parent, false);
            return new EmptyVH(v);
        }
        View v = inflater.inflate(R.layout.adapter_todo_list, parent, false);
        return new TaskVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Row row = rows.get(position);
        if (holder instanceof HeaderVH) {
            ((HeaderVH) holder).bind(((HeaderRow) row).title);
        } else if (holder instanceof EmptyVH) {
            ((EmptyVH) holder).bind(((EmptyRow) row).message);
        } else if (holder instanceof TaskVH) {
            ((TaskVH) holder).bind(((TaskRow) row).todo);
        }
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    @Override
    public int getItemViewType(int position) {
        Row row = rows.get(position);
        if (row instanceof HeaderRow) return TYPE_HEADER;
        if (row instanceof EmptyRow) return TYPE_EMPTY;
        return TYPE_TASK;
    }

    public abstract static class Row {}

    public static class HeaderRow extends Row {
        public final String title;
        public HeaderRow(String title) { this.title = title; }
    }

    public static class EmptyRow extends Row {
        public final String message;
        public EmptyRow(String message) { this.message = message; }
    }

    public static class TaskRow extends Row {
        public final ToDo todo;
        public TaskRow(ToDo todo) { this.todo = todo; }
    }

    static class HeaderVH extends RecyclerView.ViewHolder {
        final TextView tv;
        HeaderVH(@NonNull View itemView) {
            super(itemView);
            tv = (TextView) itemView;
        }
        void bind(String title) { tv.setText(title); }
    }

    static class EmptyVH extends RecyclerView.ViewHolder {
        final TextView tv;
        EmptyVH(@NonNull View itemView) {
            super(itemView);
            tv = (TextView) itemView;
        }
        void bind(String message) { tv.setText(message); }
    }

    static class TaskVH extends RecyclerView.ViewHolder {
        final TextView tvTitle, tvTime, tvCategory, tvPriority;
        final RadioButton radioBtn;

        TaskVH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            radioBtn = itemView.findViewById(R.id.radioBtn);
        }

        void bind(ToDo todo) {
            tvTitle.setText(todo.getTitle());
            String time = todo.getTime();
            String date = todo.getDate();
            if (date != null && !date.isEmpty()) {
                tvTime.setText(date + (time != null && !time.isEmpty() ? " · " + time : ""));
            } else {
                tvTime.setText(time != null ? time : "");
            }
            tvCategory.setText(todo.getCategory());
            tvPriority.setText(String.valueOf(todo.getPriority()));
            radioBtn.setChecked(todo.isDone());
            radioBtn.setClickable(false);
            itemView.setOnClickListener(null);
        }
    }
}
