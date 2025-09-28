package com.example.hw3;

import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Binder;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

public class MusicService extends Service {
    private static final String TAG = "MusicService";
    private final IBinder binder = new LocalBinder();
    private MediaPlayer mediaPlayer;
    private OnSongCompletedListener onSongCompletedListener;
    private String currentSongFilePath;
    public interface OnSongCompletedListener {
        void onSongCompleted();
    }
    public void setOnSongCompletedListener(OnSongCompletedListener listener) {
        this.onSongCompletedListener = listener;
    }
    private OnPlayStatusChangedListener onPlayStatusChangedListener;
    public interface OnPlayStatusChangedListener {
        void onPlayStatusChanged(boolean isPlaying);
    }

    //loop模式更改
    public enum PlayMode {
        ONE, ONE_LOOP, LOOP, RANDOM
    }
    private PlayMode playMode = PlayMode.ONE;
    public void setPlayMode(PlayMode playMode) {
        this.playMode = playMode;
    }
    public PlayMode getPlayMode() {
        return playMode;
    }
    //歌單循環
    private OnSongChangedListener onSongChangedListener;
    private ArrayList<Song> songs = new ArrayList<>();
    private int currentSongIndex = 0;
    public interface OnSongChangedListener {
        void onSongChanged(Song song);
    }
    public void setOnSongChangedListener(OnSongChangedListener listener) {
        this.onSongChangedListener = listener;
    }

    //隨機

    @Override
    public void onCreate() {
        super.onCreate();
        mediaPlayer = new MediaPlayer();
        Log.d("MusicService", "Service has been created");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String command = intent.getStringExtra("command");
        if ("play".equals(command)) {
            String filePath = intent.getStringExtra("filePath");
            playSong(filePath);
        } else if ("stop".equals(command)) {
            stop();
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
            Log.d(TAG, "MediaPlayer released");
        }

    }

    public void setOnPlayStatusChangedListener(OnPlayStatusChangedListener listener) {
        this.onPlayStatusChangedListener = listener;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    public MediaPlayer getMediaPlayer() {
        return mediaPlayer;
    }

    public boolean isPlaying() {
        boolean playing = mediaPlayer != null && mediaPlayer.isPlaying();
        Log.d(TAG, "isPlaying: " + playing);
        return playing;
    }

    //停下音樂
    public void stop() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            if (onPlayStatusChangedListener != null) {
                onPlayStatusChangedListener.onPlayStatusChanged(false);
            }
            mediaPlayer.stop();
            mediaPlayer.reset(); // 重置 MediaPlayer
            Log.d(TAG, "Music stopped and MediaPlayer reset");
        }
    }


    //播放音樂
    public void playSong(String filePath) {
        Log.d("MusicService", "Received file path: " + filePath);
        currentSongFilePath = filePath;
        currentSongIndex = findSongIndex(filePath);

        Song song = songs.get(currentSongIndex);
        // 如果设置了 OnSongChangedListener，则调用其 onSongChanged 方法
        if (onSongChangedListener != null) {
            onSongChangedListener.onSongChanged(song);
        }

        if (mediaPlayer != null) {
            try {
                if (onPlayStatusChangedListener != null) {
                    onPlayStatusChangedListener.onPlayStatusChanged(true);
                }
                Log.d(TAG, "Attempting to play song: " + filePath);
                stop(); // 停止當前播放的音樂並重置
                mediaPlayer.setDataSource(filePath);
                mediaPlayer.prepare();
                mediaPlayer.start();
                Log.d(TAG, "Music started: " + filePath);

                // 設置歌曲播放完畢的監聽器
                mediaPlayer.setOnCompletionListener(mp -> {
                    Log.d("MusicService", "Song completed.");
                    if (onSongCompletedListener != null) {
                        Log.d("MusicService", "Calling onSongCompletedListener.");
                        onSongCompletedListener.onSongCompleted();
                    }
                    playAccordingToMode();
                });
            } catch (IllegalStateException e) {
                mediaPlayer.reset();
                playSong(filePath);
            } catch (IOException e) {
                Log.e(TAG, "Error playing song", e);
            }
        }
    }

    private int findSongIndex(String filePath) {
        for (int i = 0; i < songs.size(); i++) {
            if (songs.get(i).getFilePath().equals(filePath)) {
                return i;
            }
        }
        return -1;
    }

    //暫停音樂
    public void pauseSong() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            if (onPlayStatusChangedListener != null) {
                onPlayStatusChangedListener.onPlayStatusChanged(false);
            }
            mediaPlayer.pause();
//            Log.d("MusicService", "Music paused");
        }
    }

    //繼續播放
    public void resumeSong() {
        if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
            if (onPlayStatusChangedListener != null) {
                onPlayStatusChangedListener.onPlayStatusChanged(true);
            }
            mediaPlayer.start();
//            Log.d("MusicService", "Music resumed");
        }
    }

    //
    public class LocalBinder extends Binder {
        public MusicService getService() {
            return MusicService.this;
        }
    }

    public void removeOnPlayStatusChangedListener() {
        this.onPlayStatusChangedListener = null;
    }

    public void playAccordingToMode() {
        switch (playMode) {
            // 停止播放
            case ONE:
                break;
            // 單曲循環
            case ONE_LOOP:
                playSong(currentSongFilePath);
                break;
            // 歌單循環
            case LOOP:
//                currentSongIndex = (currentSongIndex + 1) % songs.size();
//                playSong(songs.get(currentSongIndex).getFilePath());
                break;
            // 隨機播放
            case RANDOM:

                break;
        }
    }

    public void setSongs(ArrayList<Song> songs) {
        this.songs = songs;
    }

    public void setCurrentSongIndex(int index) {
        this.currentSongIndex = index;
    }

}
