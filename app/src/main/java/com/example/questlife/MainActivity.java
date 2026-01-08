package com.example.questlife;

import android.Manifest;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private QuestDatabaseHelper dbHelper;
    private TextView tvLevelNumber, tvClassTitle, tvTotalXp, tvStreak;
    private ProgressBar pbXp, pbHp;
    private Calendar calendar;

    private int currentLevel = 1; // Track level to detect changes

    private void showAboutDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_about_app);

        // Transparent background for rounded corners
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        Button btnClose = dialog.findViewById(R.id.btn_close_about);
        btnClose.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        dbHelper = new QuestDatabaseHelper(this);

        // Initialize Views
        recyclerView = findViewById(R.id.recycler_quests);
        tvLevelNumber = findViewById(R.id.tv_level_number);
        tvClassTitle = findViewById(R.id.tv_class_title);
        tvTotalXp = findViewById(R.id.tv_total_xp);
        tvStreak = findViewById(R.id.tv_streak);
        pbXp = findViewById(R.id.pb_xp);
        pbHp = findViewById(R.id.pb_hp);

        ImageButton btnInfo = findViewById(R.id.btn_info);


        android.view.View fab = findViewById(R.id.fab_add);
        ImageButton btnHistory = findViewById(R.id.btn_history);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        //EXECUTE GAME LOGIC
        checkStreak();
        checkHealthPenalty();
        updateStatsUI();
        loadQuests();

        btnInfo.setOnClickListener(v -> showAboutDialog());
        fab.setOnClickListener(v -> showQuestDialog(null));
        btnHistory.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, HistoryActivity.class)));
    }

    // 1. STREAK LOGIC
    private void checkStreak() {
        SharedPreferences prefs = getSharedPreferences("QuestLifePrefs", MODE_PRIVATE);
        long lastLogin = prefs.getLong("last_login", 0);
        int streak = prefs.getInt("streak", 0);

        Calendar now = Calendar.getInstance();
        cleanTime(now); // Set to 00:00:00

        Calendar lastDate = Calendar.getInstance();
        lastDate.setTimeInMillis(lastLogin);
        cleanTime(lastDate);

        long diffInMillis = now.getTimeInMillis() - lastDate.getTimeInMillis();
        long daysDiff = diffInMillis / (24 * 60 * 60 * 1000);

        if (daysDiff == 1) {
            streak++; // Consecutive day
        } else if (daysDiff > 1) {
            streak = 1; // Reset if missed a day (or first run)
        } else if (streak == 0) {
            streak = 1; // First run ever
        }

        // Save new data
        prefs.edit()
                .putLong("last_login", System.currentTimeMillis())
                .putInt("streak", streak)
                .apply();

        tvStreak.setText(streak + " DAYS");
    }

    // 2. BOSS BATTLE / HEALTH PENALTY
    private void checkHealthPenalty() {
        List<Quest> quests = dbHelper.getAllActiveQuests();
        long now = System.currentTimeMillis();
        int damage = 0;

        for (Quest q : quests) {
            if (q.getDueDate() < now) {
                damage += 10; // 10 HP damage per overdue task
            }
        }

        if (damage > 0) {
            dbHelper.updateHp(-damage);
            int currentHp = dbHelper.getCurrentHp();

            if (currentHp == 0) {
                // PLAYER DIED
                dbHelper.resetPlayer(); // Reset XP/HP
                showCustomToast("CRITICAL FAILURE! SYSTEM RESET.");
            } else {
                showCustomToast("WARNING: OVERDUE TASKS! -" + damage + " HP");
            }
        }
    }

    private void updateStatsUI() {
        int xp = dbHelper.getUserXp();
        int hp = dbHelper.getCurrentHp();
        int newLevel = GameEngine.getLevel(xp);

        // CHECK LEVEL UP
        if (newLevel > currentLevel) {
            showLevelUpDialog(newLevel);
        }
        currentLevel = newLevel; // Sync

        tvLevelNumber.setText(String.valueOf(newLevel));
        pbXp.setProgress(GameEngine.getProgressInLevel(xp));

        // Update HP UI
        pbHp.setProgress(hp);

        tvTotalXp.setText("STRENGTH: " + xp + " XP");

        // Titles
        if (newLevel < 3) tvClassTitle.setText("NOVICE HACKER");
        else if (newLevel < 6) tvClassTitle.setText("CODE RUNNER");
        else if (newLevel < 10) tvClassTitle.setText("CYBER PALADIN");
        else if (newLevel < 20) tvClassTitle.setText("NETRUNNER ELITE");
        else tvClassTitle.setText("SYSTEM OVERLORD");
    }

    // 3. ANIMATED LEVEL UP DIALOG
    private void showLevelUpDialog(int newLevel) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_level_up);
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        TextView tvRank = dialog.findViewById(R.id.tv_new_rank);
        Button btnContinue = dialog.findViewById(R.id.btn_continue);

        tvRank.setText(tvClassTitle.getText().toString()); // Set new rank name

        btnContinue.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    //HELPER METHODS (Toast, Quest Logic, etc)

    private void loadQuests() {
        List<Quest> rawQuests = dbHelper.getAllActiveQuests();
        List<Object> sectionedList = groupQuestsByDate(rawQuests);

        QuestAdapter adapter = new QuestAdapter(sectionedList, new QuestAdapter.OnQuestClickListener() {
            @Override
            public void onQuestCompleted(Quest quest) {
                int xp = GameEngine.calculateXP(quest.getDifficulty());
                dbHelper.updateUserXp(xp);
                // Also heal 5 HP on complete
                dbHelper.updateHp(5);
                dbHelper.markQuestComplete(quest.getId());

                showCustomToast("MISSION COMPLETE! +" + xp + " XP");
                updateStatsUI();
                loadQuests();
            }

            @Override
            public void onQuestEdit(Quest quest) { showQuestDialog(quest); }

            @Override
            public void onQuestDelete(Quest quest) { showDeleteConfirmation(quest); }
        });
        recyclerView.setAdapter(adapter);
    }

    private void showCustomToast(String message) {
        android.view.LayoutInflater inflater = getLayoutInflater();
        android.view.View layout = inflater.inflate(R.layout.layout_custom_toast, null);
        TextView text = layout.findViewById(R.id.tv_toast_message);
        text.setText(message);
        Toast toast = new Toast(getApplicationContext());
        toast.setDuration(Toast.LENGTH_SHORT);
        toast.setView(layout);
        toast.show();
    }

    // (Include showQuestDialog, showDeleteConfirmation, setAlarm, cleanTime, groupQuestsByDate from previous codes)
    // NOTE: Keep 'cleanTime' method as it is used by checkStreak
    private void cleanTime(Calendar c) {
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
    }

    // (Paste other helper methods groupQuestsByDate, addSection, showDeleteConfirmation, showQuestDialog, setAlarm here to complete the file

    private List<Object> groupQuestsByDate(List<Quest> quests) {
        List<Object> groupedList = new ArrayList<>();
        List<Quest> today = new ArrayList<>();
        List<Quest> tomorrow = new ArrayList<>();
        List<Quest> thisWeek = new ArrayList<>();
        List<Quest> thisMonth = new ArrayList<>();
        List<Quest> future = new ArrayList<>();
        List<Quest> overdue = new ArrayList<>();

        Calendar now = Calendar.getInstance();
        cleanTime(now);
        Calendar tmrw = (Calendar) now.clone(); tmrw.add(Calendar.DAY_OF_YEAR, 1);
        Calendar weekEnd = (Calendar) now.clone(); weekEnd.add(Calendar.DATE, 7);
        Calendar monthEnd = (Calendar) now.clone(); monthEnd.add(Calendar.MONTH, 1);

        for (Quest q : quests) {
            Calendar qDate = Calendar.getInstance();
            qDate.setTimeInMillis(q.getDueDate());
            cleanTime(qDate);
            if (qDate.before(now)) overdue.add(q);
            else if (qDate.equals(now)) today.add(q);
            else if (qDate.equals(tmrw)) tomorrow.add(q);
            else if (qDate.after(tmrw) && qDate.before(weekEnd)) thisWeek.add(q);
            else if (qDate.after(weekEnd) && qDate.before(monthEnd)) thisMonth.add(q);
            else future.add(q);
        }
        addSection(groupedList, "CRITICAL (OVERDUE)", overdue);
        addSection(groupedList, "ACTIVE MISSIONS: TODAY", today);
        addSection(groupedList, "INCOMING: TOMORROW", tomorrow);
        addSection(groupedList, "LOG: THIS WEEK", thisWeek);
        addSection(groupedList, "LOG: THIS MONTH", thisMonth);
        addSection(groupedList, "FUTURE OBJECTIVES", future);
        return groupedList;
    }
    private void addSection(List<Object> target, String title, List<Quest> items) {
        if (!items.isEmpty()) { target.add(title); target.addAll(items); }
    }

    private void showDeleteConfirmation(Quest quest) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_delete_confirm);
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        TextView tvMsg = dialog.findViewById(R.id.tv_delete_msg);
        tvMsg.setText("Permanently erase directive: '" + quest.getTitle() + "'?");
        Button btnCancel = dialog.findViewById(R.id.btn_cancel_delete);
        Button btnConfirm = dialog.findViewById(R.id.btn_confirm_delete);
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnConfirm.setOnClickListener(v -> {
            dbHelper.deleteQuest(quest.getId());
            loadQuests();
            showCustomToast("MISSION DATA ERASED");
            dialog.dismiss();
        });
        dialog.show();
    }

    private void showQuestDialog(Quest existingQuest) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_quest);
        if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        calendar = Calendar.getInstance();
        TextView tvHeader = dialog.findViewById(R.id.tv_dialog_header);
        EditText etTitle = dialog.findViewById(R.id.et_quest_title);
        TextView tvSelectedTime = dialog.findViewById(R.id.tv_selected_time);
        ImageButton btnDate = dialog.findViewById(R.id.btn_pick_date);
        ImageButton btnTime = dialog.findViewById(R.id.btn_pick_time);
        RadioGroup rg = dialog.findViewById(R.id.radio_group_difficulty);
        Button btnSave = dialog.findViewById(R.id.btn_save_quest);
        if (existingQuest != null) {
            tvHeader.setText("UPDATE PROTOCOL");
            etTitle.setText(existingQuest.getTitle());
            calendar.setTimeInMillis(existingQuest.getDueDate());
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            tvSelectedTime.setText(sdf.format(calendar.getTime()));
            btnSave.setText("UPDATE MISSION");
            if (existingQuest.getDifficulty() == 2) rg.check(R.id.rb_medium);
            else if (existingQuest.getDifficulty() == 3) rg.check(R.id.rb_hard);
        }
        btnDate.setOnClickListener(v -> {
            new DatePickerDialog(this, (view, y, m, d) -> {
                calendar.set(Calendar.YEAR, y);
                calendar.set(Calendar.MONTH, m);
                calendar.set(Calendar.DAY_OF_MONTH, d);
                tvSelectedTime.setText("Date Synced");
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });
        btnTime.setOnClickListener(v -> {
            new TimePickerDialog(this, (view, h, min) -> {
                calendar.set(Calendar.HOUR_OF_DAY, h);
                calendar.set(Calendar.MINUTE, min);
                calendar.set(Calendar.SECOND, 0);
                tvSelectedTime.setText("Synced: " + String.format("%02d:%02d", h, min));
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();
        });
        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString();
            if (title.isEmpty()) { etTitle.setError("Directive Required"); return; }
            int diff = 1;
            int selected = rg.getCheckedRadioButtonId();
            if (selected == R.id.rb_medium) diff = 2;
            else if (selected == R.id.rb_hard) diff = 3;
            long timestamp = calendar.getTimeInMillis();
            if (existingQuest == null) {
                dbHelper.addQuest(new Quest(title, "", diff, timestamp));
            } else {
                existingQuest.setTitle(title);
                existingQuest.setDifficulty(diff);
                existingQuest.setDueDate(timestamp);
                dbHelper.updateQuest(existingQuest);
            }
            setAlarm(title, timestamp);
            loadQuests();
            dialog.dismiss();
        });
        dialog.show();
    }

    private void setAlarm(String title, long timeInMillis) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("title", title);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, (int) System.currentTimeMillis(), intent, flags);
        if (alarmManager != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent);
            else alarmManager.setExact(AlarmManager.RTC_WAKEUP, timeInMillis, pendingIntent);
        }
    }
}