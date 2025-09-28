package com.example.hw3;

import androidx.annotation.NonNull;
import android.annotation.SuppressLint;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.ArrayList;

public class ViewPagerAdapter extends FragmentStateAdapter {

    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new AllSongsFragment();
            case 1:
                return new FoldersFragment();
            default:
                return new AllSongsFragment(); // 返回第一個Fragment
        }
    }

    @Override
    public int getItemCount() {
        return 2; // 返回你的Fragment数量
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setMusicList(ArrayList<String> musicList) {
        notifyDataSetChanged(); // 通知 ViewPager 刷新數據
    }
}

