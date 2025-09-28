package com.example.hw3;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;


import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.hw3.R;

import java.util.ArrayList;

public class ScanActivity extends AppCompatActivity {

    private Button viewScanResultsButton, scanButton;
    private AllSongsFragment allSongsFragment;
    private ViewPagerAdapter viewPagerAdapter;
    private SongDatabaseHelper songDatabaseHelper;
    private ArrayList<Song> songs = new ArrayList<>();
    private Intent action;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d("ScanActivity", "onCreate");
        setContentView(R.layout.scanmusic);

        viewScanResultsButton = findViewById(R.id.view_scan_results);
        scanButton = findViewById(R.id.scan_button);

        songDatabaseHelper = new SongDatabaseHelper(this);


        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                PackageManager.PERMISSION_GRANTED);


        viewScanResultsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
                Intent intent = new Intent(ScanActivity.this, MyMusic.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
            }
        });
        scanButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                scanMusic();
                setResult(RESULT_OK);
            }
        });

    }

    private void scanMusic() {
        songs.clear();
        songDatabaseHelper.clearDatabase();

        Uri musicUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
        String[] projection = {
                MediaStore.Audio.Media.DATA,
                MediaStore.Audio.Media.DISPLAY_NAME,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.DURATION
        };
        Cursor cursor = getContentResolver().query(musicUri, projection, null, null, null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                @SuppressLint("Range") String song_name = cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.DISPLAY_NAME));
                @SuppressLint("Range") String artist = cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST));
                @SuppressLint("Range") String duration = cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.DURATION));
                @SuppressLint("Range") String filePath = cursor.getString(cursor.getColumnIndex(MediaStore.Audio.Media.DATA));
                Song song = new Song(song_name, artist, duration, filePath);
                songDatabaseHelper.insertSong(song);
                songs.add(song);
            }
            cursor.close();
            Toast.makeText(this, "掃描完畢，找到" + songs.size() + "首音樂", Toast.LENGTH_SHORT).show();

        }
        else {
            Toast.makeText(this, "掃描失敗", Toast.LENGTH_SHORT).show();
        }
    }

    public void finish() {
        super.finish();
        Log.d("ScanActivity", "finish");
    }

}