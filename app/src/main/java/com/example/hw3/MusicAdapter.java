package com.example.hw3;

import static androidx.core.util.TimeUtils.formatDuration;

import android.content.Context;
import android.graphics.Color;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Locale;

public class MusicAdapter extends RecyclerView.Adapter<MusicAdapter.SongViewHolder> {
    private final Context context;
    private final ArrayList<Song> songs;
    private int selectedPosition = -1;

    //將歌單定義成可點擊
    private OnItemClickListener listener;
    public interface OnItemClickListener {
        void onItemClick(Song song);
    }

    // 設置點擊事件的方法
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;

    }

    public MusicAdapter(Context context, ArrayList<Song> songs) {
        this.context = context;
        this.songs = songs;
    }

    public static class SongViewHolder extends RecyclerView.ViewHolder {
        // 為每一項歌曲資訊新增一個 TextView 的變數
        TextView Song_Name;
        TextView songArtist;
        TextView songDuration;

        public SongViewHolder(View itemView) {
            super(itemView);
            Song_Name = itemView.findViewById(R.id.Song_Name);
            songDuration = itemView.findViewById(R.id.song_duration);
            songArtist = itemView.findViewById(R.id.song_artist);

        }
    }

    @NonNull
    @Override
    public SongViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_outlay, parent, false);
        return new SongViewHolder(v);
    }

    @Override
    public void onBindViewHolder(SongViewHolder holder, int position) {
        Song song = songs.get(position);
        Log.d("MusicAdapter", "Song file path: " + song.getFilePath());
        // 這裡將歌曲的名稱、時長、藝術家設到 TextView 上
        holder.Song_Name.setText(songs.get(position).getsong_name());
        holder.songDuration.setText(formatDuration(songs.get(position).getDuration()));
        holder.songArtist.setText(songs.get(position).getArtist());

        // 根據選中狀態設置文字顏色
        int textColor = song.isSelected() ? Color.RED : Color.BLACK;
        holder.Song_Name.setTextColor(textColor);
        holder.songDuration.setTextColor(textColor);
        holder.songArtist.setTextColor(textColor);

        // 設置點擊事件
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(song);
            }
        });
    }

    @Override
    public int getItemCount() {
        return songs.size();
    }
    public void updateSongs(ArrayList<Song> newSongs) {
        this.songs.clear();
        this.songs.addAll(newSongs);
        this.notifyDataSetChanged();
    }

    //收到的duration是以毫秒為單位的字串，轉換成mm:ss的格式
    private String formatDuration(String duration) {
        long totalMilliseconds = Long.parseLong(duration); // 將毫秒數字串轉換為long型態
        long totalSeconds = totalMilliseconds / 1000; // 將毫秒轉換為秒
        int minutes = (int) (totalSeconds / 60); // 計算分鐘
        int seconds = (int) (totalSeconds % 60); // 計算秒
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds); // 格式化為mm:ss
    }

}