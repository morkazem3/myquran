package com.example.mqoran;

import androidx.appcompat.app.AppCompatActivity;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.database.Cursor;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.google.android.material.card.MaterialCardView;

import java.util.Calendar;
import java.util.Locale;

public class M1asli extends AppCompatActivity {

    private databse1 myDbHelper;
    private static final int DAILY_GOAL = 15; // هدف روزانه: مرور ۱۵ آیه

    // ویوهای داشبورد
    private ProgressBar progressOverall, progressDailyGoal;
    private TextView tvOverallProgress, tvReviewedToday, tvDailyStreak, tvDailyGoalPercentage, tvDailyGoalText, tvInProgress, tvTotalWordsMemorized;
    private LinearLayout cardReviewedToday;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.m1asli);

        myDbHelper = new databse1(this);

        // اتصال به ویوهای XML
        progressOverall = findViewById(R.id.progressOverall);
        progressDailyGoal = findViewById(R.id.progressDailyGoal);
        tvOverallProgress = findViewById(R.id.tvOverallProgress);
        tvReviewedToday = findViewById(R.id.tvReviewedToday);
        tvDailyStreak = findViewById(R.id.tvDailyStreak);
        tvDailyGoalPercentage = findViewById(R.id.tvDailyGoalPercentage);
        tvDailyGoalText = findViewById(R.id.tvDailyGoalText);
        tvInProgress = findViewById(R.id.tvInProgress);
        tvTotalWordsMemorized = findViewById(R.id.tvTotalWordsMemorized);
        cardReviewedToday = findViewById(R.id.cardReviewedToday);

        // تعریف رویداد کلیک برای کارت "مرور امروز"
        cardReviewedToday.setOnClickListener(v -> {
            Intent intent = new Intent(M1asli.this, Mqkaml.class);
            intent.putExtra("FILTER_MODE", "TODAY_REVIEW");
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardStats();
    }

    private void loadDashboardStats() {
        new LoadStatsTask().execute();
    }

    private void animateNumber(TextView textView, int finalValue, String prefix, String suffix) {
        int startValue = 0;
        try {
            String currentText = textView.getText().toString().replaceAll("[^0-9,]", "");
            if (!currentText.isEmpty()) {
                startValue = Integer.parseInt(currentText);
            }
        } catch (NumberFormatException e) {
            startValue = 0;
        }

        ValueAnimator animator = ValueAnimator.ofInt(startValue, finalValue);
        animator.setDuration(1500);

        animator.addUpdateListener(animation -> {
            String value = String.format(Locale.US, "%,d", (int) animation.getAnimatedValue());
            String text = prefix + value + suffix;
            textView.setText(text);
        });
        animator.start();
    }

    private class LoadStatsTask extends AsyncTask<Void, Void, DashboardStats> {
        @Override
        protected DashboardStats doInBackground(Void... voids) {
            DashboardStats stats = new DashboardStats();
            try {
                myDbHelper.open();

                // 1. آمار کلی آیات تثبیت‌شده (مرحله ۶)
                Cursor c1 = myDbHelper.mydb.rawQuery("SELECT COUNT(*) FROM users2 WHERE g1 = 6", null);
                if (c1.moveToFirst()) {
                    stats.totalMemorized = c1.getInt(0);
                }
                c1.close();

                // 2. آمار آیات در حال مرور (مراحل ۱ تا ۵)
                Cursor cInProgress = myDbHelper.mydb.rawQuery("SELECT COUNT(*) FROM users2 WHERE g1 >= 1 AND g1 <= 5", null);
                if (cInProgress.moveToFirst()) {
                    stats.inProgress = cInProgress.getInt(0);
                }
                cInProgress.close();

                // 3. آمار کل کلمات حفظ شده (جمع ستون g2)
                Cursor cWords = myDbHelper.mydb.rawQuery("SELECT SUM(g2) FROM users2", null);
                if (cWords.moveToFirst()) {
                    stats.totalWordsMemorized = cWords.getInt(0);
                }
                cWords.close();

                // 4. آمار آیات مرور شده امروز
                Calendar calendar = Calendar.getInstance();
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                long todayStartTimestamp = calendar.getTimeInMillis();

                Cursor c2 = myDbHelper.mydb.rawQuery("SELECT COUNT(DISTINCT id2) FROM users2 WHERE g3 >= " + todayStartTimestamp, null);
                if (c2.moveToFirst()) {
                    stats.reviewedToday = c2.getInt(0);
                }
                c2.close();

                // 5. محاسبه زنجیره روزانه
                Cursor c3 = myDbHelper.mydb.rawQuery("SELECT DISTINCT date(g3 / 1000, 'unixepoch') as review_day FROM users2 WHERE g3 > 0 ORDER BY review_day DESC", null);
                if (c3 != null) {
                    stats.dailyStreak = calculateStreak(c3);
                    c3.close();
                }

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                myDbHelper.close();
            }
            return stats;
        }

        @Override
        protected void onPostExecute(DashboardStats stats) {
            super.onPostExecute(stats);
            updateDashboardUI(stats);
        }
    }

    private int calculateStreak(Cursor cursor) {
        if (!cursor.moveToFirst()) return 0;
        int streak = 0;
        Calendar today = Calendar.getInstance();
        Calendar lastReviewDay = Calendar.getInstance();
        String lastReviewDateStr = cursor.getString(0);
        String[] parts = lastReviewDateStr.split("-");
        lastReviewDay.set(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]) - 1, Integer.parseInt(parts[2]));
        if (!isSameDay(lastReviewDay, today)) {
            Calendar yesterday = Calendar.getInstance();
            yesterday.add(Calendar.DATE, -1);
            if(!isSameDay(lastReviewDay, yesterday)) return 0;
        }
        streak = 1;
        while (cursor.moveToNext()) {
            Calendar previousReviewDay = Calendar.getInstance();
            String previousDateStr = cursor.getString(0);
            String[] prevParts = previousDateStr.split("-");
            previousReviewDay.set(Integer.parseInt(prevParts[0]), Integer.parseInt(prevParts[1]) - 1, Integer.parseInt(prevParts[2]));
            lastReviewDay.add(Calendar.DATE, -1);
            if (isSameDay(lastReviewDay, previousReviewDay)) streak++;
            else break;
        }
        return streak;
    }

    private boolean isSameDay(Calendar cal1, Calendar cal2) {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    private void updateDashboardUI(DashboardStats stats) {
        // آپدیت هدف روزانه
        int dailyProgress = (int) (((double) stats.reviewedToday / DAILY_GOAL) * 100);
        progressDailyGoal.setProgress(Math.min(dailyProgress, 100));
        tvDailyGoalPercentage.setText(String.format(Locale.US, "%d%%", dailyProgress));
        tvDailyGoalText.setText(String.format(Locale.US, "از %d آیه هدف", DAILY_GOAL));
        animateNumber(tvReviewedToday, stats.reviewedToday, "", "");

        // آپدیت آمار دیگر با انیمیشن
        animateNumber(tvInProgress, stats.inProgress, "", " آیه");
        animateNumber(tvDailyStreak, stats.dailyStreak, "🔥 ", "");
        animateNumber(tvTotalWordsMemorized, stats.totalWordsMemorized, "", " کلمه");

        // آپدیت پیشرفت کلی (با نوار پیشرفت دوگانه)
        progressOverall.setSecondaryProgress(stats.totalMemorized + stats.inProgress);
        progressOverall.setProgress(stats.totalMemorized);
        tvOverallProgress.setText(String.format(Locale.US, "%d آیه تثبیت شده", stats.totalMemorized));
    }

    private static class DashboardStats {
        int totalMemorized = 0;
        int inProgress = 0;
        int totalWordsMemorized = 0;
        int reviewedToday = 0;
        int dailyStreak = 0;
    }

    public void olist3(View view) {
        Intent intent = new Intent(this, Mqkaml.class);
        startActivity(intent);
    }

    public void startLeitnerReview(View view) {
        // این دکمه می‌تواند کاربر را به صفحه یادداشت‌ها ببرد (بر اساس XML)
        Intent intent = new Intent(this, M3.class); // فرض می‌کنیم M3 صفحه یادداشت است
        startActivity(intent);
    }
}