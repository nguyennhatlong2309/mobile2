package com.example.myproject.ui.input;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myproject.CategoryAdapter;
import com.example.myproject.R;
import com.example.myproject.SessionManager;
import com.example.myproject.data.DatabaseHelper;
import com.example.myproject.data.model.ToDo;
import com.example.myproject.ui.adapter.AdapterPriority;
import com.example.myproject.ui.index.IndexFragment;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.time.LocalDate;
import java.util.Calendar;

public class InputDialog extends BottomSheetDialogFragment {

    private EditText edtTaskTitle, edtTaskDesc;
    private ImageView btnSend;
    private TextView tvSelectedDate, tvSelectedTime, tvSelectedCategory, tvSelectedPriority;

    private String selectedCategory = "General";
    private String selectedDate = "";
    private String selectedTime = "";
    private int selectedPriority = 1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_add_task, container, false);

        edtTaskTitle = view.findViewById(R.id.edtTaskTitle);
        edtTaskDesc = view.findViewById(R.id.edtTaskDesc);
        btnSend = view.findViewById(R.id.btnSendTask);
        tvSelectedDate = view.findViewById(R.id.tvSelectedDate);
        tvSelectedTime = view.findViewById(R.id.tvSelectedTime);
        tvSelectedCategory = view.findViewById(R.id.tvSelectedCategory);
        tvSelectedPriority = view.findViewById(R.id.tvSelectedPriority);

        setupListeners(view);
        return view;
    }

    private void setupListeners(View view) {
        view.findViewById(R.id.imgSetTimer).setOnClickListener(b -> pickDateTime());
        view.findViewById(R.id.imgSetTag).setOnClickListener(b -> showCategoryDialog());
        view.findViewById(R.id.imgSetPriority).setOnClickListener(b -> showPriorityDialog());
        btnSend.setOnClickListener(b -> saveTask());
    }

    private void pickDateTime() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePicker = new DatePickerDialog(requireContext(),
                (v, year, month, dayOfMonth) -> {
                    selectedDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    tvSelectedDate.setText(String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year));

                    TimePickerDialog timePicker = new TimePickerDialog(requireContext(),
                            (v1, hourOfDay, minute) -> {
                                selectedTime = String.format("%02d:%02d", hourOfDay, minute);
                                tvSelectedTime.setText(String.format("%02d:%02d", hourOfDay, minute));
                            },
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            true);
                    timePicker.show();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        datePicker.show();
    }

    private void showCategoryDialog() {
        String[] names = {"Grocery", "Work", "Sport", "Design", "University", "Social", "Music", "Health", "Movie", "Home"};
        int[] icons = {R.drawable.ic_bread, R.drawable.ic_work, R.drawable.ic_sport, R.drawable.ic_design,
                R.drawable.ic_study, R.drawable.ic_social, R.drawable.ic_music, R.drawable.ic_health,
                R.drawable.ic_movie, R.drawable.ic_home};
        int[] colors = {0xFFCCFF80, 0xFFFF9680, 0xFF80FFFF, 0xFF80FFD9, 0xFF809CFF,
                0xFFFF80EB, 0xFFFC80FF, 0xFF80FFA3, 0xFF80D1FF, 0xFFFFCC80};

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_category, null);
        RecyclerView rv = dialogView.findViewById(R.id.rvCategoryDialog);
        rv.setLayoutManager(new GridLayoutManager(getContext(), 3));

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        CategoryAdapter adapter = new CategoryAdapter(names, icons, colors);
        adapter.setOnCategorySelectedListener(name -> {
            selectedCategory = name;
            tvSelectedCategory.setText(name);
            dialog.dismiss();
        });
        rv.setAdapter(adapter);

        dialogView.findViewById(R.id.btnChoose).setOnClickListener(v -> dialog.dismiss());
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        dialog.show();
    }

    private void showPriorityDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_category, null);
        RecyclerView rv = dialogView.findViewById(R.id.rvCategoryDialog);
        rv.setLayoutManager(new GridLayoutManager(getContext(), 3));

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        AdapterPriority adapter = new AdapterPriority();
        adapter.setOnPrioritySelectedListener(priority -> {
            selectedPriority = priority;
            tvSelectedPriority.setText(String.valueOf(priority));
            dialog.dismiss();
        });
        rv.setAdapter(adapter);

        dialogView.findViewById(R.id.btnChoose).setOnClickListener(v -> dialog.dismiss());
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        dialog.show();
    }

    private void saveTask() {
        String title = edtTaskTitle.getText().toString().trim();
        String desc = edtTaskDesc.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            edtTaskTitle.setError("Title is required");
            return;
        }

        int userId = SessionManager.getInstance(requireContext()).getUserId();
        ToDo todo = new ToDo(selectedCategory, title, desc,
                selectedTime.isEmpty() ? "" : selectedTime,
                selectedDate.isEmpty() ? LocalDate.now().toString() : selectedDate,
                selectedPriority, false);

        long id = DatabaseHelper.getInstance(requireContext()).insertTodo(todo, userId);
        if (id > 0) {
            Toast.makeText(getContext(), "Task saved", Toast.LENGTH_SHORT).show();
            getParentFragmentManager().setFragmentResult(IndexFragment.REQUEST_KEY_TASKS_CHANGED, new Bundle());
        } else {
            Toast.makeText(getContext(), "Failed to save task", Toast.LENGTH_SHORT).show();
        }
        dismiss();
    }
}
