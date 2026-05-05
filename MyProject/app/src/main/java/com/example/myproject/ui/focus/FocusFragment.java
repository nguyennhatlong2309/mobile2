package com.example.myproject.ui.focus;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;

import com.example.myproject.R;
import com.example.myproject.data.model.FocusData;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.ArrayList;
import java.util.List;


public class FocusFragment extends Fragment {
    private NestedScrollView content;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState){
        View view = getLayoutInflater().inflate(R.layout.page_focus,container,false);

        content = (NestedScrollView) view;

        BarChart barChart = view.findViewById(R.id.focusBarChart);

        renderDropMenu(view);
        setupFocusChart(barChart,examData());
        return view;
    }


    public void renderDropMenu(View view){
        // 2. Ánh xạ AutoCompleteTextView TỪ BIẾN 'view' VỪA NẠP
        AutoCompleteTextView autoCompleteTextView = view.findViewById(R.id.autoCompleteTextView);

        // 3. Lấy dữ liệu và tạo Adapter
        String[] items = getResources().getStringArray(R.array.focus_periods);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                getContext(),
                android.R.layout.simple_list_item_1,
                items
        );
        // 4. Gán adapter
        autoCompleteTextView.setAdapter(adapter);

        // 5. Lắng nghe sự kiện chọn item
        autoCompleteTextView.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(android.widget.AdapterView<?> parent, View v, int position, long id) {
                String selectedItem = parent.getItemAtPosition(position).toString();

//                xu ly
            }
        });
    }

    private void setupFocusChart(BarChart barChart, List<FocusData> dataList) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        final String[] days = new String[dataList.size()];

        for (int i = 0; i < dataList.size(); i++) {
            entries.add(new BarEntry(i, dataList.get(i).getHours()));
            days[i] = dataList.get(i).getDay();
        }

        float maxTime = 0f;
        for (FocusData d : dataList){
            maxTime = maxTime < d.getHours() ? d.getHours() : maxTime;
        }

        // Cấu hình màu sắc (Màu xám cho ngày thường, Tím cho ngày cao nhất)
        int normalColor = Color.parseColor("#424242");
        int highlightColor = Color.parseColor("#7E7CF7");
        int[] colors = new int[entries.size()];

        for (int i = 0; i < entries.size(); i++) {
            // Highlight ở đây
            colors[i] =  normalColor;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Usage");
        dataSet.setColors(colors);
        dataSet.setDrawValues(true);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(10f);

        // Định dạng giá trị trên đầu cột: 2.5 -> 2h30m
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                int h = (int) value;
                int m = (int) ((value - h) * 60);
                return m == 0 ? h + "h" : h + "h" + m + "m";
            }
        });

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.6f); // Độ rộng của cột
        barChart.setData(data);

        // --- Cấu hình Trục X (Ngày) ---
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                if (value >= 0 && value < days.length) return days[(int) value];
                return "";
            }
        });
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setTextColor(Color.GRAY);
        xAxis.setAxisLineColor(Color.parseColor("#333333"));
        xAxis.setGranularity(1f);

        // --- Cấu hình Trục Y (Giờ) ---
        barChart.getAxisRight().setEnabled(false); // Ẩn trục bên phải
        YAxis leftAxis = barChart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setAxisMaximum(maxTime); // Max 6h như trong hình
        leftAxis.setLabelCount(7, true);
        leftAxis.setDrawGridLines(false);
        leftAxis.setTextColor(Color.GRAY);
        leftAxis.setAxisLineColor(Color.parseColor("#333333"));
        leftAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return (int) value + "h";
            }
        });

        // --- Cấu hình chung ---
        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setEnabled(false);
        barChart.setTouchEnabled(false); // Tắt tương tác nếu chỉ muốn hiển thị
        barChart.animateY(1000); // Hiệu ứng mọc cột lên
        barChart.invalidate();
    }


    public List<FocusData> examData(){
        List<FocusData> list = new ArrayList<>();
        list.add(new FocusData("SUN", 2.5f));
        list.add(new FocusData("MON", 3.5f));
        list.add(new FocusData("TUE", 5.0f));
        list.add(new FocusData("WED", 3.0f));
        list.add(new FocusData("THU", 4.0f));
        list.add(new FocusData("FRI", 4.5f));
        list.add(new FocusData("SAT", 2.0f));
        return list;
    }


}