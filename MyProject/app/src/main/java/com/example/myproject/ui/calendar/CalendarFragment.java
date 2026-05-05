package com.example.myproject.ui.calendar;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myproject.R;
import com.example.myproject.SessionManager;
import com.example.myproject.data.DatabaseHelper;
import com.example.myproject.data.model.NameNumOfDay;
import com.example.myproject.data.model.ToDo;
import com.example.myproject.ui.adapter.AdapterNameNumDay;
import com.example.myproject.ui.adapter.AdapterToDo;
import com.example.myproject.ui.index.IndexFragment;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class CalendarFragment extends Fragment {

    private ConstraintLayout content;
    private RecyclerView rvNameNumDay, rvListToDo;
    private TextView tvMonth, tvYear, btnToday, btnComplete;
    private AdapterToDo todoAdapter;
    private List<ToDo> currentTodoList = new ArrayList<>();
    /** Ngày đang chọn để xem task */
    private LocalDate selectedDate = LocalDate.now();
    /** Mốc tháng đang hiển thị trên dải ngày (luôn là ngày 1 của tháng đó) */
    private LocalDate viewingAnchor = LocalDate.now().withDayOfMonth(1);
    private boolean showingComplete = false;
    private int currentUserId;

    public CalendarFragment() {}

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getParentFragmentManager().setFragmentResultListener(IndexFragment.REQUEST_KEY_TASKS_CHANGED, this, (requestKey, bundle) -> {
            if (getContext() == null || rvListToDo == null) return;
            if (showingComplete) {
                loadCompletedTodos();
            } else {
                loadTodosForDate(selectedDate);
            }
        });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.page_calendar, container, false);
        content = (ConstraintLayout) view;

        currentUserId = SessionManager.getInstance(requireContext()).getUserId();
        viewingAnchor = selectedDate.withDayOfMonth(1);
        initViews(view);
        setupMonthNavigation(view);
        setupTabs(view);
        applyMonthView();

        return view;
    }

    private void initViews(View view) {
        rvNameNumDay = view.findViewById(R.id.rvNameNumDay);
        rvListToDo = view.findViewById(R.id.rvListToDo);
        tvMonth = view.findViewById(R.id.tvMonth);
        tvYear = view.findViewById(R.id.tvYear);
    }

    private void setupMonthNavigation(View view) {
        view.findViewById(R.id.btnPrevMonth).setOnClickListener(v -> shiftDisplayedMonth(-1));
        view.findViewById(R.id.btnNextMonth).setOnClickListener(v -> shiftDisplayedMonth(1));
        view.findViewById(R.id.layoutMonthYear).setOnClickListener(v -> openPickDateDialog());
    }

    /** Chuyển tháng trên lịch; giữ số ngày nếu có trong tháng mới (vd 31/1 → 28/2). */
    private void shiftDisplayedMonth(int deltaMonths) {
        viewingAnchor = viewingAnchor.plusMonths(deltaMonths).withDayOfMonth(1);
        int wantDay = selectedDate.getDayOfMonth();
        int maxDay = viewingAnchor.lengthOfMonth();
        selectedDate = viewingAnchor.withDayOfMonth(Math.min(wantDay, maxDay));
        applyMonthView();
    }

    private int initialDayForPicker() {
        if (selectedDate.getYear() == viewingAnchor.getYear()
                && selectedDate.getMonth() == viewingAnchor.getMonth()) {
            return selectedDate.getDayOfMonth();
        }
        return 1;
    }

    private void openPickDateDialog() {
        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (picker, year, month, dayOfMonth) -> {
                    selectedDate = LocalDate.of(year, month + 1, dayOfMonth);
                    viewingAnchor = selectedDate.withDayOfMonth(1);
                    applyMonthView();
                },
                viewingAnchor.getYear(),
                viewingAnchor.getMonthValue() - 1,
                initialDayForPicker()
        );
        dialog.setTitle(getString(R.string.calendar_pick_date));
        dialog.show();
    }

    /** Vẽ lại header tháng, dải ngày (cả tháng), cuộn tới ngày đang chọn, load task. */
    private void applyMonthView() {
        updateMonthHeader(viewingAnchor);
        renderNameNumDayStrip();
        if (!showingComplete) {
            loadTodosForDate(selectedDate);
        }
    }

    private void setupTabs(View view) {
        btnToday = view.findViewById(R.id.btnToday);
        btnComplete = view.findViewById(R.id.btnComplete);

        btnToday.setOnClickListener(v -> {
            if (showingComplete) {
                showingComplete = false;
                updateTabStyle();
                selectedDate = LocalDate.now();
                viewingAnchor = selectedDate.withDayOfMonth(1);
                applyMonthView();
            } else {
                selectedDate = LocalDate.now();
                viewingAnchor = selectedDate.withDayOfMonth(1);
                applyMonthView();
            }
        });

        btnComplete.setOnClickListener(v -> {
            if (!showingComplete) {
                showingComplete = true;
                updateTabStyle();
                loadCompletedTodos();
            }
        });
    }

    private void updateTabStyle() {
        if (showingComplete) {
            btnComplete.setBackgroundResource(R.drawable.bg_btn_being_choose);
            btnToday.setBackgroundResource(R.drawable.bg_btn);
        } else {
            btnToday.setBackgroundResource(R.drawable.bg_btn_being_choose);
            btnComplete.setBackgroundResource(R.drawable.bg_btn);
        }
    }

    private void updateMonthHeader(LocalDate anyDayInMonth) {
        tvMonth.setText(anyDayInMonth.getMonth().name().substring(0, 3).toUpperCase());
        tvYear.setText(String.valueOf(anyDayInMonth.getYear()));
    }

    private void renderNameNumDayStrip() {
        AdapterNameNumDay.OnItemClickListener listener = (position, model) -> {
            selectedDate = model.getDate();
            if (!showingComplete) {
                loadTodosForDate(selectedDate);
            }
        };

        List<NameNumOfDay> days = buildDaysForMonth(viewingAnchor, selectedDate);
        rvNameNumDay.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        AdapterNameNumDay itemAdapter = new AdapterNameNumDay(days, listener);
        rvNameNumDay.setAdapter(itemAdapter);

        int idx = selectedDate.getDayOfMonth() - 1;
        rvNameNumDay.post(() -> {
            LinearLayoutManager lm = (LinearLayoutManager) rvNameNumDay.getLayoutManager();
            if (lm != null && idx >= 0 && idx < days.size()) {
                lm.scrollToPositionWithOffset(Math.max(0, idx - 2), 0);
            }
        });
    }

    private List<NameNumOfDay> buildDaysForMonth(LocalDate monthFirstDay, LocalDate selected) {
        LocalDate first = monthFirstDay.withDayOfMonth(1);
        List<NameNumOfDay> listDate = new ArrayList<>();
        int maxDayInMonth = first.lengthOfMonth();
        for (int i = 1; i <= maxDayInMonth; i++) {
            LocalDate d = first.withDayOfMonth(i);
            NameNumOfDay model = new NameNumOfDay(d);
            model.setSelected(d.equals(selected));
            listDate.add(model);
        }
        return listDate;
    }

    private void loadTodosForDate(LocalDate date) {
        String dateStr = date.format(DateTimeFormatter.ISO_LOCAL_DATE);
        List<ToDo> list = DatabaseHelper.getInstance(requireContext()).getTodosByUserAndDate(currentUserId, dateStr);
        currentTodoList = list;
        renderTodoList(list);
    }

    private void loadCompletedTodos() {
        List<ToDo> list = DatabaseHelper.getInstance(requireContext()).getCompletedTodos(currentUserId);
        currentTodoList = list;
        renderTodoList(list);
    }

    private void renderTodoList(List<ToDo> listToDo) {
        rvListToDo.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        todoAdapter = new AdapterToDo(listToDo);
        todoAdapter.setOnTodoActionListener(new AdapterToDo.OnTodoActionListener() {
            @Override
            public void onCheckChanged(int position, boolean isChecked) {
                ToDo todo = listToDo.get(position);
                DatabaseHelper.getInstance(requireContext()).markTodoDone(todo.getId(), isChecked);
                if (isChecked && showingComplete) {
                    loadCompletedTodos();
                } else if (isChecked) {
                    Toast.makeText(getContext(), "Task completed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onEditClick(int position) {
                ToDo todo = listToDo.get(position);
                showEditDialog(todo, position);
            }

            @Override
            public void onDeleteClick(int position) {
                ToDo todo = listToDo.get(position);
                confirmDelete(todo, position);
            }
        });
        rvListToDo.setAdapter(todoAdapter);
    }

    private void showEditDialog(ToDo todo, int position) {
        com.google.android.material.bottomsheet.BottomSheetDialog dialog =
                new com.google.android.material.bottomsheet.BottomSheetDialog(requireContext());
        View editView = getLayoutInflater().inflate(R.layout.dialog_edit_task, null);
        dialog.setContentView(editView);

        EditText edtTitle = editView.findViewById(R.id.edtTaskTitle);
        EditText edtDesc = editView.findViewById(R.id.edtTaskDesc);
        android.widget.Button btnSave = editView.findViewById(R.id.btnSaveTask);
        android.widget.Button btnDelete = editView.findViewById(R.id.btnDeleteTask);

        edtTitle.setText(todo.getTitle());
        edtDesc.setText(todo.getDescrips());

        btnSave.setOnClickListener(v -> {
            String newTitle = edtTitle.getText().toString().trim();
            String newDesc = edtDesc.getText().toString().trim();
            if (!newTitle.isEmpty()) {
                todo.setTitle(newTitle);
                todo.setDescrips(newDesc);
                DatabaseHelper.getInstance(requireContext()).updateTodo(todo);
                if (showingComplete) {
                    loadCompletedTodos();
                } else {
                    loadTodosForDate(selectedDate);
                }
                dialog.dismiss();
                Toast.makeText(getContext(), "Task updated", Toast.LENGTH_SHORT).show();
            } else {
                edtTitle.setError("Title required");
            }
        });

        btnDelete.setOnClickListener(v -> {
            dialog.dismiss();
            confirmDelete(todo, position);
        });

        dialog.show();
    }

    private void confirmDelete(ToDo todo, int position) {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Delete Task")
                .setMessage("Delete \"" + todo.getTitle() + "\"?")
                .setPositiveButton("Delete", (d, w) -> {
                    DatabaseHelper.getInstance(requireContext()).deleteTodo(todo.getId());
                    if (showingComplete) {
                        loadCompletedTodos();
                    } else {
                        loadTodosForDate(selectedDate);
                    }
                    Toast.makeText(getContext(), "Task deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public ConstraintLayout getContent() {
        return content;
    }
}
