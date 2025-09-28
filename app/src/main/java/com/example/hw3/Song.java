package com.example.hw3;

import android.os.Parcel;
import android.os.Parcelable;

public class Song implements Parcelable {
    private final String song_name;  // 歌曲標題
    private final String artist;     // 藝術家
    private final String duration;   //歌曲時長
    private String filePath;   // 檔案路徑
    private boolean isSelected; //是否被選中

    public Song(String song_name, String artist, String duration, String filePath) {
        this.song_name = song_name;
        this.artist = artist;
        this.duration = duration;
        this.filePath = filePath;
        this.isSelected = false;
    }

    // 建立 getter 方法以存取變數
    public String getsong_name() {
        return song_name;
    }
    public String getArtist() {
        return artist;
    }
    public String getDuration(){
        return duration;
    }
    public String getFilePath() {
        return filePath;
    }
    public boolean isSelected(){
        return isSelected;
    }

    public void setSelected(boolean selected){
        isSelected = selected;
    }

    // Parcelable 實現部分
    protected Song(Parcel in) {
        song_name = in.readString();
        artist = in.readString();
        duration = in.readString();
        filePath = in.readString();
        isSelected = in.readByte() != 0;
    }

    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(song_name);
        dest.writeString(artist);
        dest.writeString(duration);
        dest.writeString(filePath);
        dest.writeByte((byte) (isSelected ? 1 : 0));
    }

    public int describeContents() {
        return 0;
    }

    public static final Parcelable.Creator<Song> CREATOR = new Parcelable.Creator<Song>() {
        @Override
        public Song createFromParcel(Parcel in) {
            return new Song(in);
        }

        @Override
        public Song[] newArray(int size) {
            return new Song[size];
        }
    };

}