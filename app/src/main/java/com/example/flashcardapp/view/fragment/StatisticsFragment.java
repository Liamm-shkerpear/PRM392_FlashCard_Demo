package com.example.flashcardapp.view.fragment;


import static androidx.core.content.ContentProviderCompat.requireContext;

import android.graphics.Color; // Cần thiết cho màu biểu đồ
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton; // NEW: Cho nút Back
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import com.example.flashcardapp.R;
import com.example.flashcardapp.controller.StatisticsController;
import com.example.flashcardapp.model.Statistics;

// NEW: Imports cho Biểu đồ Tròn (PieChart)
import com.example.flashcardapp.util.SharedPrefManager;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StatisticsFragment extends Fragment {

    private StatisticsController controller;
    private SharedPrefManager pref;
    private int currentUserId;

    private TextView tvProgressSummary;
    private ProgressBar progressBarOverall;

    // Khai báo PieChart
    private PieChart chartDeckSummary;


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Đảm bảo bạn đang sử dụng tên layout activity_statistics
        View view = inflater.inflate(R.layout.activity_statistics, container, false);
        pref = new SharedPrefManager(requireContext());
        currentUserId = pref.getUserId();
        controller = new StatisticsController(requireContext());

        // Ánh xạ Nút Back
        ImageButton btnBack = view.findViewById(R.id.btnBackStatistics);
        btnBack.setOnClickListener(v -> {
            // ⭐ SỬA ĐỔI: Chỉ gọi popBackStack() để mô phỏng nút Back ⭐
            // Đảm bảo Fragment gọi (DeckListFragment) được khôi phục
            if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                getParentFragmentManager().popBackStack();
            } else {
                // Nếu không có gì trong stack, kết thúc Activity (trường hợp hiếm)
                requireActivity().finish();
            }
        });

        // Ánh xạ các UI thống kê
        TextView tvDecks = view.findViewById(R.id.tvTotalDecks);
        TextView tvCards = view.findViewById(R.id.tvTotalCards);
        TextView tvLearned = view.findViewById(R.id.tvLearned);
        TextView tvFavorite = view.findViewById(R.id.tvFavorite);

        // Ánh xạ các UI Tiến độ
        tvProgressSummary = view.findViewById(R.id.tvProgressSummary);
        progressBarOverall = view.findViewById(R.id.progressBarOverall);

        // Ánh xạ PieChart
        // Lưu ý: ID trong XML đã thay đổi từ ivChartPlaceholder sang chartDeckSummary
        chartDeckSummary = view.findViewById(R.id.chartDeckSummary);

        // Lấy dữ liệu
        Statistics s = controller.getStatistics(currentUserId);

        // 1. Cập nhật các ô Thống kê chính
        tvDecks.setText(String.valueOf(s.getTotalDecks()));
        tvCards.setText(String.valueOf(s.getTotalCards()));
        tvLearned.setText(String.valueOf(s.getLearnedCards()));
        tvFavorite.setText(String.valueOf(s.getFavoriteCards()));

        // 2. Cập nhật Tiến độ tổng thể
        int totalCards = s.getTotalCards();
        int learnedCards = s.getLearnedCards();
        double percentage = (totalCards > 0) ? ((double) learnedCards / totalCards) * 100 : 0.0;

        tvProgressSummary.setText(String.format(Locale.getDefault(),
                "Bạn đã hoàn thành %d / %d thẻ (%.1f%%)",
                learnedCards, totalCards, percentage));

        progressBarOverall.setProgress((int) percentage);

        // 3. Hiển thị Biểu đồ Tròn
        setupPieChart(s);

        return view;
    }

    /**
     * Thiết lập dữ liệu và hiển thị Biểu đồ Tròn (PieChart)
     */
    private void setupPieChart(Statistics stats) {
        int total = stats.getTotalCards();
        int learned = stats.getLearnedCards();
        int notLearned = total - learned;

        // Kiểm tra nếu chưa có thẻ thì ẩn biểu đồ
        if (total == 0) {
            chartDeckSummary.setVisibility(View.GONE);
            return;
        }

        List<PieEntry> entries = new ArrayList<>();

        // Thêm dữ liệu (chỉ thêm nếu giá trị > 0)
        if (learned > 0) {
            entries.add(new PieEntry(learned, "Đã học"));
        }
        if (notLearned > 0) {
            entries.add(new PieEntry(notLearned, "Chưa học"));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");

        // Cài đặt màu sắc
        ArrayList<Integer> colors = new ArrayList<>();
        colors.add(Color.parseColor("#4CAF50")); // Xanh lá
        colors.add(Color.parseColor("#FF9800")); // Cam
        dataSet.setColors(colors);

        // Thiết lập hiển thị giá trị
        dataSet.setValueTextSize(14f);
        dataSet.setValueTextColor(Color.WHITE);

        PieData data = new PieData(dataSet);
        chartDeckSummary.setData(data);

        // Cài đặt giao diện Pie Chart
        chartDeckSummary.setDrawEntryLabels(false);
        chartDeckSummary.getDescription().setEnabled(false);
        chartDeckSummary.setHoleRadius(58f);
        chartDeckSummary.setTransparentCircleRadius(61f);
        chartDeckSummary.setCenterText("Học tập\n" + learned + "/" + total);
        chartDeckSummary.setCenterTextSize(16f);

        chartDeckSummary.animateY(1400); // Thêm hiệu ứng
        chartDeckSummary.invalidate(); // Cập nhật biểu đồ
    }
}