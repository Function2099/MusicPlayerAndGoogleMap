package com.example.hw3;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.IBinder;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.Locale;
import java.util.stream.Collectors;

public class AllSongsFragment extends Fragment {
    private final ArrayList<Song> songs = new ArrayList<>();
    private ArrayList<Song> filteredSongs = new ArrayList<>();
    private MusicAdapter adapter;
    private Context context;
    private MusicService musicService;
    private boolean isBound = false;
    private Song currentPlayingSong = null; //宣告當前播放音樂

    // Service connection
    private final ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            MusicService.LocalBinder binder = (MusicService.LocalBinder) service;
            musicService = binder.getService();
            isBound = true;
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isBound = false;
        }
    };

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_all_songs, container, false);
        RecyclerView recyclerView = rootView.findViewById(R.id.recycler_view);
        adapter = new MusicAdapter(getActivity(), filteredSongs);
        recyclerView.setAdapter(adapter);
        Log.d("AllSongsFragment", "Adapter has been set");
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // 設置點擊事件
        adapter.setOnItemClickListener(song -> {

            // 獲取 MyMusic 活動的實例
            MyMusic myMusicActivity = (MyMusic) getActivity();

            // 顯示按鈕
            if (myMusicActivity != null) {
                myMusicActivity.showButtons();
            }

            // 顯示 DialogFragment
            MusicPlayer musicPlayer = MusicPlayer.newInstance(song);
            musicPlayer.show(getChildFragmentManager(), "MusicPlayer");

            // 檢查點擊的歌曲是否相同
            if (currentPlayingSong == null) {
                Log.d("AllSongsFragment", "No song is currently playing. Playing new song: " + song.getsong_name());
                playNewSong(song);
            } else if (!currentPlayingSong.getFilePath().equals(song.getFilePath())) {
                Log.d("AllSongsFragment", "Different song clicked. Playing new song: " + song.getsong_name());
                playNewSong(song);
            } else {
                Log.d("AllSongsFragment", "Same song clicked. No need to play again: " + song.getsong_name());
            }
        });

        refreshData();
        
        return rootView;
    }

    //播放新音樂
    private void playNewSong(Song song) {
        // 創建一個新的 Intent 並將其傳遞給 startService()
        Intent intent = new Intent(getActivity(), MusicService.class);
        intent.putExtra("song_path", song.getFilePath()); // 將歌曲的路徑作為額外數據放入 Intent
        getActivity().startService(intent);

        //
        musicService.setSongs(songs);
        musicService.setCurrentSongIndex(songs.indexOf(song));

        MyMusic myMusic = (MyMusic) getActivity();
        assert myMusic != null;
        MusicService musicService = myMusic.getMusicService();

        // 如果不為同一首歌曲，就播放更新播放音樂
        if (musicService != null) {
            musicService.playSong(song.getFilePath());
            Log.d("AllSongsFragment", "MusicService is playing song: " + song.getFilePath());
            myMusic.updatePlayButtonIcon(true);
        }

        // 更新歌曲名稱
        myMusic.updateSongName(song.getsong_name());

        // 更新選中狀態
        updateSelectedSong(song);

        // 更新當前播放的歌曲
        currentPlayingSong = song;
        Log.d("AllSongsFragment", "Updated currentPlayingSong: " + currentPlayingSong.getsong_name());
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setSongList(ArrayList<Song> songs) {
        this.songs.clear();
        this.songs.addAll(songs);
        if (adapter != null) {
            filteredSongs = new ArrayList<>(songs);
            adapter.updateSongs(filteredSongs);
            Log.d("AllSongsFragment", "Song list has been updated, total songs: " + this.songs.size());
        }
    }

    //上一首
    public void playPreviousSong() {
        int currentIndex = songs.indexOf(currentPlayingSong);
        int previousIndex = (currentIndex - 1 + songs.size()) % songs.size(); // 計算上一首歌曲的索引
        Song previousSong = songs.get(previousIndex);
        playNewSong(previousSong); // 播放上一首歌曲
    }
    //下一首
    public void playNextSong() {
        int currentIndex = songs.indexOf(currentPlayingSong);
        int nextIndex = (currentIndex + 1) % songs.size(); // 計算下一首歌曲的索引
        Song nextSong = songs.get(nextIndex);
        playNewSong(nextSong);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        this.context = context;

        // Bind to MusicService
        Intent intent = new Intent(context, MusicService.class);
        context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
    }



    public void refreshData() {
        new Thread(() -> {
            // 在後台線程中查詢數據庫
            if (context != null) {
                SongDatabaseHelper dbHelper = new SongDatabaseHelper(context);
                final ArrayList<Song> newSongs = dbHelper.getAllSongs();

                // 在主線程更新UI
                ((Activity)context).runOnUiThread(() -> {
                    if (isAdded()) setSongList(newSongs);
                });
            }
        }).start();
    }

    @Override
    public void onDetach() {
        super.onDetach();
        // Unbind from the service
        if (isBound) {
            context.unbindService(serviceConnection);
            isBound = false;
        }
        this.context = null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
    }

    //更新選中狀態
    @SuppressLint("NotifyDataSetChanged")
    private void updateSelectedSong(Song selectedSong) {
        for (Song song : songs) {
            song.setSelected(song.equals(selectedSong));
        }
        adapter.notifyDataSetChanged();
    }

    //音樂搜尋功能
    public void searchSongs(String query) {
        if (query == null || query.trim().isEmpty()) {
            // 如果搜索關鍵字為空，顯示所有歌曲
            filteredSongs = new ArrayList<>(songs);
        } else {
            // 過濾包含搜索關鍵字的歌曲
            filteredSongs = (ArrayList<Song>) songs.stream()
                    .filter(song -> song.getsong_name().toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT)))
                    .collect(Collectors.toList());
        }
        adapter.updateSongs(filteredSongs);
        Log.d("AllSongsFragment", "Search performed. Filtered songs: " + filteredSongs.size());
    }

    public Song getCurrentPlayingSong() {
        return currentPlayingSong;
    }

    public void clearSelectedSong() {
        updateSelectedSong(null); // 取消選中
    }

}
