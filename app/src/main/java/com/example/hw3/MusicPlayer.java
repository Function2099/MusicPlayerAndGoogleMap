package com.example.hw3;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Parcelable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.hw3.R;
import com.example.hw3.Song;

import java.util.Objects;

public class MusicPlayer extends DialogFragment {
    private MediaPlayer mediaPlayer;
    private SeekBar seekBar;
    private final Handler handler = new Handler();
    private ImageButton play_pause_button;
    private MusicService musicService; //音樂服務
    private int playMode = 0;
    private static final String PREFS_NAME = "MusicPlayerPrefs";
    private static final String PREF_PLAY_MODE = "playMode";

    public static MusicPlayer newInstance(Song song) {
        MusicPlayer fragment = new MusicPlayer();
        Bundle args = new Bundle();
        // 將參數存儲到 Bundle 中
        args.putParcelable("song", song);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // 加載播放器的布局檔並返回
        // 在這裡初始化和設置播放器的各種功能
        View view = inflater.inflate(R.layout.music_player_interface, container, false);
        seekBar = view.findViewById(R.id.seek_bar);
        play_pause_button = view.findViewById(R.id.play_pause_button);
        return view;
    }
    @SuppressLint("CutPasteId")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        assert getArguments() != null;
        Song song = getArguments().getParcelable("song");

        MyMusic myMusic = (MyMusic) getActivity();

        assert myMusic != null;
        this.mediaPlayer = myMusic.getMediaPlayer();
        this.musicService = myMusic.getMusicService();

        ImageButton loopButton = view.findViewById(R.id.switch_loop_button);
        loopButton.setOnClickListener(v -> {
            playMode = (playMode + 1) % 4;
            savePlayMode(playMode);
            updateLoopButtonIcon(playMode);
            applyPlayMode(playMode);
        });

        // 加载保存的循环模式
        playMode = loadPlayMode();
        updateLoopButtonIcon(playMode);
        applyPlayMode(playMode);

        //跑馬燈
        TextView songTitleTextView = view.findViewById(R.id.song_title);
        assert song != null;
        songTitleTextView.setText(song.getsong_name());
        songTitleTextView.setSelected(true);

        // 按鈕點擊事件
        ImageButton previousButton = view.findViewById(R.id.previous_button);
        ImageButton nextButton = view.findViewById(R.id.next_button);

        //上一首
        previousButton.setOnClickListener(v -> {
            AllSongsFragment allSongsFragment = (AllSongsFragment) myMusic.getSupportFragmentManager().findFragmentByTag("f0");
            if (allSongsFragment != null) {
                allSongsFragment.playPreviousSong();
                updateSongTitle(allSongsFragment.getCurrentPlayingSong());
                // 更新播放按鈕的圖標
                updatePlayButtonIcon(musicService.isPlaying());
            }
        });

        //下一首
        nextButton.setOnClickListener(v -> {
            AllSongsFragment allSongsFragment = (AllSongsFragment) myMusic.getSupportFragmentManager().findFragmentByTag("f0");
            if (allSongsFragment != null) {
                allSongsFragment.playNextSong();
                updateSongTitle(allSongsFragment.getCurrentPlayingSong());
                // 更新播放按鈕的圖標
                updatePlayButtonIcon(musicService.isPlaying());
            }
        });

        //播放和暫停
        play_pause_button.setOnClickListener(v -> {
            if (musicService != null) {
                if (musicService.isPlaying()) {
                    musicService.pauseSong();
                    play_pause_button.setImageResource(R.drawable.play); // 切換到播放圖標
//                    Log.d("MyMusic", "Music paused");
                } else {
                    musicService.resumeSong();
                    play_pause_button.setImageResource(R.drawable.pause); // 切換到暫停圖標
//                    Log.d("MyMusic", "Music resumed");
                }
                // 通知MyMusic播放狀態已經改變
                myMusic.updatePlayButtonIcon(musicService.isPlaying());
            }
        });

        //循環模式
        loopButton.setOnClickListener(v -> {
            playMode = (playMode + 1) % 4;
            savePlayMode(playMode);
            switch (playMode) {
                case 0:
                    loopButton.setImageResource(R.drawable.one);
                    musicService.setPlayMode(MusicService.PlayMode.ONE);
                    showToast("一般模式");
                    break;
                case 1:
                    loopButton.setImageResource(R.drawable.onesongloop);
                    musicService.setPlayMode(MusicService.PlayMode.ONE_LOOP);
                    showToast("單曲循環");
                    break;
                case 2:
                    loopButton.setImageResource(R.drawable.loop);
                    musicService.setPlayMode(MusicService.PlayMode.LOOP);
                    showToast("歌單循環");
                    break;
                case 3:
                    loopButton.setImageResource(R.drawable.random);
                    musicService.setPlayMode(MusicService.PlayMode.RANDOM);
                    showToast("隨機播放");
                    break;
            }
        });

        // 設置播放狀態改變的監聽器
        musicService.setOnPlayStatusChangedListener(isPlaying -> {
            if (isPlaying) {
                play_pause_button.setImageResource(R.drawable.pause); // 切換到暫停圖標
            } else {
                play_pause_button.setImageResource(R.drawable.play); // 切換到播放圖標
            }
        });

        // 如果當前是默認模式，歌曲已播放完畢，將播放按鈕的圖標設置回播放圖標
        musicService.setOnSongCompletedListener(() -> {
            if (musicService.getPlayMode() == MusicService.PlayMode.ONE) {
                updatePlayButtonIcon(false);
            }
        });

        if (musicService.isPlaying()) {
            play_pause_button.setImageResource(R.drawable.pause);
        }

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    mediaPlayer.seekTo(progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
                if (mediaPlayer != null) {
                    mediaPlayer.pause();
                }
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

                if (mediaPlayer != null) {
                    mediaPlayer.start();
                }
            }
        });

        if (mediaPlayer != null) {
            seekBar.setMax(mediaPlayer.getDuration());
            updateSeekBar();
        }

        //停止音樂按鈕
        ImageButton stopButton = view.findViewById(R.id.stop_button);
        stopButton.setOnClickListener(v -> {
            if (musicService != null) {
                musicService.stop();
                play_pause_button.setImageResource(R.drawable.play); // 切换到播放圖標

                // 取消選中狀態
                AllSongsFragment allSongsFragment = (AllSongsFragment) myMusic.getSupportFragmentManager().findFragmentByTag("f0");
                if (allSongsFragment != null) {
                    allSongsFragment.clearSelectedSong();
                }

                // 更新播放狀態
                myMusic.updatePlayButtonIcon(musicService.isPlaying());
            }
        });

    }

    //切歌更動歌名
    public void updateSongTitle(Song song) {
        if (song != null) {
            TextView songTitleTextView = requireView().findViewById(R.id.song_title);
            songTitleTextView.setText(song.getsong_name());
        }
    }

    //跑動頻率
    private void updateSeekBar() {
        if (mediaPlayer != null) {
            seekBar.setProgress(mediaPlayer.getCurrentPosition());
            handler.postDelayed(this::updateSeekBar, 1000);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (musicService != null) {
            musicService.removeOnPlayStatusChangedListener();
        }
        handler.removeCallbacksAndMessages(null);
    }


    public void updatePlayButtonIcon(boolean isPlaying) {
        if (isPlaying) {
            play_pause_button.setImageResource(R.drawable.pause); // 切換到暫停圖標
        } else {
            play_pause_button.setImageResource(R.drawable.play); // 切換到播放圖標
        }
    }

    private void updateLoopButtonIcon(int playMode) {
        ImageButton loopButton = requireView().findViewById(R.id.switch_loop_button);
        switch (playMode) {
            case 0:
                loopButton.setImageResource(R.drawable.one);
                break;
            case 1:
                loopButton.setImageResource(R.drawable.onesongloop);
                break;
            case 2:
                loopButton.setImageResource(R.drawable.loop);
                break;
            case 3:
                loopButton.setImageResource(R.drawable.random);
                break;
        }
    }

    private void applyPlayMode(int playMode) {
        if (musicService != null) {
            switch (playMode) {
                case 0:
                    musicService.setPlayMode(MusicService.PlayMode.ONE);
                    break;
                case 1:
                    musicService.setPlayMode(MusicService.PlayMode.ONE_LOOP);
                    break;
                case 2:
                    musicService.setPlayMode(MusicService.PlayMode.LOOP);
                    break;
                case 3:
                    musicService.setPlayMode(MusicService.PlayMode.RANDOM);
                    break;
            }
        }
    }

    private void savePlayMode(int playMode) {
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(PREF_PLAY_MODE, playMode);
        editor.apply();
    }

    private int loadPlayMode() {
        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return sharedPreferences.getInt(PREF_PLAY_MODE, 0); // 默认为第一种模式
    }

    // 顯示 Toast 的方法
    private void showToast(String message) {
        Toast Toast = null;
        android.widget.Toast.makeText(requireContext(), message, android.widget.Toast.LENGTH_SHORT).show();
    }
}
