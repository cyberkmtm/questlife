package com.example.questlife;

import android.app.Dialog;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private QuestDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        dbHelper = new QuestDatabaseHelper(this);
        recyclerView = findViewById(R.id.recycler_history);
        ImageButton btnBack = findViewById(R.id.btn_back);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadHistory();

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadHistory() {
        // 1. Get completed quests
        List<Quest> historyQuests = dbHelper.getCompletedQuests();

        // 2. Convert to List<Object> for the Adapter
        List<Object> historyObjects = new ArrayList<>(historyQuests);

        // 3. Setup Adapter in "History Mode"
        QuestAdapter adapter = new QuestAdapter(historyObjects, true, new QuestAdapter.OnQuestClickListener() {
            @Override
            public void onQuestCompleted(Quest quest) {
                // Do nothing (Already complete)
            }

            @Override
            public void onQuestEdit(Quest quest) {
                // Do nothing (History is usually read-only)
            }

            @Override
            public void onQuestDelete(Quest quest) {
                // Trigger the Cyberpunk Delete Dialog
                showDeleteConfirmation(quest);
            }
        });

        recyclerView.setAdapter(adapter);
    }

    // CUSTOM CYBERPUNK DELETE DIALOG
    private void showDeleteConfirmation(Quest quest) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_delete_confirm);

        // Make background transparent so rounded corners work
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        // Bind Views
        TextView tvMsg = dialog.findViewById(R.id.tv_delete_msg);
        Button btnCancel = dialog.findViewById(R.id.btn_cancel_delete);
        Button btnConfirm = dialog.findViewById(R.id.btn_confirm_delete);

        // Set Message
        tvMsg.setText("Permanently erase archive: '" + quest.getTitle() + "'?");

        // Button Logic
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            dbHelper.deleteQuest(quest.getId());
            loadHistory(); // Refresh the list
            dialog.dismiss();
        });

        dialog.show();
    }
}