package com.example.hw3;

import android.annotation.SuppressLint;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
public class SongDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "songs.db";
    private static final String TABLE_NAME = "songs";
    //建立檔案路徑的table
    private static final int DATABASE_VERSION = 3;

    // 建立表格的 SQL 指令
    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_NAME + " (" +
                    "_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "song_name TEXT, " +
                    "artist TEXT, " +
                    "duration TEXT, " +
                    "filePath TEXT)";

    public SongDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME); // 刪除表格
        onCreate(db); // 重新創建數據庫
    }

    public void insertSong(Song song) {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            ContentValues cv = new ContentValues();
            cv.put("song_name", song.getsong_name());
            cv.put("artist", song.getArtist());
            cv.put("duration", song.getDuration());
            cv.put("filePath", song.getFilePath());
            db.insert(TABLE_NAME, null, cv);
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }
    public ArrayList<Song> getAllSongs() {
        ArrayList<Song> songs = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT * FROM songs", null);
            if (cursor.moveToFirst()) {
                do {
                    @SuppressLint("Range") String song_name = cursor.getString(cursor.getColumnIndex("song_name"));
                    @SuppressLint("Range") String artist = cursor.getString(cursor.getColumnIndex("artist"));
                    @SuppressLint("Range") String duration = cursor.getString(cursor.getColumnIndex("duration"));
                    @SuppressLint("Range") String filePath = cursor.getString(cursor.getColumnIndex("filePath"));
                    songs.add(new Song(song_name, artist, duration, filePath));

                    // Log output
                    Log.d("DatabaseHelper", "Loaded song from database - song_name: " + song_name + ", Artist: " + artist +", Duration: " + duration);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close(); // 這裡改動：確保 Cursor 被關閉
            }
            if (db != null) {
                db.close(); // 這裡改動：確保 SQLiteDatabase 被關閉
            }
        }

        Log.d("DatabaseHelper", "Total songs loaded: " + songs.size());
        return songs;
    }

    public void clearDatabase() {
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.delete(TABLE_NAME, null, null);
        } finally {
            if (db != null) {
                db.close();
            }
        }
    }

}