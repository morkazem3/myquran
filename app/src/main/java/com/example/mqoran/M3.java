// File: M3.java
// All classes are in a single file with the correct order to prevent compilation errors.

package com.example.mqoran;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

// ===================================================================================
//  ۱. کلاس مدل داده
// ===================================================================================
class ChecklistItem {
    public String text;
    public boolean isChecked;
    public String dateTime;

    public ChecklistItem(String text, boolean isChecked, String dateTime) {
        this.text = text;
        this.isChecked = isChecked;
        this.dateTime = dateTime;
    }
}

// ===================================================================================
//  ۲. کلاس کمکی برای تبدیل تاریخ
// ===================================================================================
class PersianDateConverter {
    public static String getPersianDate() {
        int[] persian = gregorianToJalali(Calendar.getInstance());
        return String.format(Locale.US, "%04d/%02d/%02d", persian[0], persian[1], persian[2]);
    }

    public static int[] getToday() {
        return gregorianToJalali(Calendar.getInstance());
    }

    public static int[] getYesterday() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -1);
        return gregorianToJalali(cal);
    }

    // متد جدید برای دریافت تاریخ شروع و پایان هفته جاری
    public static List<int[]> getThisWeekRangeJalali() {
        List<int[]> weekRange = new ArrayList<>();
        Calendar cal = Calendar.getInstance();

        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        int offsetToSaturday = (dayOfWeek == Calendar.SATURDAY) ? 0 : dayOfWeek;

        cal.add(Calendar.DATE, -offsetToSaturday);
        weekRange.add(gregorianToJalali(cal));

        cal.add(Calendar.DATE, 6);
        weekRange.add(gregorianToJalali(cal));

        return weekRange;
    }

    private static int[] gregorianToJalali(Calendar gc) {
        int gy = gc.get(Calendar.YEAR); int gm = gc.get(Calendar.MONTH) + 1; int gd = gc.get(Calendar.DAY_OF_MONTH);
        int[] g_d_m = {0, 31, (gy % 4 == 0 && gy % 100 != 0 || gy % 400 == 0) ? 29 : 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        int jy, jm, jd; int gy2 = (gm > 2) ? (gy + 1) : gy;
        int days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd;
        for (int i = 0; i < gm; ++i) days += g_d_m[i];
        jy = -1595 + (33 * (days / 12053)); days %= 12053; jy += 4 * (days / 1461); days %= 1461;
        if (days > 365) { jy += (days - 1) / 365; days = (days - 1) % 365; }
        if (jy > 979) {
            int[] j_d_m = {0, 31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29};
            for (jm = 1; jm <= 12 && days >= j_d_m[jm]; ++jm) days -= j_d_m[jm];
        } else {
            int[] j_d_m = {0, 31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 30};
            for (jm = 1; jm <= 12 && days >= j_d_m[jm]; ++jm) days -= j_d_m[jm];
        }
        jd = days + 1;
        return new int[]{jy, jm, jd};
    }
}

// ===================================================================================
//  ۳. آداپتور RecyclerView
// ===================================================================================
class ChecklistAdapter extends RecyclerView.Adapter<ChecklistAdapter.ViewHolder> {

    private ArrayList<ChecklistItem> filteredItems;
    private OnItemInteractionListener listener;

    public interface OnItemInteractionListener {
        void onItemCheckChanged(ChecklistItem item, boolean isChecked);
        void onDeleteItem(ChecklistItem item);
        void onEditItem(ChecklistItem item);
    }

    public ChecklistAdapter(ArrayList<ChecklistItem> filteredItems, OnItemInteractionListener listener) {
        this.filteredItems = filteredItems;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_checklist, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChecklistItem item = filteredItems.get(position);
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setText(item.text + "\n" + item.dateTime);
        holder.checkBox.setChecked(item.isChecked);
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) listener.onItemCheckChanged(item, isChecked);
        });
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteItem(item);
        });
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEditItem(item);
        });
    }

    @Override
    public int getItemCount() {
        return filteredItems.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBox;
        ImageButton btnDelete, btnEdit;
        ViewHolder(View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkbox_item);
            btnDelete = itemView.findViewById(R.id.btn_delete);
            btnEdit = itemView.findViewById(R.id.btn_edit);
        }
    }
}


// ===================================================================================
//  ۴. کلاس اصلی اکتیویتی - این کلاس باید public و در آخر باشد
// ===================================================================================
public class M3 extends AppCompatActivity implements ChecklistAdapter.OnItemInteractionListener {

    private ArrayList<ChecklistItem> checklistItems = new ArrayList<>();
    private ArrayList<ChecklistItem> filteredItems = new ArrayList<>();
    private ChecklistAdapter adapter;
    private SharedPreferences prefs;

    private EditText inputField;
    private RecyclerView recyclerView;
    private RadioGroup filterGroup;

    private static final String PREFS_NAME = "myh_checklist_prefs";
    private static final String KEY_CHECKLIST = "checklist_json";

    // فایل M3.java

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.m3);

        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        inputField = findViewById(R.id.input_checklist);
        recyclerView = findViewById(R.id.recycler_checklist);
        filterGroup = findViewById(R.id.radio_group_filter);
        ImageButton addButton = findViewById(R.id.btn_add_item);

        adapter = new ChecklistAdapter(filteredItems, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadChecklist(); // ۱. داده‌ها بارگذاری می‌شوند
        filterGroup.check(R.id.rb_today); // ۲. دکمه پیش‌فرض تنظیم می‌شود

        // ۳. فیلتر پیش‌فرض را به صورت دستی اعمال کنید <<<<<<< این خط را اضافه کنید
        applyFilter();

        addButton.setOnClickListener(v -> {
            String text = inputField.getText().toString().trim();
            if (!TextUtils.isEmpty(text)) {
                checklistItems.add(new ChecklistItem(text, false, PersianDateConverter.getPersianDate()));
                inputField.setText("");
                saveChecklist();
                applyFilter();
            }
        });

        filterGroup.setOnCheckedChangeListener((group, checkedId) -> applyFilter());
    }

    @Override
    public void onItemCheckChanged(ChecklistItem item, boolean isChecked) {
        item.isChecked = isChecked;
        saveChecklist();
    }

    @Override
    public void onDeleteItem(ChecklistItem item) {
        checklistItems.remove(item);
        saveChecklist();
        applyFilter();
        Toast.makeText(this, "یادداشت حذف شد", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onEditItem(ChecklistItem item) {
        showEditDialog(item);
    }

    private void showEditDialog(ChecklistItem item) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("ویرایش یادداشت");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setText(item.text);
        builder.setView(input);

        builder.setPositiveButton("ذخیره", (dialog, which) -> {
            String newText = input.getText().toString().trim();
            if (!newText.isEmpty()) {
                item.text = newText;
                item.dateTime = PersianDateConverter.getPersianDate();
                saveChecklist();
                applyFilter();
            }
        });
        builder.setNegativeButton("لغو", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void saveChecklist() {
        JSONArray jsonArray = new JSONArray();
        try {
            for (ChecklistItem item : checklistItems) {
                JSONObject obj = new JSONObject();
                obj.put("text", item.text);
                obj.put("checked", item.isChecked);
                obj.put("dateTime", item.dateTime);
                jsonArray.put(obj);
            }
            prefs.edit().putString(KEY_CHECKLIST, jsonArray.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void loadChecklist() {
        String jsonString = prefs.getString(KEY_CHECKLIST, null);
        if (jsonString != null) {
            try {
                JSONArray jsonArray = new JSONArray(jsonString);
                checklistItems.clear();
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = jsonArray.getJSONObject(i);
                    checklistItems.add(new ChecklistItem(
                            obj.getString("text"),
                            obj.getBoolean("checked"),
                            obj.optString("dateTime", PersianDateConverter.getPersianDate())
                    ));
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        // applyFilter در onCreate فراخوانی می‌شود، نیازی به فراخوانی مجدد اینجا نیست
    }

    private void applyFilter() {
        filteredItems.clear();
        int checkedId = filterGroup.getCheckedRadioButtonId();

        for (ChecklistItem item : checklistItems) {
            if (isItemInFilter(item, checkedId)) {
                filteredItems.add(item);
            }
        }
        adapter.notifyDataSetChanged();
    }

    private boolean isItemInFilter(ChecklistItem item, int checkedId) {
        if (checkedId == -1 || checkedId == R.id.rb_all) {
            return true;
        }

        String[] itemDateParts = item.dateTime.split("/");
        if (itemDateParts.length != 3) return false;

        try {
            int itemYear = Integer.parseInt(itemDateParts[0]);
            int itemMonth = Integer.parseInt(itemDateParts[1]);
            int itemDay = Integer.parseInt(itemDateParts[2]);

            int[] today = PersianDateConverter.getToday();

            // توجه: R.id.rb_week باید در فایل XML تعریف شده باشد
            if (checkedId == R.id.rb_today) {
                return (itemYear == today[0] && itemMonth == today[1] && itemDay == today[2]);
            } else if (checkedId == R.id.rb_yesterday) {
                int[] yesterday = PersianDateConverter.getYesterday();
                return (itemYear == yesterday[0] && itemMonth == yesterday[1] && itemDay == yesterday[2]);
            } else if (checkedId == R.id.rb_month) {
                return (itemYear == today[0] && itemMonth == today[1]);
            } else if (checkedId == R.id.rb_week) {
                List<int[]> weekRange = PersianDateConverter.getThisWeekRangeJalali();
                int[] startOfWeek = weekRange.get(0);
                int[] endOfWeek = weekRange.get(1);

                long itemDateNumeric = itemYear * 10000L + itemMonth * 100L + itemDay;
                long startDateNumeric = startOfWeek[0] * 10000L + startOfWeek[1] * 100L + startOfWeek[2];
                long endDateNumeric = endOfWeek[0] * 10000L + endOfWeek[1] * 100L + endOfWeek[2];

                return itemDateNumeric >= startDateNumeric && itemDateNumeric <= endDateNumeric;
            }
        } catch (NumberFormatException e) {
            return false;
        }
        return false;
    }
}