package com.example.questlife;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class QuestDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "QuestLife_Game.db";
    private static final int DATABASE_VERSION = 3; // INCREASED VERSION

    public QuestDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE quests (id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, description TEXT, difficulty INTEGER, date LONG, is_completed INTEGER)");

        // UPDATED USER TABLE: Added current_hp and max_hp
        db.execSQL("CREATE TABLE user_stats (id INTEGER PRIMARY KEY, current_xp INTEGER, current_hp INTEGER, max_hp INTEGER)");

        // Default: 0 XP, 100 HP
        db.execSQL("INSERT INTO user_stats (id, current_xp, current_hp, max_hp) VALUES (1, 0, 100, 100)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS quests");
        db.execSQL("DROP TABLE IF EXISTS user_stats");
        onCreate(db);
    }


    public void addQuest(Quest quest) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("title", quest.getTitle());
        v.put("description", quest.getDescription());
        v.put("difficulty", quest.getDifficulty());
        v.put("date", quest.getDueDate());
        v.put("is_completed", 0);
        db.insert("quests", null, v);
    }

    public void updateQuest(Quest quest) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("title", quest.getTitle());
        v.put("difficulty", quest.getDifficulty());
        v.put("date", quest.getDueDate());
        db.update("quests", v, "id = ?", new String[]{String.valueOf(quest.getId())});
    }

    public void deleteQuest(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("quests", "id = ?", new String[]{String.valueOf(id)});
    }

    public List<Quest> getAllActiveQuests() {
        List<Quest> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM quests WHERE is_completed = 0 ORDER BY date ASC", null);
        if (c.moveToFirst()) {
            do {
                Quest q = new Quest();
                q.setId(c.getInt(0));
                q.setTitle(c.getString(1));
                q.setDescription(c.getString(2));
                q.setDifficulty(c.getInt(3));
                q.setDueDate(c.getLong(4));
                list.add(q);
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public List<Quest> getCompletedQuests() {
        List<Quest> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM quests WHERE is_completed = 1 ORDER BY id DESC", null);
        if (c.moveToFirst()) {
            do {
                Quest q = new Quest();
                q.setId(c.getInt(0));
                q.setTitle(c.getString(1));
                q.setDescription(c.getString(2));
                q.setDifficulty(c.getInt(3));
                q.setDueDate(c.getLong(4));
                q.setCompleted(true);
                list.add(q);
            } while (c.moveToNext());
        }
        c.close();
        return list;
    }

    public void markQuestComplete(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("UPDATE quests SET is_completed = 1 WHERE id = " + id);
    }

    public void updateUserXp(int gained) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("UPDATE user_stats SET current_xp = current_xp + " + gained + " WHERE id = 1");
    }

    public int getUserXp() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT current_xp FROM user_stats WHERE id = 1", null);
        int xp = 0;
        if (c.moveToFirst()) xp = c.getInt(0);
        c.close();
        return xp;
    }

    // --- NEW HP METHODS ---
    public int getCurrentHp() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT current_hp FROM user_stats WHERE id = 1", null);
        int hp = 100;
        if (c.moveToFirst()) hp = c.getInt(0);
        c.close();
        return hp;
    }

    public void updateHp(int amount) {
        // amount can be negative (damage) or positive (healing)
        SQLiteDatabase db = this.getWritableDatabase();
        // Ensure HP doesn't go below 0 or above 100
        db.execSQL("UPDATE user_stats SET current_hp = MAX(0, MIN(100, current_hp + " + amount + ")) WHERE id = 1");
    }

    public void resetPlayer() {
        // Penalize player on "Death" (Reset XP to 0, Restore HP to 100)
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("UPDATE user_stats SET current_xp = 0, current_hp = 100 WHERE id = 1");
    }
}