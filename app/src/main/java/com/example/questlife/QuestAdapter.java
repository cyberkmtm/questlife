package com.example.questlife;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class QuestAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ITEM = 1;

    private List<Object> list;
    private OnQuestClickListener listener;
    private boolean isHistoryMode;

    public interface OnQuestClickListener {
        void onQuestCompleted(Quest quest);
        void onQuestEdit(Quest quest);
        void onQuestDelete(Quest quest);
    }

    public QuestAdapter(List<Object> list, OnQuestClickListener listener) {
        this.list = list;
        this.listener = listener;
        this.isHistoryMode = false;
    }

    public QuestAdapter(List<Object> list, boolean isHistoryMode, OnQuestClickListener listener) {
        this.list = list;
        this.listener = listener;
        this.isHistoryMode = isHistoryMode;
    }

    @Override
    public int getItemViewType(int position) {
        if (list.get(position) instanceof String) {
            return TYPE_HEADER;
        }
        return TYPE_ITEM;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_HEADER) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_header, parent, false);
            return new HeaderViewHolder(v);
        } else {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_quest, parent, false);
            return new QuestViewHolder(v);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (getItemViewType(position) == TYPE_HEADER) {
            String headerTitle = (String) list.get(position);
            ((HeaderViewHolder) holder).tvHeader.setText(headerTitle);
        } else {
            Quest q = (Quest) list.get(position);
            QuestViewHolder qHolder = (QuestViewHolder) holder;

            qHolder.title.setText(q.getTitle());
            qHolder.indicator.setBackgroundColor(GameEngine.getDifficultyColor(q.getDifficulty()));

            SimpleDateFormat sdf = new SimpleDateFormat("EEE, MMM d • HH:mm", Locale.getDefault());
            qHolder.date.setText(sdf.format(q.getDueDate()));

            if (isHistoryMode) {
                qHolder.btn.setVisibility(View.GONE);
                qHolder.title.setPaintFlags(qHolder.title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                qHolder.title.setAlpha(0.6f);
            } else {
                qHolder.btn.setVisibility(View.VISIBLE);
                qHolder.title.setPaintFlags(qHolder.title.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                qHolder.title.setAlpha(1.0f);

                qHolder.btn.setOnClickListener(v -> listener.onQuestCompleted(q));
                qHolder.title.setOnClickListener(v -> listener.onQuestEdit(q));
            }

            qHolder.itemView.setOnLongClickListener(v -> {
                listener.onQuestDelete(q);
                return true;
            });
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvHeader;
        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHeader = itemView.findViewById(R.id.tv_header_title);
        }
    }

    static class QuestViewHolder extends RecyclerView.ViewHolder {
        TextView title, date;
        View indicator;
        TextView btn;

        public QuestViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tv_title);
            date = itemView.findViewById(R.id.tv_date);
            indicator = itemView.findViewById(R.id.difficulty_indicator);
            btn = itemView.findViewById(R.id.btn_complete);
        }
    }
}