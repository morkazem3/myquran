package com.example.mqoran;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.flask.colorpicker.ColorPickerView;
import com.flask.colorpicker.builder.ColorPickerDialogBuilder;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Nmoror extends AppCompatActivity {

    public static final String PREFS_NAME = "HefzAppPrefs";
    public static final String KEY_GARI_INDEX = "SelectedGariIndex";
    public static final String KEY_FONT_SIZE = "SelectedFontSize";
    public static final String KEY_BACKGROUND_COLOR = "BackgroundColor";
    public static final String KEY_SHOW_TRANSLATION = "ShowTranslation";
    public static final String KEY_HIGHLIGHT_COLOR = "HighlightColor";
    public static final String KEY_HIDE_MEMORIZED = "HideMemorized";

    private databse1 myDbHelper;
    private RecyclerView recyclerView;
    private AyeAdapter adapter;
    private List<AyeData> ayeList = new ArrayList<>();

    private Button playPauseButton;
    private TextView statusTextView;
    private SeekBar audioProgressBar;
    private TextView currentTimeTextView, totalTimeTextView;
    private final Handler seekBarHandler = new Handler(Looper.getMainLooper());
    private Runnable updateSeekBarRunnable;

    private final String[] gariDisplayNames = { "منشاوی", "پرهیزگار", "جبرئیل", "شاطری", "عبدالباسط", "رفاعی", "بصفر", "مطرود", "کریم منصوری", "اخضر", "ترجمه مکارم", "ترجمه فولادوند", "ترجمه انصاریان", "حصری", "معیقلی", "غمادی", "طبلاوی", "طنیجی", "خلف", "آقایی", "صیاف زاده", "منشاوی (مجوّد)", "عبدالباسط (مجوّد)", "حصری (مجوّد)", "حصری (معلّم)", "منشاوی (۱۲۸)", "منشاوی (معلّم)", "سویلح (معلّم)", "ابراهیم احمد", "ترجمه انگلیسی", "آذربایجانی", "سلامه" };
    private final String[] gariFolderNames = { "minshawi", "parhizgar", "mjebril", "shateri", "abdulbasit", "rifai", "basfar", "matroud", "Karim_Mansoori_40kbps", "akhdar", "makarem", "fooladvnd", "ansarian", "Husary_128kbps", "Maher_AlMuaiqly_64kbps", "Ghamadi_40kbps", "Mohammad_al_Tablaway_64kbps", "khalefa_al_tunaiji_64kbps", "khalafi", "aghaei", "sayyafzadeh", "Minshawy_Mujawwad_64kbps", "Abdul_Basit_Mujawwad_128kbps", "Husary_Mujawwad_64kbps", "Husary_Muallim_128kbps", "minshawi_128", "minshawi_teacher", "alswaileh_teacher", "ibrahimahmad", "Sahih_Intnl_Ibrahim_Walk_192kbps", "azerbaijani", "salamah" };

    private int currentGariIndex = 0;
    private float currentFontSize = 22f;
    private int currentBackgroundColor = Color.WHITE;
    private boolean showTranslation = true;
    private int currentHighlightColor;
    private boolean hideMemorizedWords;

    private MediaPlayer mediaPlayer;
    private int currentPlayingAyePosition = -1;
    private final Handler playbackHandler = new Handler(Looper.getMainLooper());
    private int repeatCount = 1;
    private int currentRepeat = 0;
    private int delayBetweenAyahs = 500;

    // <<< جدید: متغیرهای مورد نیاز برای همگام‌سازی کلمه به کلمه
    private final Handler syncHandler = new Handler(Looper.getMainLooper());
    private Runnable syncRunnable;
    private int lastHighlightedWordIndex = -1;


    // =================================================================
    //  کلاس مدل داده (AyeData) - بدون تغییر نسبت به مرحله قبل
    // =================================================================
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

    // =================================================================
    //  کلاس آداپتور (AyeAdapter) - بدون تغییر نسبت به مرحله قبل
    // =================================================================
    public static class AyeAdapter extends RecyclerView.Adapter<AyeAdapter.AyeViewHolder> {
        private List<AyeData> dataList;
        private OnItemInteractionListener listener;
        private Typeface customFont;
        private int playingPosition = -1;
        private float fontSize;
        private boolean showTranslation;
        private int highlightColor;
        private boolean hideMemorized;

        public interface OnItemInteractionListener {
            void onItemClick(AyeData item, int position);
            void onDeleteClick(AyeData item, int position);
            void onRatingChanged(AyeData item, int position, int newRating);
            void onWordCountClick(AyeData item, int position);
        }

        public AyeAdapter(Context context, List<AyeData> dataList, OnItemInteractionListener listener, float initialFontSize, boolean showTranslation, int highlightColor, boolean hideMemorized) {
            this.dataList = dataList; this.listener = listener; this.fontSize = initialFontSize; this.showTranslation = showTranslation;
            this.highlightColor = highlightColor;
            this.hideMemorized = hideMemorized;
            try { this.customFont = Typeface.createFromAsset(context.getAssets(), "me_quran.ttf"); }
            catch (Exception e) { e.printStackTrace(); }
        }

        public void setFontSize(float newSize) { this.fontSize = newSize; }
        public void setShowTranslation(boolean show) { this.showTranslation = show; notifyDataSetChanged(); }
        public void setHighlightColor(int color) { this.highlightColor = color; notifyDataSetChanged(); }
        public void setHideMemorized(boolean hide) { this.hideMemorized = hide; notifyDataSetChanged(); }

        public void setPlayingPosition(int position) {
            int previousPosition = this.playingPosition; this.playingPosition = position;
            if (previousPosition != -1) notifyItemChanged(previousPosition);
            if (position != -1) notifyItemChanged(position);
        }

        @NonNull @Override
        public AyeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.nmoror, parent, false);
            return new AyeViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull AyeViewHolder holder, int position) {
            holder.bind(dataList.get(position), listener, customFont, showTranslation);
            holder.textViewAye.setTextSize(TypedValue.COMPLEX_UNIT_SP, fontSize);
            if (position == playingPosition) {
                holder.itemView.setBackgroundColor(Color.parseColor("#B3E5FC"));
            } else {
                holder.itemView.setBackgroundColor(Color.TRANSPARENT);
            }
        }

        @Override public int getItemCount() { return dataList.size(); }

        public class AyeViewHolder extends RecyclerView.ViewHolder {
            public TextView textViewAye, textViewSuraInfo, textViewTranslation, txhefz;
            public ImageButton buttonDelete;
            public LinearLayout ratingLayout;

            public AyeViewHolder(@NonNull View itemView) {
                super(itemView);
                textViewAye = itemView.findViewById(R.id.textViewAye);
                textViewSuraInfo = itemView.findViewById(R.id.textViewSuraInfo);
                textViewTranslation = itemView.findViewById(R.id.textViewTranslation);
                buttonDelete = itemView.findViewById(R.id.buttonDelete);
                ratingLayout = itemView.findViewById(R.id.ratingLayout);
                txhefz = itemView.findViewById(R.id.txhefz);
            }

            public void bind(final AyeData item, final OnItemInteractionListener listener, Typeface font, boolean showTranslation) {
                String fullAyeText = item.getAye();
                int wordsToHighlight = item.getMemorizedWordCount();

                // این منطق فقط برای زمانی است که آیه در حال پخش نیست
                // منطق اصلی هایلایت زنده در متد highlightWordAtIndex مدیریت می‌شود
                if (wordsToHighlight > 0 && getAdapterPosition() != playingPosition) {
                    SpannableString spannable = new SpannableString(fullAyeText);
                    int colorToApply = hideMemorized ? Color.TRANSPARENT : highlightColor;

                    Matcher matcher = Pattern.compile("\\S+").matcher(fullAyeText);
                    int endIndex = 0;
                    for (int i = 0; i < wordsToHighlight; i++) {
                        if (matcher.find()) {
                            endIndex = matcher.end();
                        } else {
                            break;
                        }
                    }
                    if (endIndex > 0) {
                        spannable.setSpan(new ForegroundColorSpan(colorToApply), 0, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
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
                    ratingLayout.setVisibility(View.GONE);
                    txhefz.setVisibility(View.GONE);
                    textViewSuraInfo.setVisibility(View.GONE);
                } else {
                    ratingLayout.setVisibility(View.VISIBLE);
                    txhefz.setVisibility(View.VISIBLE);
                    textViewSuraInfo.setVisibility(View.VISIBLE);

                    int memorizedCount = item.getMemorizedWordCount();
                    int totalCount = item.getTotalWordCount();
                    String wordCountText = memorizedCount + " از " + totalCount;
                    txhefz.setText(wordCountText);
                    setupRatingStars(item, listener);
                }

                txhefz.setOnClickListener(v -> listener.onWordCountClick(item, getAdapterPosition()));
                itemView.setOnClickListener(v -> listener.onItemClick(item, getAdapterPosition()));
                buttonDelete.setOnClickListener(v -> listener.onDeleteClick(item, getAdapterPosition()));
            }

            private void setupRatingStars(final AyeData item, final OnItemInteractionListener listener) {
                ratingLayout.removeAllViews();
                int currentRating = item.getRating();
                for (int i = 1; i <= 6; i++) {
                    ImageButton star = new ImageButton(itemView.getContext());
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    params.setMargins(4, 0, 4, 0);
                    star.setLayoutParams(params);
                    star.setBackgroundColor(Color.TRANSPARENT);
                    star.setImageResource(i <= currentRating ? android.R.drawable.star_on : android.R.drawable.star_off);
                    final int ratingValue = i;
                    star.setOnClickListener(v -> {
                        int newRating = (ratingValue == item.getRating()) ? 0 : ratingValue;
                        listener.onRatingChanged(item, getAdapterPosition(), newRating);
                    });
                    ratingLayout.addView(star);
                }
            }
        }
    }


    // =================================================================
    //  متد onCreate - بدون تغییر نسبت به مرحله قبل
    // =================================================================
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        currentGariIndex = prefs.getInt(KEY_GARI_INDEX, 0);
        currentFontSize = prefs.getFloat(KEY_FONT_SIZE, 22f);
        currentBackgroundColor = prefs.getInt(KEY_BACKGROUND_COLOR, Color.WHITE);
        showTranslation = prefs.getBoolean(KEY_SHOW_TRANSLATION, true);
        currentHighlightColor = prefs.getInt(KEY_HIGHLIGHT_COLOR, Color.parseColor("#007BFF"));
        hideMemorizedWords = prefs.getBoolean(KEY_HIDE_MEMORIZED, false);

        // ... (بخش ساخت UI بدون تغییر)
        LinearLayout rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout topControlsLayout = new LinearLayout(this);
        topControlsLayout.setOrientation(LinearLayout.HORIZONTAL);
        topControlsLayout.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        topControlsLayout.setGravity(Gravity.CENTER_VERTICAL);
        topControlsLayout.setPadding(2, 4, 2, 4);
        Button btnSettings = new Button(this);
        btnSettings.setText("تنظیمات ⚙️");
        btnSettings.setOnClickListener(v -> openSettingsDialog());
        playPauseButton = new Button(this);
        playPauseButton.setText("شروع پخش ▶️");
        playPauseButton.setOnClickListener(v -> {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                stopAudio();
            } else {
                if (!ayeList.isEmpty()) startPlayback(0);
            }
        });
        statusTextView = new TextView(this);
        statusTextView.setText("آماده");
        statusTextView.setGravity(Gravity.CENTER);
        statusTextView.setTextColor(Color.BLACK);
        Spinner surahSpinner = new Spinner(this, Spinner.MODE_DROPDOWN);
        String[] surahOptions = { "کل قرآن", "۱. الفاتحة", "۲. البقرة", "۳. آل عمران", "۴. النساء", "۵. المائدة", "۶. الأنعام", "۷. الأعراف", "۸. الأنفال", "۹. التوبة", "۱۰. يونس", "۱۱. هود", "۱۲. يوسف", "۱۳. الرعد", "۱۴. ابراهيم", "۱۵. الحجر", "۱۶. النحل", "۱۷. الإسراء", "۱۸. الكهف", "۱۹. مريم", "۲۰. طه", "۲۱. الأنبياء", "۲۲. الحج", "۲۳. المؤمنون", "۲۴. النور", "۲۵. الفرقان", "۲۶. الشعراء", "۲۷. النمل", "۲۸. القصص", "۲۹. العنكبوت", "۳۰. الروم", "۳۱. لقمان", "۳۲. السجدة", "۳۳. الأحزاب", "۳۴. سبإ", "۳۵. فاطر", "۳۶. يس", "۳۷. الصافات", "۳۸. ص", "۳۹. الزمر", "۴۰. غافر", "۴۱. فصلت", "۴۲. الشورى", "۴۳. الزخرف", "۴۴. الدخان", "۴۵. الجاثية", "۴۶. الأحقاف", "۴۷. محمد", "۴۸. الفتح", "۴۹. الحجرات", "۵۰. ق", "۵۱. الذاريات", "۵۲. الطور", "۵۳. النجم", "۵۴. القمر", "۵۵. الرحمن", "۵۶. الواقعة", "۵۷. الحديد", "۵۸. المجادلة", "۵۹. الحشر", "۶۰. الممتحنة", "۶۱. الصف", "۶۲. الجمعة", "۶۳. المنافقون", "۶۴. التغابن", "۶۵. الطلاق", "۶۶. التحريم", "۶۷. الملك", "۶۸. القلم", "۶۹. الحاقة", "۷۰. المعارج", "۷۱. نوح", "۷۲. الجن", "۷۳. المزمل", "۷۴. المدثر", "۷۵. القيامة", "۷۶. الانسان", "۷۷. المرسلات", "۷۸. النبإ", "۷۹. النازعات", "۸۰. عبس", "۸۱. التكوير", "۸۲. الإنفطار", "۸۳. المطففين", "۸۴. الإنشقاق", "۸۵. البروج", "۸۶. الطارق", "۸۷. الأعلى", "۸۸. الغاشية", "۸۹. الفجر", "۹۰. البلد", "۹۱. الشمس", "۹۲. الليل", "۹۳. الضحى", "۹۴. الشرح", "۹۵. التين", "۹۶. العلق", "۹۷. القدر", "۹۸. البينة", "۹۹. الزلزلة", "۱۰۰. العاديات", "۱۰۱. القارعة", "۱۰۲. التكاثر", "۱۰۳. العصر", "۱۰۴. الهمزة", "۱۰۵. الفيل", "۱۰۶. قريش", "۱۰۷. الماعون", "۱۰۸. الكوثر", "۱۰۹. الكافرون", "۱۱۰. النصر", "۱۱۱. المسد", "۱۱۲. الإخلاص", "۱۱۳. الفلق", "۱۱۴. الناس", "⭐ ۱ ستاره", "⭐ ۲ ستاره", "⭐ ۳ ستاره", "⭐ ۴ ستاره", "⭐ ۵ ستاره", "⭐ ۶ ستاره" };
        ArrayAdapter<String> surahAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, surahOptions);
        surahAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        surahSpinner.setAdapter(surahAdapter);
        LinearLayout.LayoutParams settingsParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.5f);
        LinearLayout.LayoutParams spinnerParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 2.6f);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.3f);
        LinearLayout.LayoutParams playPauseParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f);
        btnSettings.setLayoutParams(settingsParams); surahSpinner.setLayoutParams(spinnerParams);
        statusTextView.setLayoutParams(statusParams); playPauseButton.setLayoutParams(playPauseParams);
        topControlsLayout.addView(btnSettings); topControlsLayout.addView(surahSpinner);
        topControlsLayout.addView(statusTextView); topControlsLayout.addView(playPauseButton);
        recyclerView = new RecyclerView(this);
        recyclerView.setBackgroundColor(currentBackgroundColor);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.addView(topControlsLayout);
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

        surahSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                List<AyeData> newData;
                if (position <= 114) newData = fetchDataForSurah(position);
                else newData = fetchDataByRating(position - 114);
                refreshList(newData);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        myDbHelper = new databse1(this);
        try { myDbHelper.database(); } catch (Exception e) { e.printStackTrace(); }

        adapter = new AyeAdapter(this, ayeList, new AyeAdapter.OnItemInteractionListener() {
            @Override public void onItemClick(AyeData item, int position) {
                if (position == currentPlayingAyePosition && mediaPlayer != null && mediaPlayer.isPlaying()) stopAudio();
                else startPlayback(position);
            }
            @Override public void onDeleteClick(AyeData item, int position) { }
            @Override public void onRatingChanged(AyeData item, int position, int newRating) {
                updateAyeRating(item.getId(), newRating);
                item.setRating(newRating);
                adapter.notifyItemChanged(position);
                Toast.makeText(Nmoror.this, "امتیاز ثبت شد", Toast.LENGTH_SHORT).show();
            }
            @Override public void onWordCountClick(AyeData item, int position) {
                showWordCountDialog(item, position);
            }
        }, currentFontSize, showTranslation, currentHighlightColor, hideMemorizedWords);
        recyclerView.setAdapter(adapter);
        surahSpinner.setSelection(0);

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

    // =================================================================
    //  بخش دیتابیس - بدون تغییر نسبت به مرحله قبل
    // =================================================================
    public void updateAyeRating(int ayeId, int rating) {
        try {
            myDbHelper.open();
            ContentValues values = new ContentValues(); values.put("g1", rating);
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
    private List<AyeData> fetchDataForSurah(int surahNumber) {
        List<AyeData> results = new ArrayList<>();
        String query; String[] selectionArgs = null;
        String selectColumns = "id2, sname, aye, shaye, shso2, teay, COALESCE(g1, 0) as rating, tarj, COALESCE(g2, 0) as wordCount, COALESCE(teka, 0) as totalWords";
        String baseQuery = "SELECT " + selectColumns + " FROM users2";
        if (surahNumber == 0) {
            query = baseQuery + " ORDER BY id2 ASC";
        } else {
            query = baseQuery + " WHERE shso2 = ? ORDER BY id2 ASC";
            selectionArgs = new String[]{String.valueOf(surahNumber)};
        }
        Cursor cursor = null;
        try {
            myDbHelper.open();
            cursor = myDbHelper.mydb.rawQuery(query, selectionArgs);
            if (cursor.moveToFirst()) {
                do {
                    results.add(new AyeData(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getInt(3), cursor.getInt(4), cursor.getInt(5), cursor.getInt(6), cursor.getString(7), cursor.getInt(8), cursor.getInt(9)));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) { e.printStackTrace(); } finally { if (cursor != null) cursor.close(); myDbHelper.close(); }
        if (surahNumber >= 1 && surahNumber != 9 && !results.isEmpty()) {
            AyeData bismillahData = new AyeData(0, results.get(0).getSname(), "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", 0, surahNumber, 0, 0, "به نام خداوند بخشنده مهربان", 0, 0);
            results.add(0, bismillahData);
        }
        return results;
    }
    private List<AyeData> fetchDataByRating(int rating) {
        List<AyeData> results = new ArrayList<>();
        String selectColumns = "id2, sname, aye, shaye, shso2, teay, g1 as rating, tarj, COALESCE(g2, 0) as wordCount, COALESCE(teka, 0) as totalWords";
        String query = "SELECT " + selectColumns + " FROM users2 WHERE g1 = ? ORDER BY id2 ASC";
        String[] selectionArgs = new String[]{String.valueOf(rating)};
        Cursor cursor = null;
        try {
            myDbHelper.open();
            cursor = myDbHelper.mydb.rawQuery(query, selectionArgs);
            if (cursor.moveToFirst()) {
                do {
                    results.add(new AyeData(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getInt(3), cursor.getInt(4), cursor.getInt(5), cursor.getInt(6), cursor.getString(7), cursor.getInt(8), cursor.getInt(9)));
                } while (cursor.moveToNext());
            }
        } catch (Exception e) { e.printStackTrace(); } finally { if (cursor != null) cursor.close(); myDbHelper.close(); }
        return results;
    }


    // =================================================================
    //  منطق پخش صوت و همگام‌سازی - تغییر یافته
    // =================================================================
    public void playAudio(String url, MediaPlayer.OnCompletionListener completionListener) {
        if (mediaPlayer != null) { mediaPlayer.release(); mediaPlayer = null; }
        mediaPlayer = new MediaPlayer();
        mediaPlayer.setAudioAttributes(new AudioAttributes.Builder().setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).setUsage(AudioAttributes.USAGE_MEDIA).build());
        try {
            mediaPlayer.setDataSource(url);
            mediaPlayer.setOnPreparedListener(mp -> {
                mp.start();

                // <<< تغییر: شروع فرآیند همگام‌سازی کلمه به کلمه پس از آماده شدن صوت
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
        // <<< تغییر: متوقف کردن همگام‌سازی کلمات
        stopWordSync();

        playbackHandler.removeCallbacksAndMessages(null); seekBarHandler.removeCallbacks(updateSeekBarRunnable);
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) mediaPlayer.stop();
            mediaPlayer.release(); mediaPlayer = null;
        }
        if(adapter != null) adapter.setPlayingPosition(-1);
        currentPlayingAyePosition = -1; currentRepeat = 0;
        if (playPauseButton != null) playPauseButton.setText(" پخش ▶️");
        if (statusTextView != null && ayeList != null) updateAyeCountStatus();
        if (audioProgressBar != null) audioProgressBar.setProgress(0);
        if (currentTimeTextView != null) currentTimeTextView.setText("00:00");
        if (totalTimeTextView != null) totalTimeTextView.setText("00:00");
    }

    // متدهای playCurrentAye, startPlayback, onStop بدون تغییر
    private void startPlayback(int startPosition) {
        stopAudio();
        currentPlayingAyePosition = startPosition;
        currentRepeat = 0;
        if (playPauseButton != null) playPauseButton.setText("توقف ⏹️");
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
        updatePlaybackStatusText(item);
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
    @Override
    protected void onStop() { super.onStop(); stopAudio(); }


    // =================================================================
    // <<< جدید: منطق همگام‌سازی کلمه به کلمه
    // =================================================================
    private void startWordSync(int totalDuration) {
        if (currentPlayingAyePosition == -1 || ayeList.isEmpty()) return;

        AyeData currentAye = ayeList.get(currentPlayingAyePosition);
        // استفاده از teka (totalWordCount) برای محاسبه زمان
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
                syncHandler.postDelayed(this, 100); // بررسی هر 100 میلی‌ثانیه
            }
        };
        syncHandler.post(syncRunnable);
    }

    private void stopWordSync() {
        syncHandler.removeCallbacks(syncRunnable);
        if (currentPlayingAyePosition != -1 && adapter != null) {
            // باعث می‌شود آیتم به حالت هایلایت معمولی (غیر زنده) برگردد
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
                // کلماتی که تلاوت شده‌اند یا در حال تلاوت هستند، همیشه قابل مشاهده‌اند
                if (wordCounter <= wordIndex) {
                    // هایلایت کردن کلمه در حال پخش و کلمات حفظ شده قبلی
                    if (wordCounter == wordIndex || wordCounter < memorizedWordCount) {
                        spannable.setSpan(new ForegroundColorSpan(currentHighlightColor), startIndex, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    }
                } else { // کلماتی که هنوز تلاوت نشده‌اند
                    // اگر کلمه آینده جزو کلمات حفظ شده است، آن را شفاف (مخفی) کن
                    if (wordCounter < memorizedWordCount) {
                        spannable.setSpan(new ForegroundColorSpan(Color.TRANSPARENT), startIndex, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                    }
                }
            } else { // اگر گزینه "مخفی کردن" غیرفعال باشد
                // هایلایت کلمه در حال پخش
                if (wordCounter == wordIndex) {
                    spannable.setSpan(new ForegroundColorSpan(currentHighlightColor), startIndex, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
                // هایلایت نگه داشتن کلمات حفظ شده قبلی
                else if (wordCounter < wordIndex && wordCounter < memorizedWordCount) {
                    spannable.setSpan(new ForegroundColorSpan(currentHighlightColor), startIndex, endIndex, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
            }
            wordCounter++;
        }
        viewHolder.textViewAye.setText(spannable);
    }


    // =================================================================
    //  دیالوگ‌ها و تنظیمات - بدون تغییر نسبت به مرحله قبل
    // =================================================================
    private void openSettingsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("تنظیمات");
        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(50, 50, 50, 50);
        Button gariButton = new Button(this); gariButton.setText("قاری: " + gariDisplayNames[currentGariIndex]); gariButton.setOnClickListener(v -> showGariSelectionDialog(gariButton));
        Button repeatButton = new Button(this); repeatButton.setText("تعداد تکرار: " + repeatCount + " بار"); repeatButton.setOnClickListener(v -> showRepeatSelectionDialog(repeatButton));
        Button delayButton = new Button(this); delayButton.setText("تأخیر: " + (delayBetweenAyahs / 1000.0) + " ثانیه"); delayButton.setOnClickListener(v -> showDelaySelectionDialog(delayButton));
        Button fontButton = new Button(this); fontButton.setText("اندازه فونت: " + (int)currentFontSize); fontButton.setOnClickListener(v -> showFontSizeSelectionDialog(fontButton));
        Button bgColorButton = new Button(this); bgColorButton.setText("تغییر رنگ پس‌زمینه"); bgColorButton.setOnClickListener(v -> showColorPickerDialog());
        Button highlightColorButton = new Button(this);
        highlightColorButton.setText("تغییر رنگ کلمات حفظ شده");
        highlightColorButton.setOnClickListener(v -> showHighlightColorPickerDialog());
        SwitchCompat hideWordsSwitch = new SwitchCompat(this);
        hideWordsSwitch.setText("مخفی کردن کلمات حفظ شده");
        hideWordsSwitch.setChecked(hideMemorizedWords);
        hideWordsSwitch.setTextSize(16f);
        hideWordsSwitch.setPadding(8, 24, 8, 24);
        hideWordsSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            hideMemorizedWords = isChecked;
            SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
            editor.putBoolean(KEY_HIDE_MEMORIZED, hideMemorizedWords);
            editor.apply();
            if (adapter != null) {
                adapter.setHideMemorized(hideMemorizedWords);
            }
        });
        SwitchCompat translationSwitch = new SwitchCompat(this);
        translationSwitch.setText("نمایش ترجمه"); translationSwitch.setChecked(showTranslation);
        translationSwitch.setTextSize(16f); translationSwitch.setPadding(8, 24, 8, 24);
        translationSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            showTranslation = isChecked;
            SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
            editor.putBoolean(KEY_SHOW_TRANSLATION, showTranslation); editor.apply();
            if (adapter != null) adapter.setShowTranslation(showTranslation);
        });
        dialogLayout.addView(gariButton); dialogLayout.addView(repeatButton); dialogLayout.addView(delayButton);
        dialogLayout.addView(fontButton); dialogLayout.addView(bgColorButton);
        dialogLayout.addView(highlightColorButton);
        dialogLayout.addView(translationSwitch);
        dialogLayout.addView(hideWordsSwitch);
        builder.setView(dialogLayout);
        builder.setPositiveButton("بستن", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }
    private void showHighlightColorPickerDialog() {
        ColorPickerDialogBuilder.with(this).setTitle("انتخاب رنگ هایلایت").initialColor(currentHighlightColor)
                .wheelType(ColorPickerView.WHEEL_TYPE.FLOWER).density(12)
                .setPositiveButton("انتخاب", (dialog, selectedColor, allColors) -> {
                    currentHighlightColor = selectedColor;
                    if (adapter != null) adapter.setHighlightColor(currentHighlightColor);
                    SharedPreferences.Editor editor = getSharedPreferences(PREFS_NAME, MODE_PRIVATE).edit();
                    editor.putInt(KEY_HIGHLIGHT_COLOR, currentHighlightColor); editor.apply();
                }).setNegativeButton("لغو", (dialog, which) -> {}).build().show();
    }
    private void showWordCountDialog(final AyeData item, final int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("تغییر تعداد کلمات حفظ شده");
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(50, 50, 50, 50);
        Button minusButton = new Button(this); minusButton.setText("-"); minusButton.setTextSize(20f);
        TextView countTextView = new TextView(this);
        countTextView.setText(String.valueOf(item.getMemorizedWordCount()));
        countTextView.setTextSize(22f); countTextView.setPadding(40, 0, 40, 0);
        Button plusButton = new Button(this); plusButton.setText("+"); plusButton.setTextSize(20f);
        layout.addView(minusButton); layout.addView(countTextView); layout.addView(plusButton);
        builder.setView(layout);
        final int[] tempCount = {item.getMemorizedWordCount()};
        final int maxValue = item.getTotalWordCount();
        plusButton.setOnClickListener(v -> {
            if (tempCount[0] < maxValue) {
                tempCount[0]++;
                countTextView.setText(String.valueOf(tempCount[0]));
            }
        });
        minusButton.setOnClickListener(v -> {
            if (tempCount[0] > 0) {
                tempCount[0]--;
                countTextView.setText(String.valueOf(tempCount[0]));
            }
        });
        builder.setPositiveButton("ذخیره", (dialog, which) -> {
            int newWordCount = tempCount[0];
            updateWordCount(item.getId(), newWordCount);
            item.setMemorizedWordCount(newWordCount);
            adapter.notifyItemChanged(position);
            Toast.makeText(this, "تغییرات ذخیره شد", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("لغو", (dialog, which) -> dialog.dismiss());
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
    private void refreshList(List<AyeData> newData) {
        stopAudio();
        ayeList.clear();
        if (newData != null && !newData.isEmpty()) {
            ayeList.addAll(newData);
        }
        adapter.notifyDataSetChanged();
        updateAyeCountStatus();
    }
    private void updateAyeCountStatus() {
        if (statusTextView != null) {
            int displayCount = ayeList.size();
            if (!ayeList.isEmpty() && ayeList.get(0).getShaye() == 0) {
                displayCount--;
            }
            statusTextView.setText("تعداد آیات: " + displayCount);
        }
    }
    private void updatePlaybackStatusText(AyeData item) {
        if (statusTextView != null) {
            boolean hasBismillah = !ayeList.isEmpty() && ayeList.get(0).getShaye() == 0;
            int totalAyehCount = hasBismillah ? ayeList.size() - 1 : ayeList.size();
            int currentAyehNumber;
            if (item.getShaye() == 0) {
                currentAyehNumber = 0;
            } else {
                currentAyehNumber = hasBismillah ? currentPlayingAyePosition : currentPlayingAyePosition + 1;
            }
            statusTextView.setText("پخش: " + currentAyehNumber + "/" + totalAyehCount);
        }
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
}