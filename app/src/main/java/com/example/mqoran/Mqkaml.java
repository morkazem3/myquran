package com.example.mqoran; // <<< نام پکیج خودتان را بررسی کنید

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.util.SparseArray;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.flask.colorpicker.ColorPickerView;
import com.flask.colorpicker.builder.ColorPickerDialogBuilder;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Mqkaml extends AppCompatActivity {

    public static final String PREFS_NAME = "HefzAppPrefs";
    public static final String KEY_GARI_INDEX = "SelectedGariIndex";
    public static final String KEY_FONT_SIZE = "SelectedFontSize";
    public static final String KEY_BACKGROUND_COLOR = "BackgroundColor";
    public static final String KEY_SHOW_TRANSLATION = "ShowTranslation";
    public static final String KEY_HIGHLIGHT_COLOR = "HighlightColor";
    public static final String KEY_WORD_REVEAL_DELAY = "WordRevealDelay";

    // START: >>>>> NEW KEYS FOR CUSTOMIZABLE RANGES (5 RANGES) <<<<<
    public static final String KEY_CUSTOM_RANGE_1_START = "CustomRange1Start";
    public static final String KEY_CUSTOM_RANGE_1_END = "CustomRange1End";
    public static final String KEY_CUSTOM_RANGE_2_START = "CustomRange2Start";
    public static final String KEY_CUSTOM_RANGE_2_END = "CustomRange2End";
    public static final String KEY_CUSTOM_RANGE_3_START = "CustomRange3Start";
    public static final String KEY_CUSTOM_RANGE_3_END = "CustomRange3End";
    public static final String KEY_CUSTOM_RANGE_4_START = "CustomRange4Start";
    public static final String KEY_CUSTOM_RANGE_4_END = "CustomRange4End";
    public static final String KEY_CUSTOM_RANGE_5_START = "CustomRange5Start";
    public static final String KEY_CUSTOM_RANGE_5_END = "CustomRange5End";
    // END: >>>>> NEW KEYS FOR CUSTOMIZABLE RANGES (5 RANGES) <<<<<


    private int dateFilterStartDay = -1;
    private int dateFilterEndDay = -1;
    private Button dateFilterButton;

    private databse1 myDbHelper;
    private RecyclerView recyclerView;
    private AyeAdapter adapter;
    private List<AyeData> ayeList = new ArrayList<>();

    private SeekBar audioProgressBar;
    private TextView currentTimeTextView, totalTimeTextView;
    private final Handler seekBarHandler = new Handler(Looper.getMainLooper());
    private Runnable updateSeekBarRunnable;

    private final String[] gariDisplayNames = { "منشاوی", "پرهیزگار", "جبرئیل", "شاطری", "عبدالباسط", "رفاعی", "بصفر", "مطرود", "کریم منصوری", "اخضر", "ترجمه مکارم", "ترجمه فولادوند", "ترجمه انصاریان", "حصری", "معیقلی", "غمادی", "طبلاوی", "طنیجی", "خلف", "آقایی", "صیاف زاده", "منشاوی (مجوّد)", "عبدالباسط (مجوّد)", "حصری (مجوّد)", "حصری (معلّم)", "منشاوی (۱۲۸)", "منشاوی (معلّم)", "سویلح (معلّم)", "ابراهیم احمد", "ترجمه انگلیسی", "آذربایجانی", "سلامه" };
    private final String[] gariFolderNames = { "minshawi", "parhizgar", "mjebril", "shateri", "abdulbasit", "rifai", "basfar", "matroud", "Karim_Mansoori_40kbps", "akhdar", "makarem", "fooladvnd", "ansarian", "Husary_128kbps", "Maher_AlMuaiqly_64kbps", "Ghamadi_40kbps", "Mohammad_al_Tablaway_64kbps", "khalefa_al_tunaiji_64kbps", "khalafi", "aghaei", "sayyafzadeh", "Minshawy_Mujawwad_64kbps", "Abdul_Basit_Mujawwad_128kbps", "Husary_Mujawwad_64kbps", "Husary_Muallim_128kbps", "minshawi_128", "minshawi_teacher", "alswaileh_teacher", "ibrahimahmad", "Sahih_Intnl_Ibrahim_Walk_192kbps", "azerbaijani", "salah" };
    private final String[] surahOptions = { "کل قرآن", "۱. الفاتحة", "۲. البقرة", "۳. آل عمران", "۴. النساء", "۵. المائدة", "۶. الأنعام", "۷. الأعراف", "۸. الأنفال", "۹. التوبة", "۱۰. يونس", "۱۱. هود", "۱۲. يوسف", "۱۳. الرعد", "۱۴. ابراهيم", "۱۵. الحجر", "۱۶. النحل", "۱۷. الإسراء", "۱۸. الكهف", "۱۹. مريم", "۲۰. طه", "۲۱. الأنبياء", "۲۲. الحج", "۲۳. المؤمنون", "۲۴. النور", "۲۵. الفرقان", "۲۶. الشعراء", "۲۷. النمل", "۲۸. القصص", "۲۹. العنكبوت", "۳۰. الروم", "۳۱. لقمان", "۳۲. السجدة", "۳۳. الأحزاب", "۳۴. سبإ", "۳۵. فاطر", "۳۶. يس", "۳۷. الصافات", "۳۸. ص", "۳۹. الزمر", "۴۰. غافر", "۴۱. فصلت", "۴۲. الشورى", "۴۳. الزخرف", "۴۴. الدخان", "۴۵. الجاثية", "۴۶. الأحقاف", "۴۷. محمد", "۴۸. الفتح", "۴۹. الحجرات", "۵۰. ق", "۵۱. الذاريات", "۵۲. الطور", "۵۳. النجم", "۵۴. القمر", "۵۵. الرحمن", "۵۶. الواقعة", "۵۷. الحديد", "۵۸. المجادلة", "۵۹. الحشر", "۶۰. الممتحنة", "۶۱. الصف", "۶۲. الجمعة", "۶۳. المنافقون", "۶۴. التغابن", "۶۵. الطلاق", "۶۶. التحريم", "۶۷. الملك", "۶۸. القلم", "۶۹. الحاقة", "۷۰. المعارج", "۷۱. نوح", "۷۲. الجن", "۷۳. المزمل", "۷۴. المدثر", "۷۵. القيامة", "۷۶. الانسان", "۷۷. المرسلات", "۷۸. النبإ", "۷۹. النازعات", "۸۰. عبس", "۸۱. التكوير", "۸۲. الإنفطار", "۸۳. المطففين", "۸۴. الإنشقاق", "۸۵. البروج", "۸۶. الطارق", "۸۷. الأعلى", "۸۸. الغاشية", "۸۹. الفجر", "۹۰. البلد", "۹۱. الشمس", "۹۲. الليل", "۹۳. الضحى", "۹۴. الشرح", "۹۵. التين", "۹۶. العلق", "۹۷. القدر", "۹۸. البينة", "۹۹. الزلزلة", "۱۰۰. العاديات", "۱۰۱. القارعة", "۱۰۲. التكاثر", "۱۰۳. العصر", "۱۰۴. الهمزة", "۱۰۵. الفيل", "۱۰۶. قريش", "۱۰۷. الماعون", "۱۰۸. الكوثر", "۱۰۹. الكافرون", "۱۱۰. النصر", "۱۱۱. المسد", "۱۱۲. الإخلاص", "۱۱۳. الفلق", "۱۱۴. الناس" };

    private int currentGariIndex = 0;
    private float currentFontSize = 22f;
    private int currentBackgroundColor = Color.WHITE;
    private boolean showTranslation = true;
    private int currentHighlightColor;
    private boolean hideMemorizedWords = true;
    private int wordRevealDelay = 900;

    private MediaPlayer mediaPlayer;
    private int currentPlayingAyePosition = -1;
    private final Handler playbackHandler = new Handler(Looper.getMainLooper());
    private int repeatCount = 1;
    private int currentRepeat = 0;
    private int delayBetweenAyahs = 500;

    private final Handler syncHandler = new Handler(Looper.getMainLooper());
    private Runnable syncRunnable;
    private int lastHighlightedWordIndex = -1;

    private int currentRatingFilter = -1;
    private final List<TextView> filterTextViews = new ArrayList<>();
    private Spinner surahSpinner;
    private LinearLayout masterFilterLayout;

    private SurahSpinnerAdapter surahSpinnerAdapter;
    private final List<SurahProgress> surahProgressList = new ArrayList<>();

    private final Handler revealHandler = new Handler(Looper.getMainLooper());
    private Runnable currentRevealRunnable;

    // =====================================================================================
    // =========================== START: CUSTOM COLORS ====================================
    // =====================================================================================
    // ##### FIX: Added 'static' keyword to all color constants #####
    private static final int COLOR_PRIMARY_DEFAULT = Color.parseColor("#6200EE");
    private static final int COLOR_PRIMARY_DARK_DEFAULT = Color.parseColor("#3700B3");
    private static final int COLOR_ACCENT_DEFAULT = Color.parseColor("#03DAC5");

    private static final int COLOR_BLACK = Color.BLACK;
    private static final int COLOR_WHITE = Color.WHITE;
    private static final int COLOR_GRAY_LIGHT = Color.parseColor("#E0E0E0");
    private static final int COLOR_BLUE_HIGHLIGHT = Color.parseColor("#007BFF");
    private static final int COLOR_TRANSPARENT_BLUE = Color.parseColor("#3B2196F3"); // For playing item background
    private static final int COLOR_WEAK_RED = Color.parseColor("#85D91024");
    private static final int COLOR_GOOD_GREEN = Color.parseColor("#5E0E7A10");

    // Colors for date range dialog buttons
    private static final int COLOR_RANGE_BUTTON_DEFAULT_BG = Color.parseColor("#E0E0E0");
    private static final int COLOR_RANGE_BUTTON_DEFAULT_TEXT = Color.BLACK;
    private static final int COLOR_RANGE_BUTTON_FILLED_BG = Color.parseColor("#4CAF50"); // Green for ranges with content
    private static final int COLOR_RANGE_BUTTON_FILLED_TEXT = Color.WHITE;
    private static final int COLOR_EDIT_BUTTON_BG = Color.parseColor("#FF9800"); // Orange for edit button
    private static final int COLOR_EDIT_BUTTON_TEXT = Color.WHITE;
    private static final int COLOR_DIVIDER = Color.LTGRAY;
    // =====================================================================================
    // =========================== END: CUSTOM COLORS ======================================
    // =====================================================================================


    // =====================================================================================
    // =========================== START: ALL INNER CLASSES ================================
    // =====================================================================================

    public static class SurahProgress {
        private String surahName;
        private int progress;

        public SurahProgress(String surahName, int progress) {
            this.surahName = surahName;
            this.progress = progress;
        }
        public String getSurahName() { return surahName; }
        public int getProgress() { return progress; }
        public void setProgress(int progress) { this.progress = progress; }
    }

    public static class SurahSpinnerAdapter extends ArrayAdapter<SurahProgress> {
        public SurahSpinnerAdapter(@NonNull Context context, @NonNull List<SurahProgress> objects) {
            super(context, 0, objects);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            return createItemView(position, convertView, parent, false);
        }

        @Override
        public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            return createItemView(position, convertView, parent, true);
        }

        private View createItemView(int position, View convertView, ViewGroup parent, boolean isDropDown) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.spinner_item_surah, parent, false);
            }
            TextView textViewSurahName = convertView.findViewById(R.id.textViewSurahName);
            ProgressBar progressBarSurah = convertView.findViewById(R.id.progressBarSurah);
            SurahProgress currentItem = getItem(position);
            if (currentItem != null) {
                textViewSurahName.setText(currentItem.getSurahName());
                if (isDropDown) {
                    progressBarSurah.setVisibility(View.VISIBLE);
                    progressBarSurah.setProgress(currentItem.getProgress());
                } else {
                    progressBarSurah.setVisibility(View.GONE);
                }
            }
            return convertView;
        }
    }

    public static class AyeData {
        private int id, shaye, shso2, teay, rating, memorizedWordCount, totalWordCount;
        private String sname, aye, translation;

        public AyeData(int id, String sname, String aye, int shaye, int shso2, int teay, int rating, String translation, int memorizedWordCount, int totalWordCount) {
            this.id = id; this.sname = sname; this.aye = aye;
            this.shaye = shaye; this.shso2 = shso2; this.teay = teay;
            this.rating = rating; this.translation = translation;
            this.memorizedWordCount = memorizedWordCount;
            this.totalWordCount = totalWordCount;
        }
        public int getMemorizedWordCount() { return memorizedWordCount; }
        public void setMemorizedWordCount(int count) { this.memorizedWordCount = count; }
        public int getTotalWordCount() { return totalWordCount; }
        public int getRating() { return rating; }
        public void setRating(int rating) { this.rating = rating; }
        public int getId() { return id; }
        public String getSname() { return sname; }
        public String getAye() { return aye; }
        public int getShaye() { return shaye; }
        public int getShso2() { return shso2; }
        public String getTranslation() { return translation; }
    }

    private static class InitialData {
        List<SurahProgress> surahProgressList;
        List<AyeData> initialAyeList;
        Map<Integer, Integer> filterCounts;

        InitialData(List<SurahProgress> surahProgressList, List<AyeData> initialAyeList, Map<Integer, Integer> filterCounts) {
            this.surahProgressList = surahProgressList;
            this.initialAyeList = initialAyeList;
            this.filterCounts = filterCounts;
        }
    }

    private class LoadInitialDataTask extends AsyncTask<Void, Void, InitialData> {
        @Override
        protected InitialData doInBackground(Void... voids) {
            SQLiteDatabase db = null;
            try {
                myDbHelper.open();
                db = myDbHelper.mydb;
                List<SurahProgress> progressList = calculateAllSurahProgress(db);
                List<AyeData> initialAyes = fetchFilteredDataFromDb(db, 0, -1);
                Map<Integer, Integer> counts = getFilterCountsFromDb(db, 0);
                return new InitialData(progressList, initialAyes, counts);
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            } finally {
                myDbHelper.close();
            }
        }

        @Override
        protected void onPostExecute(InitialData result) {
            super.onPostExecute(result);
            if (result == null) {
                Toast.makeText(Mqkaml.this, "خطا در بارگذاری اطلاعات", Toast.LENGTH_LONG).show();
                return;
            }
            surahProgressList.clear();
            surahProgressList.addAll(result.surahProgressList);
            surahSpinnerAdapter.notifyDataSetChanged();
            updateFilterCountsUI(result.filterCounts);
            updateFilterSelectionUI(0);
            refreshList(result.initialAyeList);
        }
    }

    public static class AyeAdapter extends RecyclerView.Adapter<AyeAdapter.AyeViewHolder> {
        private final List<AyeData> dataList;
        private final OnItemInteractionListener listener;
        private final Typeface customFont;
        private int playingPosition = -1;
        private float fontSize;
        private boolean showTranslation;
        private final boolean hideMemorized;
//        private final int currentHighlightColor;

        public interface OnItemInteractionListener {
            void onItemClick(AyeData item, int position);
            void onWordCountClick(AyeData item, int position);
            void onShowAyeClicked(AyeData item, int position);
            void onWeakClicked(AyeData item, int position);
            void onGoodClicked(AyeData item, int position);
        }


        public AyeAdapter(Context context, List<AyeData> dataList, OnItemInteractionListener listener, float initialFontSize, boolean showTranslation, boolean hideMemorized) {
            this.dataList = dataList;
            this.listener = listener;
            this.fontSize = initialFontSize;
            this.showTranslation = showTranslation;
            this.hideMemorized = hideMemorized;

            Typeface tempFont; // << متغیر موقت
            try {
                tempFont = Typeface.createFromAsset(context.getAssets(), "me_quran.ttf");
            } catch (Exception e) {
                e.printStackTrace();
                tempFont = null; // << در صورت خطا، مقدار null را قرار می‌دهیم
            }
            this.customFont = tempFont; // << در نهایت، مقداردهی نهایی انجام می‌شود
        }

        public void setFontSize(float newSize) { this.fontSize = newSize; }
        public void setShowTranslation(boolean show) { this.showTranslation = show; notifyDataSetChanged(); }

        public void setPlayingPosition(int position) {
            int previousPosition = this.playingPosition; this.playingPosition = position;
            if (previousPosition != -1) notifyItemChanged(previousPosition);
            if (position != -1) notifyItemChanged(position);
        }

        @NonNull @Override
        public AyeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.mqkaml, parent, false);
            return new AyeViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull AyeViewHolder holder, int position) {
            holder.bind(dataList.get(position), listener, customFont, showTranslation);
            holder.textViewAye.setTextSize(TypedValue.COMPLEX_UNIT_SP, fontSize);
        }

        @Override public int getItemCount() { return dataList.size(); }

        public class AyeViewHolder extends RecyclerView.ViewHolder {
            public TextView textViewAye, textViewSuraInfo, textViewTranslation, txhefz;
            public LinearLayout actionsLayout;
            public TextView buttonShowAye, buttonWeak, buttonGood;
            public ProgressBar ratingProgressBar;

            public AyeViewHolder(@NonNull View itemView) {
                super(itemView);
                textViewAye = itemView.findViewById(R.id.textViewAye);
                textViewSuraInfo = itemView.findViewById(R.id.textViewSuraInfo);
                textViewTranslation = itemView.findViewById(R.id.textViewTranslation);
                txhefz = itemView.findViewById(R.id.txhefz);
                actionsLayout = itemView.findViewById(R.id.actionsLayout);
                buttonShowAye = itemView.findViewById(R.id.buttonShowAye);
                buttonWeak = itemView.findViewById(R.id.buttonWeak);
                buttonGood = itemView.findViewById(R.id.buttonGood);
                ratingProgressBar = itemView.findViewById(R.id.ratingProgressBar);
            }

            public void bind(final AyeData item, final OnItemInteractionListener listener, Typeface font, boolean showTranslation) {
                String fullAyeText = item.getAye();
                int wordsToHide = item.getMemorizedWordCount();

                if (wordsToHide > 0 && getAdapterPosition() != playingPosition && hideMemorized) {
                    SpannableString spannable = new SpannableString(fullAyeText);
                    Matcher matcher = Pattern.compile("\\S+").matcher(fullAyeText);
                    int endIndex = 0;
                    for (int i = 0; i < wordsToHide; i++) {
                        if (matcher.find()) {
                            endIndex = matcher.end();
                        } else { break; }
                    }
                    if (endIndex > 0) {
                        spannable.setSpan(new ForegroundColorSpan(Color.TRANSPARENT), 0, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    }
                    textViewAye.setText(spannable);
                } else {
                    textViewAye.setText(fullAyeText);
                }

                if (font != null) textViewAye.setTypeface(font);
                String suraInfo = item.getShaye() == 0 ? item.getSname() : item.getSname() + "  " + item.getShaye();
                textViewSuraInfo.setText(suraInfo);

                if (showTranslation && item.getTranslation() != null && !item.getTranslation().isEmpty()) {
                    textViewTranslation.setText(item.getTranslation());
                    textViewTranslation.setVisibility(View.VISIBLE);
                } else {
                    textViewTranslation.setVisibility(View.GONE);
                }

                if (item.getShaye() == 0) {
                    actionsLayout.setVisibility(View.GONE);
                    txhefz.setVisibility(View.GONE);
                    textViewSuraInfo.setVisibility(View.GONE);
                    if (ratingProgressBar != null) ratingProgressBar.setVisibility(View.GONE);
                } else {
                    actionsLayout.setVisibility(View.VISIBLE);
                    txhefz.setVisibility(View.VISIBLE);
                    textViewSuraInfo.setVisibility(View.VISIBLE);
                    int memorizedCount = item.getMemorizedWordCount();
                    int totalCount = item.getTotalWordCount();
                    String wordCountText = memorizedCount + " از " + totalCount;
                    txhefz.setText(wordCountText);
                    if (ratingProgressBar != null) {
                        ratingProgressBar.setVisibility(View.VISIBLE);
                        ratingProgressBar.setProgress(item.getRating());
                    }
                }

                int rating = item.getRating();

                if (rating == 0) {
                    buttonShowAye.setText("نمایش آیه (مرور نشده)");
                } else {
                    buttonShowAye.setText("نمایش آیه (مرحله " + rating + ")");
                }

                if (rating > 0) {
                    buttonWeak.setText("ضعیف (مرحله " + (rating - 1) + ")");
                } else {
                    buttonWeak.setText("ضعیف");
                }

                if (rating < 4) {
                    buttonGood.setText("خوب (مرحله " + (rating + 1) + ")");
                } else {
                    buttonGood.setText("خوب (تثبیت)");
                }

                boolean isCurrentlyPlaying = getAdapterPosition() == playingPosition;
                if (isCurrentlyPlaying) {
                    buttonShowAye.setVisibility(View.GONE);
                    buttonWeak.setVisibility(View.VISIBLE);
                    buttonGood.setVisibility(View.VISIBLE);
                    itemView.setBackgroundColor(COLOR_TRANSPARENT_BLUE);
                } else {
                    buttonShowAye.setVisibility(View.VISIBLE);
                    buttonWeak.setVisibility(View.GONE);
                    buttonGood.setVisibility(View.GONE);
                    itemView.setBackgroundColor(Color.TRANSPARENT);
                }

                txhefz.setOnClickListener(v -> listener.onWordCountClick(item, getAdapterPosition()));
                itemView.setOnClickListener(v -> listener.onItemClick(item, getAdapterPosition()));
                buttonShowAye.setOnClickListener(v -> listener.onShowAyeClicked(item, getAdapterPosition()));
                buttonWeak.setOnClickListener(v -> listener.onWeakClicked(item, getAdapterPosition()));
                buttonGood.setOnClickListener(v -> listener.onGoodClicked(item, getAdapterPosition()));
            }
        }
    }
    // =====================================================================================
    // ============================ END: ALL INNER CLASSES =================================
    // =====================================================================================


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        currentGariIndex = prefs.getInt(KEY_GARI_INDEX, 0);
        currentFontSize = prefs.getFloat(KEY_FONT_SIZE, 22f);
        currentBackgroundColor = prefs.getInt(KEY_BACKGROUND_COLOR, Color.WHITE);
        showTranslation = prefs.getBoolean(KEY_SHOW_TRANSLATION, true);
        currentHighlightColor = prefs.getInt(KEY_HIGHLIGHT_COLOR, COLOR_BLUE_HIGHLIGHT);
        wordRevealDelay = prefs.getInt(KEY_WORD_REVEAL_DELAY, 900);

        LinearLayout rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // === START: نوار کنترل بالای جدید ===
        LinearLayout topControlsLayout = new LinearLayout(this);
        topControlsLayout.setOrientation(LinearLayout.HORIZONTAL);
        topControlsLayout.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        topControlsLayout.setGravity(Gravity.CENTER_VERTICAL);
        topControlsLayout.setPadding(8, 8, 8, 8);
        topControlsLayout.setWeightSum(6);

        surahSpinner = new Spinner(this, Spinner.MODE_DROPDOWN);
        LinearLayout.LayoutParams spinnerParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 2.2f);
        surahSpinner.setLayoutParams(spinnerParams);

        TextView allFilterButton = createTopFilterButton(-1, 0);
        filterTextViews.add(allFilterButton);

        dateFilterButton = new Button(this, null, android.R.attr.buttonStyleSmall);
        dateFilterButton.setText("تاریخ");
        dateFilterButton.setOnClickListener(v -> showDateRangeDialog());
        LinearLayout.LayoutParams dateFilterParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f);
        dateFilterButton.setLayoutParams(dateFilterParams);

        Button btnSettings = new Button(this, null, android.R.attr.buttonStyleSmall);
        btnSettings.setText("⚙️");
        btnSettings.setOnClickListener(v -> openSettingsDialog());
        LinearLayout.LayoutParams settingsParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.7f);
        btnSettings.setLayoutParams(settingsParams);

        Button btnGoToM3 = new Button(this, null, android.R.attr.buttonStyleSmall);
        btnGoToM3.setText("✏️");
        btnGoToM3.setOnClickListener(v -> {
            Intent intent = new Intent(Mqkaml.this, M3.class);
            startActivity(intent);
        });
        LinearLayout.LayoutParams m3Params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.7f);
        btnGoToM3.setLayoutParams(m3Params);

        topControlsLayout.addView(surahSpinner);
        topControlsLayout.addView(allFilterButton);
        topControlsLayout.addView(dateFilterButton);
        topControlsLayout.addView(btnSettings);
        topControlsLayout.addView(btnGoToM3);
        // === END: نوار کنترل بالای جدید ===

        recyclerView = new RecyclerView(this);
        recyclerView.setBackgroundColor(currentBackgroundColor);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.addView(topControlsLayout);

        masterFilterLayout = new LinearLayout(this);
        masterFilterLayout.setOrientation(LinearLayout.VERTICAL);

        LinearLayout singleFilterRow = new LinearLayout(this);
        singleFilterRow.setOrientation(LinearLayout.HORIZONTAL);
        singleFilterRow.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        singleFilterRow.setPadding(4, 12, 4, 12);
        singleFilterRow.setWeightSum(5);

        for (int i = 1; i < 6; i++) {
            final int ratingFilterValue = i - 1;
            final int selectionIndex = i;
            TextView filterTv = createEqualFilterButton(ratingFilterValue, selectionIndex);
            filterTextViews.add(filterTv);
            singleFilterRow.addView(filterTv);
        }

        masterFilterLayout.addView(singleFilterRow);
        mainLayout.addView(masterFilterLayout);

        mainLayout.addView(recyclerView);
        LinearLayout playbackControlsLayout = new LinearLayout(this);
        playbackControlsLayout.setOrientation(LinearLayout.HORIZONTAL);
        playbackControlsLayout.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        playbackControlsLayout.setGravity(Gravity.CENTER_VERTICAL);
        playbackControlsLayout.setPadding(16, 8, 16, 8);
        currentTimeTextView = new TextView(this);
        currentTimeTextView.setText("00:00");
        currentTimeTextView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        audioProgressBar = new SeekBar(this);
        LinearLayout.LayoutParams seekBarParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        seekBarParams.setMargins(16, 0, 16, 0);
        audioProgressBar.setLayoutParams(seekBarParams);
        totalTimeTextView = new TextView(this);
        totalTimeTextView.setText("00:00");
        totalTimeTextView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        playbackControlsLayout.addView(currentTimeTextView);
        playbackControlsLayout.addView(audioProgressBar);
        playbackControlsLayout.addView(totalTimeTextView);
        mainLayout.addView(playbackControlsLayout);
        setContentView(mainLayout);

        myDbHelper = new databse1(this);
        try { myDbHelper.database(); } catch (Exception e) { e.printStackTrace(); }

        surahProgressList.add(new SurahProgress("در حال بارگذاری...", 0));
        surahSpinnerAdapter = new SurahSpinnerAdapter(this, surahProgressList);
        surahSpinner.setAdapter(surahSpinnerAdapter);

        // ##### FIX: Corrected adapter creation #####
        adapter = new AyeAdapter(this, ayeList, new AyeAdapter.OnItemInteractionListener() {
            @Override public void onItemClick(AyeData item, int position) {
                if (position == currentPlayingAyePosition && mediaPlayer != null && mediaPlayer.isPlaying()) stopAudio();
                else startPlayback(position);
            }

            @Override public void onWordCountClick(AyeData item, int position) {
                showWordCountDialog(item, position);
            }

            @Override
            public void onShowAyeClicked(AyeData item, int position) {
                if (position == currentPlayingAyePosition && mediaPlayer != null && mediaPlayer.isPlaying()) {
                    stopAudio();
                    int nextPosition = position + 1;
                    if (nextPosition < ayeList.size()) {
                        startPlayback(nextPosition);
                    }
                    return;
                }
                if (currentRevealRunnable != null) {
                    revealHandler.removeCallbacks(currentRevealRunnable);
                }
                AyeAdapter.AyeViewHolder viewHolder = (AyeAdapter.AyeViewHolder) recyclerView.findViewHolderForAdapterPosition(position);
                if (viewHolder == null) return;
                viewHolder.buttonShowAye.setVisibility(View.GONE);
                viewHolder.buttonWeak.setVisibility(View.VISIBLE);
                viewHolder.buttonGood.setVisibility(View.VISIBLE);
                final String fullAyeText = item.getAye();
                if (fullAyeText.isEmpty()) return;
                final int memorizedCount = item.getMemorizedWordCount();
                final int[] currentIndex = {0};
                currentRevealRunnable = new Runnable() {
                    @Override
                    public void run() {
                        AyeAdapter.AyeViewHolder currentViewHolder = (AyeAdapter.AyeViewHolder) recyclerView.findViewHolderForAdapterPosition(position);
                        SpannableString spannable = new SpannableString(fullAyeText);
                        Matcher matcher = Pattern.compile("\\S+").matcher(fullAyeText);
                        int wordCounter = 0;
                        while (matcher.find()) {
                            int startIndex = matcher.start();
                            int endIndex = matcher.end();
                            if (wordCounter == currentIndex[0]) {
                                spannable.setSpan(new ForegroundColorSpan(currentHighlightColor), startIndex, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                            } else if (hideMemorizedWords && wordCounter > currentIndex[0] && wordCounter < memorizedCount) {
                                spannable.setSpan(new ForegroundColorSpan(Color.TRANSPARENT), startIndex, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                            }
                            wordCounter++;
                        }
                        if (currentViewHolder != null) {
                            currentViewHolder.textViewAye.setText(spannable);
                        }
                        if (currentViewHolder == null || currentIndex[0] >= wordCounter - 1) {
                            if (currentViewHolder != null) {
                                currentViewHolder.textViewAye.setText(fullAyeText);
                            }
                            currentRevealRunnable = null;
                            return;
                        }
                        currentIndex[0]++;
                        revealHandler.postDelayed(this, wordRevealDelay);
                    }
                };
                revealHandler.post(currentRevealRunnable);
            }

            @Override
            public void onWeakClicked(AyeData item, int position) {
                boolean wasPlaying = (position == currentPlayingAyePosition && mediaPlayer != null && mediaPlayer.isPlaying());
                int nextPosition = position;
                if (currentRevealRunnable != null) {
                    revealHandler.removeCallbacks(currentRevealRunnable);
                }
                int currentRating = item.getRating();
                if (currentRating > 0) {
                    int newRating = currentRating - 1;
                    animateFilterChange(currentRating, newRating, COLOR_WEAK_RED);
                    final int surahNum = item.getShso2();
                    updateAyeRating(item.getId(), newRating);
                    updateSurahSpinnerProgress(surahNum);
                    Toast.makeText(Mqkaml.this, "به مرحله " + newRating + " منتقل شد", Toast.LENGTH_SHORT).show();

                    String filterMode = getIntent().getStringExtra("FILTER_MODE");
                    if (filterMode == null) {
                        ayeList.remove(position);
                        adapter.notifyItemRemoved(position);
                        adapter.notifyItemRangeChanged(position, ayeList.size());
                        updateFilterCountsAsync();
                    } else {
                        item.setRating(newRating);
                        adapter.notifyItemChanged(position);
                    }

                } else {
                    Toast.makeText(Mqkaml.this, "امتیاز در کمترین حالت (0) قرار دارد", Toast.LENGTH_SHORT).show();
                    if(!wasPlaying) adapter.notifyItemChanged(position);
                }
                if (wasPlaying) {
                    if (nextPosition < ayeList.size()) {
                        startPlayback(nextPosition);
                    } else {
                        stopAudio();
                    }
                }
            }
            @Override
            public void onGoodClicked(AyeData item, int position) {
                boolean wasPlaying = (position == currentPlayingAyePosition && mediaPlayer != null && mediaPlayer.isPlaying());
                int nextPosition = position;
                if (currentRevealRunnable != null) {
                    revealHandler.removeCallbacks(currentRevealRunnable);
                }
                int currentRating = item.getRating();
                if (currentRating < 4) {
                    int newRating = currentRating + 1;
                    animateFilterChange(currentRating, newRating, COLOR_GOOD_GREEN);
                    final int surahNum = item.getShso2();
                    updateAyeRating(item.getId(), newRating);
                    updateSurahSpinnerProgress(surahNum);
                    Toast.makeText(Mqkaml.this, "به دسته " + newRating + " منتقل شد", Toast.LENGTH_SHORT).show();

                    String filterMode = getIntent().getStringExtra("FILTER_MODE");
                    if (filterMode == null) {
                        ayeList.remove(position);
                        adapter.notifyItemRemoved(position);
                        adapter.notifyItemRangeChanged(position, ayeList.size());
                        updateFilterCountsAsync();
                    } else {
                        item.setRating(newRating);
                        adapter.notifyItemChanged(position);
                    }
                } else {
                    Toast.makeText(Mqkaml.this, "آیه تثبیت شد!", Toast.LENGTH_SHORT).show();
                    updateAyeRating(item.getId(), 4);
                    if(!wasPlaying) adapter.notifyItemChanged(position);
                }
                if (wasPlaying) {
                    if (nextPosition < ayeList.size()) {
                        startPlayback(nextPosition);
                    } else {
                        stopAudio();
                    }
                }
            }

        }, currentFontSize, showTranslation, hideMemorizedWords);

        recyclerView.setAdapter(adapter);
        String filterMode = getIntent().getStringExtra("FILTER_MODE");
        if (filterMode != null && filterMode.equals("TODAY_REVIEW")) {
            surahSpinner.setEnabled(false);
            masterFilterLayout.setVisibility(View.GONE);
            dateFilterButton.setVisibility(View.GONE);
            filterTextViews.get(0).setVisibility(View.GONE);

            btnSettings.setText("مرور امروز");
            btnSettings.setClickable(false);

            loadTodaysReviewData();
        } else {
            surahSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    if (surahProgressList.size() > 1) {
                        loadAndDisplayData();
                    }
                }
                @Override public void onNothingSelected(AdapterView<?> parent) {}
            });
            new LoadInitialDataTask().execute();
        }
        audioProgressBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && mediaPlayer != null) mediaPlayer.seekTo(progress);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { seekBarHandler.removeCallbacks(updateSeekBarRunnable); }
            @Override public void onStopTrackingTouch(SeekBar seekBar) {
                if (mediaPlayer != null && mediaPlayer.isPlaying()) seekBarHandler.post(updateSeekBarRunnable);
            }
        });
    }

    private TextView createTopFilterButton(final int ratingFilterValue, final int selectionIndex) {
        TextView button = new TextView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f);
        params.setMargins(4, 0, 4, 0);
        button.setLayoutParams(params);
        button.setGravity(Gravity.CENTER);
        button.setPadding(8, 16, 8, 16);
        button.setTextSize(15f);
        button.setTextColor(COLOR_BLACK);
        button.setBackground(createFilterBackgroundDrawable(false)); // Use custom drawable
        button.setOnClickListener(v -> {
            currentRatingFilter = ratingFilterValue;
            updateFilterSelectionUI(selectionIndex);
            loadAndDisplayData();
        });
        return button;
    }

    private TextView createEqualFilterButton(final int ratingFilterValue, final int selectionIndex) {
        TextView filterTv = new TextView(this);
        LinearLayout.LayoutParams tvParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        tvParams.setMargins(4, 0, 4, 0);
        filterTv.setLayoutParams(tvParams);
        filterTv.setGravity(Gravity.CENTER);
        filterTv.setPadding(8, 16, 8, 16);
        filterTv.setTextSize(15f);
        filterTv.setTextColor(COLOR_BLACK);
        filterTv.setBackground(createFilterBackgroundDrawable(false)); // Use custom drawable
        filterTv.setOnClickListener(v -> {
            currentRatingFilter = ratingFilterValue;
            updateFilterSelectionUI(selectionIndex);
            loadAndDisplayData();
        });
        return filterTv;
    }

    private GradientDrawable createFilterBackgroundDrawable(boolean isSelected) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(dpToPx(8));
        drawable.setColor(isSelected ? COLOR_BLUE_HIGHLIGHT : COLOR_GRAY_LIGHT);
        drawable.setStroke(dpToPx(1), isSelected ? COLOR_PRIMARY_DARK_DEFAULT : Color.LTGRAY);
        return drawable;
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density + 0.5f);
    }


    @Override
    protected void onStop() {
        super.onStop();
        stopAudio();
        if (currentRevealRunnable != null) {
            revealHandler.removeCallbacks(currentRevealRunnable);
        }
    }

    private void loadTodaysReviewData() {
        new AsyncTask<Void, Void, List<AyeData>>() {

            @Override
            protected List<AyeData> doInBackground(Void... voids) {
                Calendar calendar = Calendar.getInstance();
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                long todayStartTimestamp = calendar.getTimeInMillis();

                String query = "SELECT id2, sname, aye, shaye, shso2, teay, COALESCE(g1, 0) as rating, tarj, COALESCE(g2, 0) as wordCount, COALESCE(teka, 0) as totalWords " +
                        "FROM users2 WHERE g3 >= " + todayStartTimestamp + " ORDER BY g3 DESC";

                List<AyeData> todaysList = new ArrayList<>();
                try {
                    myDbHelper.open();
                    Cursor cursor = myDbHelper.mydb.rawQuery(query, null);
                    if (cursor.moveToFirst()) {
                        do {
                            todaysList.add(new AyeData(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getInt(3), cursor.getInt(4), cursor.getInt(5), cursor.getInt(6), cursor.getString(7), cursor.getInt(8), cursor.getInt(9)));
                        } while (cursor.moveToNext());
                    }
                    cursor.close();
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    myDbHelper.close();
                }
                return todaysList;
            }

            @Override
            protected void onPostExecute(List<AyeData> result) {
                super.onPostExecute(result);
                refreshList(result);
            }
        }.execute();
    }

    private void updateFilterCountsAsync() {
        new AsyncTask<Void, Void, Map<Integer, Integer>>() {
            int surahNum = surahSpinner.getSelectedItemPosition();

            @Override
            protected Map<Integer, Integer> doInBackground(Void... voids) {
                SQLiteDatabase db = null;
                try {
                    myDbHelper.open();
                    db = myDbHelper.mydb;
                    return getFilterCountsFromDb(db, surahNum);
                } catch (Exception e) {
                    e.printStackTrace();
                    return new HashMap<>();
                } finally {
                    myDbHelper.close();
                }
            }

            @Override
            protected void onPostExecute(Map<Integer, Integer> counts) {
                updateFilterCountsUI(counts);
            }
        }.execute();
    }

    // =====================================================================================
    // ============================= DATABASE & LOADING METHODS ============================
    // =====================================================================================
    private void loadAndDisplayData() {
        new AsyncTask<Void, Void, Map.Entry<List<AyeData>, Map<Integer, Integer>>>() {
            int surahNum;
            int rating;

            @Override
            protected void onPreExecute() {
                if (currentRevealRunnable != null) revealHandler.removeCallbacks(currentRevealRunnable);
                surahNum = surahSpinner.getSelectedItemPosition();
                rating = currentRatingFilter;
            }

            @Override
            protected Map.Entry<List<AyeData>, Map<Integer, Integer>> doInBackground(Void... voids) {
                SQLiteDatabase db = null;
                try {
                    myDbHelper.open();
                    db = myDbHelper.mydb;
                    List<AyeData> data = fetchFilteredDataFromDb(db, surahNum, rating);
                    Map<Integer, Integer> counts = getFilterCountsFromDb(db, surahNum);
                    return new java.util.AbstractMap.SimpleEntry<>(data, counts);
                } catch (Exception e) {
                    e.printStackTrace();
                    return new java.util.AbstractMap.SimpleEntry<>(new ArrayList<>(), new HashMap<>());
                } finally {
                    myDbHelper.close();
                }
            }

            @Override
            protected void onPostExecute(Map.Entry<List<AyeData>, Map<Integer, Integer>> result) {
                refreshList(result.getKey());
                updateFilterCountsUI(result.getValue());
            }
        }.execute();
    }
    private List<SurahProgress> calculateAllSurahProgress(SQLiteDatabase db) {
        List<SurahProgress> progressList = new ArrayList<>();
        progressList.add(new SurahProgress(surahOptions[0], 0));

        SparseArray<int[]> surahStats = new SparseArray<>();
        Cursor cursor = null;
        try {
            String query = "SELECT shso2, SUM(COALESCE(g1, 0)), COUNT(*) FROM users2 WHERE shaye != 0 GROUP BY shso2";
            cursor = db.rawQuery(query, null);
            if (cursor.moveToFirst()) {
                do {
                    int surahNum = cursor.getInt(0);
                    int totalScore = cursor.getInt(1);
                    int totalVerses = cursor.getInt(2);
                    surahStats.put(surahNum, new int[]{totalScore, totalVerses});
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }

        for (int i = 1; i < surahOptions.length; i++) {
            int[] stats = surahStats.get(i);
            int progress = 0;
            if (stats != null) {
                int totalScore = stats[0];
                int totalVerses = stats[1];
                int maxPossibleScore = totalVerses * 4;
                if (maxPossibleScore > 0) {
                    progress = (int) (((double) totalScore / maxPossibleScore) * 100.0);
                }
            }
            progressList.add(new SurahProgress(surahOptions[i], progress));
        }
        return progressList;
    }
    private List<AyeData> fetchFilteredDataFromDb(SQLiteDatabase db, int surahNumber, int ratingFilter) {
        List<AyeData> results = new ArrayList<>();
        String selectColumns = "id2, sname, aye, shaye, shso2, teay, COALESCE(g1, 0) as rating, tarj, COALESCE(g2, 0) as wordCount, COALESCE(teka, 0) as totalWords";
        String baseQuery = "SELECT " + selectColumns + " FROM users2";
        List<String> selectionArgsList = new ArrayList<>();
        StringBuilder whereClause = new StringBuilder();

        if (surahNumber > 0) {
            whereClause.append("shso2 = ?");
            selectionArgsList.add(String.valueOf(surahNumber));
        }
        if (ratingFilter >= 0) {
            if (whereClause.length() > 0) whereClause.append(" AND ");
            whereClause.append("g1 = ?");
            selectionArgsList.add(String.valueOf(ratingFilter));
        }

        if (dateFilterStartDay >= 0 && dateFilterEndDay >= 0) {
            if (whereClause.length() > 0) whereClause.append(" AND ");

            Calendar startCal = Calendar.getInstance();
            startCal.set(Calendar.HOUR_OF_DAY, 0); startCal.set(Calendar.MINUTE, 0); startCal.set(Calendar.SECOND, 0); startCal.set(Calendar.MILLISECOND, 0);
            startCal.add(Calendar.DAY_OF_YEAR, -dateFilterEndDay); // 'end' is further in the past
            long lowerBoundTimestamp = startCal.getTimeInMillis();

            Calendar endCal = Calendar.getInstance();
            endCal.set(Calendar.HOUR_OF_DAY, 23); endCal.set(Calendar.MINUTE, 59); endCal.set(Calendar.SECOND, 59);
            endCal.add(Calendar.DAY_OF_YEAR, -dateFilterStartDay); // 'start' is closer to today
            long upperBoundTimestamp = endCal.getTimeInMillis();

            whereClause.append("g3 BETWEEN ? AND ?");
            selectionArgsList.add(String.valueOf(lowerBoundTimestamp));
            selectionArgsList.add(String.valueOf(upperBoundTimestamp));
        }

        String finalQuery = baseQuery;
        if (whereClause.length() > 0) {
            finalQuery += " WHERE " + whereClause.toString();
        } else {
            finalQuery += " WHERE shaye != 0";
        }
        finalQuery += " ORDER BY id2 ASC";
        Cursor cursor = null;
        try {
            String[] selectionArgs = selectionArgsList.toArray(new String[0]);
            cursor = db.rawQuery(finalQuery, selectionArgs);
            if (cursor.moveToFirst()) {
                do {
                    results.add(new AyeData(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getInt(3), cursor.getInt(4), cursor.getInt(5), cursor.getInt(6), cursor.getString(7), cursor.getInt(8), cursor.getInt(9)));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
        }
        if (surahNumber >= 1 && surahNumber != 9 && !results.isEmpty() && ratingFilter == -1 && dateFilterStartDay == -1) {
            AyeData bismillahData = new AyeData(0, results.get(0).getSname(), "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", 0, surahNumber, 0, 0, "به نام خداوند بخشنده مهربان", 0, 0);
            results.add(0, bismillahData);
        }
        return results;
    }

    private Map<Integer, Integer> getFilterCountsFromDb(SQLiteDatabase db, int surahNumber) {
        Map<Integer, Integer> counts = new HashMap<>();
        long totalCount = 0;

        StringBuilder whereClause = new StringBuilder("shaye != 0");
        List<String> selectionArgsList = new ArrayList<>();

        if (surahNumber > 0) {
            whereClause.append(" AND shso2 = ?");
            selectionArgsList.add(String.valueOf(surahNumber));
        }

        if (dateFilterStartDay >= 0 && dateFilterEndDay >= 0) {
            Calendar startCal = Calendar.getInstance();
            startCal.set(Calendar.HOUR_OF_DAY, 0); startCal.set(Calendar.MINUTE, 0); startCal.set(Calendar.SECOND, 0); startCal.set(Calendar.MILLISECOND, 0);
            startCal.add(Calendar.DAY_OF_YEAR, -dateFilterEndDay);
            long lowerBoundTimestamp = startCal.getTimeInMillis();

            Calendar endCal = Calendar.getInstance();
            endCal.set(Calendar.HOUR_OF_DAY, 23); endCal.set(Calendar.MINUTE, 59); endCal.set(Calendar.SECOND, 59);
            endCal.add(Calendar.DAY_OF_YEAR, -dateFilterStartDay);
            long upperBoundTimestamp = endCal.getTimeInMillis();

            whereClause.append(" AND g3 BETWEEN ? AND ?");
            selectionArgsList.add(String.valueOf(lowerBoundTimestamp));
            selectionArgsList.add(String.valueOf(upperBoundTimestamp));
        }

        Cursor cursor = null;
        try {
            String query = "SELECT g1, COUNT(*) FROM users2 WHERE " + whereClause.toString() + " GROUP BY g1";
            String[] selectionArgs = selectionArgsList.toArray(new String[0]);
            cursor = db.rawQuery(query, selectionArgs);

            if (cursor.moveToFirst()) {
                do {
                    int rating = cursor.getInt(0);
                    int count = cursor.getInt(1);
                    counts.put(rating, count);
                    totalCount += count;
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) cursor.close();
        }
        counts.put(-1, (int) totalCount);
        return counts;
    }

    public void updateAyeRating(int ayeId, int rating) {
        try {
            myDbHelper.open();
            ContentValues values = new ContentValues();
            values.put("g1", rating);
            values.put("g3", System.currentTimeMillis());
            myDbHelper.mydb.update("users2", values, "id2 = ?", new String[]{String.valueOf(ayeId)});
        } catch (Exception e) { e.printStackTrace(); } finally { myDbHelper.close(); }
    }
    public void updateWordCount(int ayeId, int count) {
        try {
            myDbHelper.open();
            ContentValues values = new ContentValues(); values.put("g2", count);
            myDbHelper.mydb.update("users2", values, "id2 = ?", new String[]{String.valueOf(ayeId)});
        } catch (Exception e) { e.printStackTrace(); } finally { myDbHelper.close(); }
    }
    private void updateSurahSpinnerProgress(int surahNumber) {
        new AsyncTask<Integer, Void, Integer>() {
            @Override
            protected Integer doInBackground(Integer... integers) {
                int sNum = integers[0];
                if (sNum <= 0) return -1;
                Cursor totalCursor = null;
                Cursor sumCursor = null;
                int totalVerseCount = 0;
                int currentScoreSum = 0;
                try {
                    myDbHelper.open();
                    totalCursor = myDbHelper.mydb.rawQuery("SELECT COUNT(*) FROM users2 WHERE shso2 = ? AND shaye != 0", new String[]{String.valueOf(sNum)});
                    if (totalCursor.moveToFirst()) totalVerseCount = totalCursor.getInt(0);
                    if (totalVerseCount == 0) return 0;
                    sumCursor = myDbHelper.mydb.rawQuery("SELECT SUM(COALESCE(g1, 0)) FROM users2 WHERE shso2 = ?", new String[]{String.valueOf(sNum)});
                    if (sumCursor.moveToFirst()) currentScoreSum = sumCursor.getInt(0);
                } catch (Exception e) { e.printStackTrace();
                } finally {
                    if (totalCursor != null) totalCursor.close();
                    if (sumCursor != null) sumCursor.close();
                    myDbHelper.close();
                }
                int maxPossibleScore = totalVerseCount * 4;
                if (maxPossibleScore == 0) return 0;
                return (int) (((double) currentScoreSum / maxPossibleScore) * 100.0);
            }

            @Override
            protected void onPostExecute(Integer newProgress) {
                if (newProgress != -1 && surahNumber > 0 && surahNumber < surahProgressList.size()) {
                    surahProgressList.get(surahNumber).setProgress(newProgress);
                    if (surahSpinnerAdapter != null) surahSpinnerAdapter.notifyDataSetChanged();
                }
            }
        }.execute(surahNumber);
    }

    // =====================================================================================
    // =============================== UI & HELPER METHODS =================================
    // =====================================================================================

    private void refreshList(List<AyeData> newData) {
        stopAudio();
        ayeList.clear();
        if (newData != null && !newData.isEmpty()) {
            ayeList.addAll(newData);
        }
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        if (recyclerView != null && ayeList.size() > 0) {
            recyclerView.scrollToPosition(0);
        }
    }

    private void updateFilterCountsUI(Map<Integer, Integer> counts) {
        for (int i = 0; i < filterTextViews.size(); i++) {
            final int ratingValue = (i == 0) ? -1 : (i - 1);
            Integer count = counts.get(ratingValue);
            if (count == null) count = 0;

            String text;
            if (i == 0) {
                text = "همه\n" + count;
            } else {
                text = "مرحله " + ratingValue + "\n" + count;
            }

            TextView filterTv = filterTextViews.get(i);
            filterTv.setLineSpacing(1f, 1.1f);
            filterTv.setText(text);
        }
    }

    private void updateFilterSelectionUI(int selectedIndex) {
        for (int i = 0; i < filterTextViews.size(); i++) {
            TextView tv = filterTextViews.get(i);
            if (i == selectedIndex) {
                tv.setBackground(createFilterBackgroundDrawable(true)); // Selected background
                tv.setTextColor(COLOR_WHITE);
                tv.setTypeface(null, Typeface.BOLD);
            } else {
                tv.setBackground(createFilterBackgroundDrawable(false)); // Default background
                tv.setTextColor(COLOR_BLACK);
                tv.setTypeface(null, Typeface.NORMAL);
            }
        }
    }

    // START: >>>>> NEW AND MODIFIED DATE FILTERING METHODS <<<<<
    /**
     * یک دیالوگ برای ویرایش یک محدوده زمانی خاص نمایش می‌دهد و نتیجه را ذخیره می‌کند.
     * @param rangeIndex ایندکس محدوده (مثلا ۱ تا ۵) برای ساخت کلید SharedPreferences
     * @param currentStart مقدار شروع فعلی برای نمایش در EditText
     * @param currentEnd مقدار پایان فعلی برای نمایش در EditText
     * @param mainDialog دیالوگ اصلی که باید پس از ذخیره بسته شود
     */
    private void showEditRangeDialog(final int rangeIndex, int currentStart, int currentEnd, final AlertDialog mainDialog) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("ویرایش محدوده روز (" + rangeIndex + ")");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dpToPx(20), dpToPx(15), dpToPx(20), dpToPx(10));

        TextView hint1 = new TextView(this);
        hint1.setText("از چند روز قبل؟ (0 برای امروز)");
        hint1.setPadding(0, dpToPx(5), 0, 0);
        layout.addView(hint1);
        final EditText startInput = new EditText(this);
        startInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        startInput.setText(String.valueOf(currentStart));
        startInput.setHint("مثلا ۳");
        layout.addView(startInput);

        TextView hint2 = new TextView(this);
        hint2.setText("تا چند روز قبل؟");
        hint2.setPadding(0, dpToPx(15), 0, 0);
        layout.addView(hint2);
        final EditText endInput = new EditText(this);
        endInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        endInput.setText(String.valueOf(currentEnd));
        endInput.setHint("مثلا ۶");
        layout.addView(endInput);

        builder.setView(layout);

        builder.setPositiveButton("ذخیره", (dialog, which) -> {
            try {
                int start = Integer.parseInt(startInput.getText().toString());
                int end = Integer.parseInt(endInput.getText().toString());

                if (start < 0 || end < 0) {
                    Toast.makeText(Mqkaml.this, "اعداد باید مثبت باشند", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (start > end) {
                    Toast.makeText(Mqkaml.this, "شروع محدوده باید کوچکتر یا مساوی پایان باشد", Toast.LENGTH_SHORT).show();
                    return;
                }

                SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putInt("CustomRange" + rangeIndex + "Start", start);
                editor.putInt("CustomRange" + rangeIndex + "End", end);
                editor.apply();

                dialog.dismiss();
                mainDialog.dismiss(); // بستن دیالوگ اصلی تاریخ
                showDateRangeDialog(); // باز کردن مجدد آن برای بارگذاری مقادیر جدید

            } catch (NumberFormatException e) {
                Toast.makeText(Mqkaml.this, "لطفا اعداد معتبر وارد کنید", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("لغو", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    /**
     * تعداد آیات مرور شده در یک بازه زمانی مشخص (بر اساس روزهای قبل) را از دیتابیس می‌خواند
     * @param startDay روز شروع (مثلا ۰ برای امروز)
     * @param endDay روز پایان (مثلا ۲ برای ۲ روز قبل)
     * @return تعداد آیات
     */
    private int getReviewCountForRange(int startDay, int endDay) {
        int count = 0;
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            myDbHelper.open();
            db = myDbHelper.mydb;

            // محاسبه محدوده زمانی بر اساس timestamp
            Calendar startCal = Calendar.getInstance();
            startCal.set(Calendar.HOUR_OF_DAY, 0); startCal.set(Calendar.MINUTE, 0); startCal.set(Calendar.SECOND, 0);
            startCal.add(Calendar.DAY_OF_YEAR, -endDay); // روز بزرگتر دورتر است
            long lowerBoundTimestamp = startCal.getTimeInMillis();

            Calendar endCal = Calendar.getInstance();
            endCal.set(Calendar.HOUR_OF_DAY, 23); endCal.set(Calendar.MINUTE, 59); endCal.set(Calendar.SECOND, 59);
            endCal.add(Calendar.DAY_OF_YEAR, -startDay); // روز کوچکتر نزدیکتر است
            long upperBoundTimestamp = endCal.getTimeInMillis();

            String query = "SELECT COUNT(*) FROM users2 WHERE g3 BETWEEN ? AND ?";
            cursor = db.rawQuery(query, new String[]{String.valueOf(lowerBoundTimestamp), String.valueOf(upperBoundTimestamp)});

            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
            myDbHelper.close();
        }
        return count;
    }

    private void showDateRangeDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("انتخاب روز مرور");

        ScrollView scrollView = new ScrollView(this);
        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(dpToPx(10), dpToPx(5), dpToPx(10), dpToPx(5));
        scrollView.addView(dialogLayout);

        ProgressBar progressBar = new ProgressBar(this);
        progressBar.setPadding(0, dpToPx(20), 0, dpToPx(20));
        dialogLayout.addView(progressBar);

        builder.setView(scrollView);
        builder.setNeutralButton("نمایش بدون فیلتر", (dialog, which) -> {
            dateFilterStartDay = -1;
            dateFilterEndDay = -1;
            updateDateFilterButtonText();
            loadAndDisplayData();
        });
        builder.setNegativeButton("بستن", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();

        // کلاس داخلی برای نگهداری اطلاعات هر محدوده
        class RangeData {
            final int start, end, count;
            RangeData(int start, int end, int count) {
                this.start = start; this.end = end; this.count = count;
            }
        }

        new AsyncTask<Void, Void, List<RangeData>>() {
            @Override
            protected List<RangeData> doInBackground(Void... voids) {
                List<RangeData> results = new ArrayList<>();
                SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

                // محاسبه تعداد برای امروز و دیروز
                results.add(new RangeData(0, 0, getReviewCountForRange(0, 0)));
                results.add(new RangeData(1, 1, getReviewCountForRange(1, 1)));

                // خواندن و محاسبه تعداد برای ۵ محدوده‌ سفارشی
                results.add(new RangeData(prefs.getInt(KEY_CUSTOM_RANGE_1_START, 3), prefs.getInt(KEY_CUSTOM_RANGE_1_END, 6), 0));
                results.add(new RangeData(prefs.getInt(KEY_CUSTOM_RANGE_2_START, 7), prefs.getInt(KEY_CUSTOM_RANGE_2_END, 14), 0));
                results.add(new RangeData(prefs.getInt(KEY_CUSTOM_RANGE_3_START, 15), prefs.getInt(KEY_CUSTOM_RANGE_3_END, 21), 0));
                results.add(new RangeData(prefs.getInt(KEY_CUSTOM_RANGE_4_START, 22), prefs.getInt(KEY_CUSTOM_RANGE_4_END, 30), 0));
                results.add(new RangeData(prefs.getInt(KEY_CUSTOM_RANGE_5_START, 31), prefs.getInt(KEY_CUSTOM_RANGE_5_END, 60), 0));

                // بعد از خواندن محدوده، تعداد آیات را محاسبه می‌کنیم
                for (int i = 2; i < results.size(); i++) { // از ایندکس ۲ شروع می‌کنیم چون ۰ و ۱ برای امروز و دیروز هستند
                    RangeData currentRange = results.get(i);
                    int count = getReviewCountForRange(currentRange.start, currentRange.end);
                    results.set(i, new RangeData(currentRange.start, currentRange.end, count)); // به‌روزرسانی با تعداد
                }

                return results;
            }

            @Override
            protected void onPostExecute(List<RangeData> results) {
                dialogLayout.removeView(progressBar);

                // دکمه امروز
                Button todayButton = new Button(Mqkaml.this);
                todayButton.setText("امروز (" + results.get(0).count + " آیه)");
                todayButton.setBackground(createRangeButtonDrawable(results.get(0).count > 0, false));
                todayButton.setTextColor(results.get(0).count > 0 ? COLOR_RANGE_BUTTON_FILLED_TEXT : COLOR_RANGE_BUTTON_DEFAULT_TEXT);
                todayButton.setOnClickListener(v -> {
                    dateFilterStartDay = 0; dateFilterEndDay = 0;
                    updateDateFilterButtonText(); loadAndDisplayData(); dialog.dismiss();
                });
                LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                buttonParams.setMargins(0, dpToPx(4), 0, dpToPx(4));
                todayButton.setLayoutParams(buttonParams);
                dialogLayout.addView(todayButton);

                // دکمه دیروز
                Button yesterdayButton = new Button(Mqkaml.this);
                yesterdayButton.setText("دیروز (" + results.get(1).count + " آیه)");
                yesterdayButton.setBackground(createRangeButtonDrawable(results.get(1).count > 0, false));
                yesterdayButton.setTextColor(results.get(1).count > 0 ? COLOR_RANGE_BUTTON_FILLED_TEXT : COLOR_RANGE_BUTTON_DEFAULT_TEXT);
                yesterdayButton.setOnClickListener(v -> {
                    dateFilterStartDay = 1; dateFilterEndDay = 1;
                    updateDateFilterButtonText(); loadAndDisplayData(); dialog.dismiss();
                });
                yesterdayButton.setLayoutParams(buttonParams);
                dialogLayout.addView(yesterdayButton);


                // --- خط جدا کننده ---
                View divider = new View(Mqkaml.this);
                LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(2));
                dividerParams.setMargins(0, dpToPx(10), 0, dpToPx(10));
                divider.setLayoutParams(dividerParams);
                divider.setBackgroundColor(COLOR_DIVIDER);
                dialogLayout.addView(divider);

                // عنوان برای محدوده های قابل ویرایش
                TextView customTitle = new TextView(Mqkaml.this);
                customTitle.setText("محدوده‌های مرور دلخواه");
                customTitle.setGravity(Gravity.CENTER);
                customTitle.setTextSize(18f);
                customTitle.setTypeface(null, Typeface.BOLD);
                customTitle.setPadding(0, dpToPx(5), 0, dpToPx(5));
                dialogLayout.addView(customTitle);

                // ایجاد ردیف‌ها برای ۵ محدوده سفارشی
                for (int i = 0; i < 5; i++) {
                    final int rangeIndex = i + 1; // ایندکس محدوده (1 تا 5)
                    final RangeData range = results.get(i + 2); // از ایندکس 2 لیست نتایج شروع می‌کنیم
                    LinearLayout row = createCustomRangeRowV2(
                            rangeIndex,
                            range.start,
                            range.end,
                            range.count,
                            () -> showEditRangeDialog(rangeIndex, range.start, range.end, dialog),
                            () -> {
                                dateFilterStartDay = range.start; dateFilterEndDay = range.end;
                                updateDateFilterButtonText(); loadAndDisplayData(); dialog.dismiss();
                            }
                    );
                    dialogLayout.addView(row);
                }
            }
        }.execute();

        dialog.show();
    }
    // END: >>>>> HEAVILY MODIFIED METHOD V3 <<<<<

    /**
     * یک Drawable برای پس‌زمینه دکمه‌های محدوده ایجاد می‌کند.
     * @param isFilled اگر محدوده حاوی آیه است.
     * @param isEditButton اگر برای دکمه ویرایش است.
     * @return GradientDrawable
     */
    private GradientDrawable createRangeButtonDrawable(boolean isFilled, boolean isEditButton) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(dpToPx(8));

        if (isEditButton) {
            drawable.setColor(COLOR_EDIT_BUTTON_BG);
            drawable.setStroke(dpToPx(1), Color.parseColor("#E65100")); // Darker orange stroke
        } else if (isFilled) {
            drawable.setColor(COLOR_RANGE_BUTTON_FILLED_BG);
            drawable.setStroke(dpToPx(1), Color.parseColor("#388E3C")); // Darker green stroke
        } else {
            drawable.setColor(COLOR_RANGE_BUTTON_DEFAULT_BG);
            drawable.setStroke(dpToPx(1), Color.parseColor("#D0D0D0")); // Light gray stroke
        }
        return drawable;
    }

    /**
     * یک ردیف (LinearLayout) برای نمایش محدوده سفارشی شامل متن، تعداد و دکمه ویرایش ایجاد می‌کند (نسخه ۲)
     * @param rangeIndex ایندکس محدوده (مثلا ۱ تا ۵)
     * @param startDay روز شروع
     * @param endDay روز پایان
     * @param count تعداد آیات
     * @param onEditClickListener رویداد کلیک برای دکمه ویرایش
     * @param onApplyClickListener رویداد کلیک برای اعمال فیلتر
     * @return یک ویجت LinearLayout آماده برای افزودن به دیالوگ
     */
    private LinearLayout createCustomRangeRowV2(int rangeIndex, int startDay, int endDay, int count, Runnable onEditClickListener, Runnable onApplyClickListener) {
        LinearLayout rowLayout = new LinearLayout(this);
        rowLayout.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rowParams.setMargins(0, dpToPx(4), 0, dpToPx(4)); // Vertical margin
        rowLayout.setLayoutParams(rowParams);
        rowLayout.setGravity(Gravity.CENTER_VERTICAL);

        // دکمه اصلی نمایش محدوده
        Button applyButton = new Button(this);
        String label = (startDay == endDay) ? (startDay + " روز قبل") : ("روزهای " + startDay + " تا " + endDay);
        applyButton.setText(label + " (" + count + " آیه)");
        LinearLayout.LayoutParams applyButtonParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        applyButtonParams.setMarginEnd(dpToPx(8)); // کمی فاصله از دکمه ویرایش
        applyButton.setLayoutParams(applyButtonParams);
        applyButton.setTextSize(16f);

        // تنظیم پس‌زمینه بر اساس وجود آیه
        applyButton.setBackground(createRangeButtonDrawable(count > 0, false));
        applyButton.setTextColor(count > 0 ? COLOR_RANGE_BUTTON_FILLED_TEXT : COLOR_RANGE_BUTTON_DEFAULT_TEXT);
        applyButton.setOnClickListener(v -> onApplyClickListener.run());
        rowLayout.addView(applyButton);

        // دکمه ویرایش
        Button editButton = new Button(this);
        editButton.setText("ویرایش");
        editButton.setTextSize(14f);
        editButton.setBackground(createRangeButtonDrawable(false, true)); // Custom drawable for edit button
        editButton.setTextColor(COLOR_EDIT_BUTTON_TEXT);
        editButton.setPadding(dpToPx(8), dpToPx(4), dpToPx(8), dpToPx(4)); // Smaller padding
        LinearLayout.LayoutParams editButtonParams = new LinearLayout.LayoutParams(
                dpToPx(80), // Fixed width for edit button
                ViewGroup.LayoutParams.WRAP_CONTENT);
        editButton.setLayoutParams(editButtonParams);
        editButton.setOnClickListener(v -> onEditClickListener.run());
        rowLayout.addView(editButton);

        return rowLayout;
    }


    private void updateDateFilterButtonText() {
        if (dateFilterStartDay > -1) {
            if (dateFilterStartDay == dateFilterEndDay) { // Single day filter
                switch (dateFilterStartDay) {
                    case 0: dateFilterButton.setText("امروز"); break;
                    case 1: dateFilterButton.setText("دیروز"); break;
                    default: dateFilterButton.setText(dateFilterStartDay + " روز قبل"); break;
                }
            } else { // Date range filter
                dateFilterButton.setText("از " + dateFilterStartDay + " تا " + dateFilterEndDay + " روز قبل");
            }
        } else {
            dateFilterButton.setText("تاریخ");
        }
    }
    // END: >>>>> NEW AND MODIFIED DATE FILTERING METHODS <<<<<

    private void openSettingsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("تنظیمات");
        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(dpToPx(20), dpToPx(20), dpToPx(20), dpToPx(20));
        Button gariButton = new Button(this); gariButton.setText("قاری: " + gariDisplayNames[currentGariIndex]); gariButton.setOnClickListener(v -> showGariSelectionDialog(gariButton));
        Button repeatButton = new Button(this); repeatButton.setText("تعداد تکرار: " + repeatCount + " بار"); repeatButton.setOnClickListener(v -> showRepeatSelectionDialog(repeatButton));
        Button delayButton = new Button(this); delayButton.setText("تأخیر: " + (delayBetweenAyahs / 1000.0) + " ثانیه"); delayButton.setOnClickListener(v -> showDelaySelectionDialog(delayButton));
        Button fontButton = new Button(this); fontButton.setText("اندازه فونت: " + (int)currentFontSize); fontButton.setOnClickListener(v -> showFontSizeSelectionDialog(fontButton));
        Button bgColorButton = new Button(this); bgColorButton.setText("تغییر رنگ پس‌زمینه"); bgColorButton.setOnClickListener(v -> showColorPickerDialog());
        Button highlightColorButton = new Button(this);
        highlightColorButton.setText("تغییر رنگ هایلایت کلمه");
        highlightColorButton.setOnClickListener(v -> showHighlightColorPickerDialog());

        Button wordDelayButton = new Button(this);
        wordDelayButton.setText("سرعت نمایش کلمات: " + wordRevealDelay + " میلی‌ثانیه");
        wordDelayButton.setOnClickListener(v -> showWordRevealDelayDialog(wordDelayButton));

        SwitchCompat translationSwitch = new SwitchCompat(this);
        translationSwitch.setText("نمایش ترجمه"); translationSwitch.setChecked(showTranslation);
        translationSwitch.setTextSize(16f);
        translationSwitch.setPadding(dpToPx(8), dpToPx(12), dpToPx(8), dpToPx(12));
        translationSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            showTranslation = isChecked;
            SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
            editor.putBoolean(KEY_SHOW_TRANSLATION, showTranslation); editor.apply();
            if (adapter != null) adapter.setShowTranslation(showTranslation);
        });
        dialogLayout.addView(gariButton);
        dialogLayout.addView(repeatButton);
        dialogLayout.addView(delayButton);
        dialogLayout.addView(wordDelayButton);
        dialogLayout.addView(fontButton);
        dialogLayout.addView(bgColorButton);
        dialogLayout.addView(highlightColorButton);
        dialogLayout.addView(translationSwitch);
        builder.setView(dialogLayout);
        builder.setPositiveButton("بستن", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    private void showWordRevealDelayDialog(Button delayButton) {
        final String[] delayOptions = {"آهسته (1200ms)", "متوسط (900ms)", "سریع (600ms)", "خیلی سریع (400ms)"};
        final int[] delayValues = {1200, 900, 600, 400};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("انتخاب سرعت نمایش کلمات");
        int checkedItem = -1;
        for (int i = 0; i < delayValues.length; i++) {
            if (delayValues[i] == wordRevealDelay) {
                checkedItem = i;
                break;
            }
        }
        builder.setSingleChoiceItems(delayOptions, checkedItem, (dialog, which) -> {
            wordRevealDelay = delayValues[which];
            delayButton.setText("سرعت نمایش کلمات: " + wordRevealDelay + " میلی‌ثانیه");

            SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
            editor.putInt(KEY_WORD_REVEAL_DELAY, wordRevealDelay);
            editor.apply();

            dialog.dismiss();
        });
        builder.create().show();
    }

    private void showGariSelectionDialog(Button gariButton) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("انتخاب قاری");
        builder.setSingleChoiceItems(gariDisplayNames, currentGariIndex, (dialog, which) -> {
            currentGariIndex = which;
            gariButton.setText("قاری: " + gariDisplayNames[currentGariIndex]);
            SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
            editor.putInt(KEY_GARI_INDEX, which);
            editor.apply();
            dialog.dismiss();
        });
        builder.create().show();
    }
    private void showRepeatSelectionDialog(Button repeatButton) {
        final String[] repeatOptions = {"1 بار", "2 بار", "3 بار", "5 بار", "7 بار", "10 بار"}; final int[] repeatValues = {1, 2, 3, 5, 7, 10};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("انتخاب تعداد تکرار");
        int checkedItem = -1; for (int i = 0; i < repeatValues.length; i++) if (repeatValues[i] == repeatCount) checkedItem = i;
        builder.setSingleChoiceItems(repeatOptions, checkedItem, (dialog, which) -> {
            repeatCount = repeatValues[which];
            repeatButton.setText("تعداد تکرار: " + repeatCount + " بار");
            dialog.dismiss();
        });
        builder.create().show();
    }
    private void showDelaySelectionDialog(Button delayButton) {
        final String[] delayOptions = {"نیم ثانیه", "5 ثانیه", "10 ثانیه", "30 ثانیه", "یک دقیقه", " سه دقیقه"}; final int[] delayValues = {500, 5000, 10000, 30000, 60000, 180000};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("انتخاب تأخیر بین آیات");
        int checkedItem = -1; for (int i = 0; i < delayValues.length; i++) if (delayValues[i] == delayBetweenAyahs) checkedItem = i;
        builder.setSingleChoiceItems(delayOptions, checkedItem, (dialog, which) -> {
            delayBetweenAyahs = delayValues[which];
            delayButton.setText("تأخیر: " + delayOptions[which]);
            dialog.dismiss();
        });
        builder.create().show();
    }
    private void showFontSizeSelectionDialog(Button fontButton) {
        final String[] sizeNames = {"کوچک (18)", "متوسط (22)", "بزرگ (26)", "خیلی بزرگ (30)"}; final float[] sizeValues = {18f, 22f, 26f, 30f};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("انتخاب اندازه فونت");
        int checkedItem = -1; for (int i = 0; i < sizeValues.length; i++) if (sizeValues[i] == currentFontSize) checkedItem = i;
        builder.setSingleChoiceItems(sizeNames, checkedItem, (dialog, which) -> {
            currentFontSize = sizeValues[which];
            fontButton.setText("اندازه فونت: " + (int)currentFontSize);
            SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
            editor.putFloat(KEY_FONT_SIZE, currentFontSize);
            editor.apply();
            if (adapter != null) {
                adapter.setFontSize(currentFontSize);
                adapter.notifyDataSetChanged();
            }
            dialog.dismiss();
        });
        builder.create().show();
    }
    private void showColorPickerDialog() {
        ColorPickerDialogBuilder.with(this).setTitle("انتخاب رنگ پس‌زمینه").initialColor(currentBackgroundColor)
                .wheelType(ColorPickerView.WHEEL_TYPE.FLOWER).density(12)
                .setPositiveButton("انتخاب", (dialog, selectedColor, allColors) -> {
                    currentBackgroundColor = selectedColor;
                    recyclerView.setBackgroundColor(currentBackgroundColor);
                    SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
                    editor.putInt(KEY_BACKGROUND_COLOR, currentBackgroundColor);
                    editor.apply();
                }).setNegativeButton("لغو", (dialog, which) -> {}).build().show();
    }
    private void showHighlightColorPickerDialog() {
        ColorPickerDialogBuilder.with(this).setTitle("انتخاب رنگ هایلایت").initialColor(currentHighlightColor)
                .wheelType(ColorPickerView.WHEEL_TYPE.FLOWER).density(12)
                .setPositiveButton("انتخاب", (dialog, selectedColor, allColors) -> {
                    currentHighlightColor = selectedColor;
                    SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
                    editor.putInt(KEY_HIGHLIGHT_COLOR, currentHighlightColor); editor.apply();
                }).setNegativeButton("لغو", (dialog, which) -> {}).build().show();
    }
    private void showWordCountDialog(final AyeData item, final int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("تغییر کلمات حفظ شده");
        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(dpToPx(20), dpToPx(15), dpToPx(20), dpToPx(15));
        dialogLayout.setGravity(Gravity.CENTER);
        TextView countDisplayTextView = new TextView(this);
        countDisplayTextView.setText(item.getMemorizedWordCount() + " / " + item.getTotalWordCount());
        countDisplayTextView.setTextSize(24f);
        countDisplayTextView.setTypeface(null, Typeface.BOLD);
        countDisplayTextView.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams displayParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        displayParams.setMargins(0, 0, 0, dpToPx(20));
        countDisplayTextView.setLayoutParams(displayParams);
        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonLayout.setGravity(Gravity.CENTER);
        Button minusButton = new Button(this);
        minusButton.setText("—");
        minusButton.setTextSize(20f);
        Button plusButton = new Button(this);
        plusButton.setText("+");
        plusButton.setTextSize(20f);
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(dpToPx(60), ViewGroup.LayoutParams.WRAP_CONTENT);
        buttonParams.setMargins(dpToPx(10), 0, dpToPx(10), 0);
        minusButton.setLayoutParams(buttonParams);
        plusButton.setLayoutParams(buttonParams);
        buttonLayout.addView(minusButton);
        buttonLayout.addView(plusButton);
        Button setMaxButton = new Button(this);
        setMaxButton.setText("حفظ کامل آیه");
        LinearLayout.LayoutParams maxButtonParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        maxButtonParams.setMargins(0, dpToPx(20), 0, 0);
        setMaxButton.setLayoutParams(maxButtonParams);
        dialogLayout.addView(countDisplayTextView);
        dialogLayout.addView(buttonLayout);
        dialogLayout.addView(setMaxButton);
        builder.setView(dialogLayout);

        builder.setNegativeButton("بستن", (dialogInterface, which) -> dialogInterface.dismiss());

        final AlertDialog dialog = builder.create();
        android.view.Window window = dialog.getWindow();
        if (window != null) {
            android.view.WindowManager.LayoutParams layoutParams = new android.view.WindowManager.LayoutParams();
            layoutParams.copyFrom(window.getAttributes());
            layoutParams.gravity = Gravity.CENTER_HORIZONTAL;
            int yOffsetDp = 150;
            float density = getResources().getDisplayMetrics().density;
            layoutParams.y = (int) (yOffsetDp * density);
            window.setAttributes(layoutParams);
        }
        final int maxValue = item.getTotalWordCount();
        plusButton.setOnClickListener(v -> {
            int currentCount = item.getMemorizedWordCount();
            if (currentCount < maxValue) {
                int newCount = currentCount + 1;
                item.setMemorizedWordCount(newCount);
                updateWordCount(item.getId(), newCount);
                adapter.notifyItemChanged(position);
                countDisplayTextView.setText(newCount + " / " + maxValue);
            }
        });
        minusButton.setOnClickListener(v -> {
            int currentCount = item.getMemorizedWordCount();
            if (currentCount > 0) {
                int newCount = currentCount - 1;
                item.setMemorizedWordCount(newCount);
                updateWordCount(item.getId(), newCount);
                adapter.notifyItemChanged(position);
                countDisplayTextView.setText(newCount + " / " + maxValue);
            }
        });
        setMaxButton.setOnClickListener(v -> {
            item.setMemorizedWordCount(maxValue);
            updateWordCount(item.getId(), maxValue);
            adapter.notifyItemChanged(position);
            countDisplayTextView.setText(maxValue + " / " + maxValue);
            dialog.dismiss();
        });
        dialog.show();
    }
    public void playAudio(String url, MediaPlayer.OnCompletionListener completionListener) {
        if (mediaPlayer != null) { mediaPlayer.release(); mediaPlayer = null; }
        mediaPlayer = new MediaPlayer();
        mediaPlayer.setAudioAttributes(new AudioAttributes.Builder().setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).setUsage(AudioAttributes.USAGE_MEDIA).build());
        try {
            mediaPlayer.setDataSource(url);
            mediaPlayer.setOnPreparedListener(mp -> {
                mp.start();
                startWordSync(mp.getDuration());
                int duration = mp.getDuration(); audioProgressBar.setMax(duration);
                totalTimeTextView.setText(formatTime(duration));
                updateSeekBarRunnable = new Runnable() {
                    @Override
                    public void run() {
                        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                            int currentPosition = mediaPlayer.getCurrentPosition();
                            audioProgressBar.setProgress(currentPosition);
                            currentTimeTextView.setText(formatTime(currentPosition));
                            seekBarHandler.postDelayed(this, 1000);
                        }
                    }
                };
                seekBarHandler.post(updateSeekBarRunnable);
            });
            mediaPlayer.setOnCompletionListener(completionListener);
            mediaPlayer.prepareAsync();
        } catch (IOException e) { e.printStackTrace(); stopAudio(); }
    }

    public void stopAudio() {
        stopWordSync();
        playbackHandler.removeCallbacksAndMessages(null); seekBarHandler.removeCallbacks(updateSeekBarRunnable);
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) mediaPlayer.stop();
            mediaPlayer.release(); mediaPlayer = null;
        }
        if(adapter != null) adapter.setPlayingPosition(-1);
        currentPlayingAyePosition = -1; currentRepeat = 0;
        if (audioProgressBar != null) audioProgressBar.setProgress(0);
        if (currentTimeTextView != null) currentTimeTextView.setText("00:00");
        if (totalTimeTextView != null) totalTimeTextView.setText("00:00");
    }

    private void startPlayback(int startPosition) {
        if (currentRevealRunnable != null) {
            revealHandler.removeCallbacks(currentRevealRunnable);
        }
        stopAudio();
        if (startPosition >= ayeList.size()) {
            Toast.makeText(this, "پایان لیست", Toast.LENGTH_SHORT).show();
            return;
        }
        currentPlayingAyePosition = startPosition;
        currentRepeat = 0;
        playCurrentAye();
    }

    private void playCurrentAye() {
        if (!isNetworkAvailable()) {
            Toast.makeText(this, "لطفا اینترنت خود را برای پخش صوت وصل کنید", Toast.LENGTH_LONG).show();
            stopAudio(); return;
        }
        if (currentPlayingAyePosition < 0 || currentPlayingAyePosition >= ayeList.size()) {
            stopAudio(); Toast.makeText(this, "پایان لیست", Toast.LENGTH_SHORT).show(); return;
        }
        adapter.setPlayingPosition(currentPlayingAyePosition);
        LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
        if (layoutManager != null) {
            int offset = recyclerView.getHeight() / 50;
            layoutManager.scrollToPositionWithOffset(currentPlayingAyePosition, offset);
        }
        AyeData item = ayeList.get(currentPlayingAyePosition);
        String path;
        if (item.getShaye() == 0) {
            path = "https://dl.hefzonnoor.ir/hifz/audio/" + gariFolderNames[currentGariIndex] + "/001001.mp3";
        } else {
            String snum = String.format(Locale.US, "%03d", item.getShso2());
            String anum = String.format(Locale.US, "%03d", item.getShaye());
            path = "https://dl.hefzonnoor.ir/hifz/audio/" + gariFolderNames[currentGariIndex] + "/" + snum + anum + ".mp3";
        }
        playAudio(path, mp -> {
            currentRepeat++;
            if (currentRepeat < repeatCount) {
                playbackHandler.postDelayed(this::playCurrentAye, delayBetweenAyahs);
            } else {
                currentRepeat = 0;
                currentPlayingAyePosition++;
                playbackHandler.postDelayed(this::playCurrentAye, delayBetweenAyahs);
            }
        });
    }
    private void startWordSync(int totalDuration) {
        if (currentPlayingAyePosition == -1 || ayeList.isEmpty()) return;
        AyeData currentAye = ayeList.get(currentPlayingAyePosition);
        int totalWords = currentAye.getTotalWordCount();
        if (totalWords == 0 || totalDuration == 0) return;
        long averageTimePerWord = totalDuration / totalWords;
        lastHighlightedWordIndex = -1;
        syncRunnable = new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer == null || !mediaPlayer.isPlaying()) {
                    return;
                }
                int currentTime = mediaPlayer.getCurrentPosition();
                int currentWordIndex = (int) (currentTime / averageTimePerWord);
                if (currentWordIndex >= totalWords) {
                    currentWordIndex = totalWords - 1;
                }
                if (currentWordIndex != lastHighlightedWordIndex) {
                    highlightWordAtIndex(currentWordIndex);
                    lastHighlightedWordIndex = currentWordIndex;
                }
                syncHandler.postDelayed(this, 100);
            }
        };
        syncHandler.post(syncRunnable);
    }

    private void stopWordSync() {
        syncHandler.removeCallbacks(syncRunnable);
        if (currentPlayingAyePosition != -1 && adapter != null) {
            adapter.notifyItemChanged(currentPlayingAyePosition);
        }
    }

    private void highlightWordAtIndex(int wordIndex) {
        if (recyclerView == null || currentPlayingAyePosition == -1) return;
        AyeAdapter.AyeViewHolder viewHolder = (AyeAdapter.AyeViewHolder) recyclerView.findViewHolderForAdapterPosition(currentPlayingAyePosition);
        if (viewHolder == null) return;
        AyeData item = ayeList.get(currentPlayingAyePosition);
        String fullAyeText = item.getAye();
        SpannableString spannable = new SpannableString(fullAyeText);
        int memorizedWordCount = item.getMemorizedWordCount();
        Matcher matcher = Pattern.compile("\\S+").matcher(fullAyeText);
        int wordCounter = 0;
        while (matcher.find()) {
            int startIndex = matcher.start();
            int endIndex = matcher.end();
            if (hideMemorizedWords) {
                if (wordCounter <= wordIndex) {
                    if (wordCounter == wordIndex || wordCounter < memorizedWordCount) {
                        spannable.setSpan(new ForegroundColorSpan(currentHighlightColor), startIndex, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    }
                } else {
                    if (wordCounter < memorizedWordCount) {
                        spannable.setSpan(new ForegroundColorSpan(Color.TRANSPARENT), startIndex, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    }
                }
            } else {
                if (wordCounter == wordIndex) {
                    spannable.setSpan(new ForegroundColorSpan(currentHighlightColor), startIndex, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
                else if (wordCounter < wordIndex && wordCounter < memorizedWordCount) {
                    spannable.setSpan(new ForegroundColorSpan(currentHighlightColor), startIndex, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
            }
            wordCounter++;
        }
        viewHolder.textViewAye.setText(spannable);
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            NetworkCapabilities cap = cm.getNetworkCapabilities(cm.getActiveNetwork());
            return cap != null && (cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || cap.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR));
        }
        return false;
    }

    private String formatTime(int milliseconds) {
        int minutes = (milliseconds / 1000) / 60;
        int seconds = (milliseconds / 1000) % 60;
        return String.format(Locale.US, "%02d:%02d", minutes, seconds);
    }

    private void animateFilterChange(int sourceRating, int destRating, int destColor) {
        int destIndex = destRating + 1;
        if (destIndex >= 0 && destIndex < filterTextViews.size()) {
            final TextView destTv = filterTextViews.get(destIndex);
            final GradientDrawable originalBackground = createFilterBackgroundDrawable(false); // Get default drawable
            destTv.setBackgroundColor(destColor);
            destTv.animate()
                    .scaleX(1.2f).scaleY(1.2f)
                    .setDuration(250)
                    .withEndAction(() -> destTv.animate().scaleX(1.0f).scaleY(1.0f).setDuration(250)).start();
            new Handler(Looper.getMainLooper()).postDelayed(() -> destTv.setBackground(originalBackground), 1200);
        }

        int sourceIndex = sourceRating + 1;
        if (sourceIndex >= 0 && sourceIndex < filterTextViews.size()) {
            TextView sourceTv = filterTextViews.get(sourceIndex);
            sourceTv.animate()
                    .alpha(0.4f)
                    .setDuration(250)
                    .withEndAction(() -> sourceTv.animate().alpha(1.0f).setDuration(250)).start();
        }
    }
}