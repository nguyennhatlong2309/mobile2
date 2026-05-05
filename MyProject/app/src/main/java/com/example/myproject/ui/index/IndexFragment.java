package com.example.myproject.ui.index;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myproject.R;
import com.example.myproject.SessionManager;
import com.example.myproject.data.DatabaseHelper;
import com.example.myproject.data.model.ToDo;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class IndexFragment extends Fragment {

    public static final String REQUEST_KEY_TASKS_CHANGED = "tasks_changed";

    private TextView tvPendingCount, tvCompletedCount;
    private RecyclerView rvIndexList;
    private LinearLayout layoutEmptyState;
    private IndexOverviewAdapter overviewAdapter;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getParentFragmentManager().setFragmentResultListener(REQUEST_KEY_TASKS_CHANGED, this, (requestKey, bundle) -> refreshFromDb());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.page_index, container, false);

        tvPendingCount = view.findViewById(R.id.tvPendingCount);
        tvCompletedCount = view.findViewById(R.id.tvCompletedCount);
        rvIndexList = view.findViewById(R.id.rvIndexList);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);

        overviewAdapter = new IndexOverviewAdapter();
        rvIndexList.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvIndexList.setAdapter(overviewAdapter);

        refreshFromDb();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshFromDb();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden) {
            refreshFromDb();
        }
    }

    private void refreshFromDb() {
        View view = getView();
        if (view == null) return;

        int userId = SessionManager.getInstance(requireContext()).getUserId();
        List<ToDo> allTodos = DatabaseHelper.getInstance(requireContext()).getTodosByUser(userId);

        List<ToDo> pending = new ArrayList<>();
        List<ToDo> completed = new ArrayList<>();
        for (ToDo t : allTodos) {
            if (t.isDone()) {
                completed.add(t);
            } else {
                pending.add(t);
            }
        }

        if (tvPendingCount != null) tvPendingCount.setText(String.valueOf(pending.size()));
        if (tvCompletedCount != null) tvCompletedCount.setText(String.valueOf(completed.size()));

        LocalDate today = LocalDate.now();
        List<ToDo> overdue = new ArrayList<>();
        List<ToDo> upcoming = new ArrayList<>();
        for (ToDo t : pending) {
            LocalDate d = parseTodoDate(t.getDate());
            if (d != null && d.isBefore(today)) {
                overdue.add(t);
            } else {
                upcoming.add(t);
            }
        }
        Collections.sort(overdue, Comparator.comparing(IndexFragment::todoSortDate).thenComparing(ToDo::getTitle));
        Collections.sort(upcoming, Comparator.comparing(IndexFragment::todoSortDate).thenComparing(ToDo::getTitle));

        Collections.sort(completed, (a, b) -> Integer.compare(b.getId(), a.getId()));

        boolean hasAnyTask = !allTodos.isEmpty();
        if (layoutEmptyState != null) {
            layoutEmptyState.setVisibility(hasAnyTask ? View.GONE : View.VISIBLE);
        }
        if (rvIndexList != null) {
            rvIndexList.setVisibility(hasAnyTask ? View.VISIBLE : View.GONE);
        }

        if (!hasAnyTask) return;

        List<IndexOverviewAdapter.Row> rows = new ArrayList<>();
        rows.add(new IndexOverviewAdapter.HeaderRow(getString(R.string.index_section_overdue)));
        if (overdue.isEmpty()) {
            rows.add(new IndexOverviewAdapter.EmptyRow(getString(R.string.index_no_overdue)));
        } else {
            for (ToDo t : overdue) {
                rows.add(new IndexOverviewAdapter.TaskRow(t));
            }
        }
        rows.add(new IndexOverviewAdapter.HeaderRow(getString(R.string.index_section_upcoming)));
        if (upcoming.isEmpty()) {
            rows.add(new IndexOverviewAdapter.EmptyRow(getString(R.string.index_no_upcoming)));
        } else {
            for (ToDo t : upcoming) {
                rows.add(new IndexOverviewAdapter.TaskRow(t));
            }
        }
        rows.add(new IndexOverviewAdapter.HeaderRow(getString(R.string.index_section_completed)));
        if (completed.isEmpty()) {
            rows.add(new IndexOverviewAdapter.EmptyRow(getString(R.string.index_no_completed)));
        } else {
            for (ToDo t : completed) {
                rows.add(new IndexOverviewAdapter.TaskRow(t));
            }
        }
        overviewAdapter.setRows(rows);
    }

    private static LocalDate parseTodoDate(String raw) {
        if (raw == null || raw.isEmpty()) return null;
        try {
            return LocalDate.parse(raw);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static LocalDate todoSortDate(ToDo t) {
        LocalDate d = parseTodoDate(t.getDate());
        return d != null ? d : LocalDate.MIN;
    }
}
