package com.example.hw3;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.Manifest;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class MyMusic extends AppCompatActivity {

    private static final int REQUEST_PERMISSION = 1;
    private static final int SCAN_REQUEST_CODE = 2;
    private DrawerLayout drawerLayout;
    private TextView songNameTextView;
    private EditText searchMusic;
    private ImageButton previousbutton2, playButton2, nextButton2;
    private MusicService musicService; //音樂服務
    private boolean isBound = false;

    private final ServiceConnection serviceConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            MusicService.LocalBinder binder = (MusicService.LocalBinder) service;
            musicService = binder.getService();

            // 設置歌曲播放完成的監聽器
            musicService.setOnSongCompletedListener(() -> {
//                Log.d("MusicService", "Song completed.");
                if (musicService.getPlayMode() == MusicService.PlayMode.ONE) {
                    // 如果當前是ONE模式，歌曲已播放完畢，將播放按鈕的圖標設置回播放圖標
                    updatePlayButtonIcon(false);
                }
            });

            // 設置播放狀態改變的監聽器
            musicService.setOnPlayStatusChangedListener(isPlaying -> {
                // 更新播放按鈕的圖標
                updatePlayButtonIcon(isPlaying);
            });

            // 設置歌曲改變的監聽器
            musicService.setOnSongChangedListener(song -> {
                // 更新歌曲名稱
                updateSongName(song.getsong_name());
            });

            isBound = true;
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isBound = false;
        }
    };

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.mymusic);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.navigation_view);
        songNameTextView = findViewById(R.id.song_name1);
        previousbutton2 = findViewById(R.id.previous_button2); // 上一首歌
        playButton2 = findViewById(R.id.play_button2); // 播放和暫停
        nextButton2 = findViewById(R.id.next_button2); // 下一首歌
        ImageButton searchButton = findViewById(R.id.search_button);
        View import_local_music = findViewById(R.id.import_local_music);

        //初始不可視
        songNameTextView.setVisibility(View.INVISIBLE);
        previousbutton2.setVisibility(View.INVISIBLE);
        playButton2.setVisibility(View.INVISIBLE);
        nextButton2.setVisibility(View.INVISIBLE);

        // 設置ViewPager
        TabLayout tabLayout = findViewById(R.id.tab_layout);
        ViewPager2 viewPager = findViewById(R.id.view_pager);
        ViewPagerAdapter viewPagerAdapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(viewPagerAdapter);

        // 請求讀取外部存儲的權限
        ActivityCompat.requestPermissions(this,
                new String[] {Manifest.permission.READ_EXTERNAL_STORAGE},
                PackageManager.PERMISSION_GRANTED);


        //匯入本機音樂按鈕
        import_local_music.setOnClickListener(v -> {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                checkPermissions();
            }
        });

        // 設置TabLayout與ViewPager連動
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("所有歌曲");
                    break;
                case 1:
                    tab.setText("文件夾");
                    break;
            }
        }).attach();

        // 設置搜索按鈕打開側邊欄
        searchButton.setOnClickListener(view -> drawerLayout.openDrawer(GravityCompat.END));

        // 查找導航視圖中的搜索框和搜索按鈕
        View headerView = navigationView.getHeaderView(0);
        searchMusic = headerView.findViewById(R.id.search_music);
        Button searchConfirmButton = headerView.findViewById(R.id.search_confirm_button);

        // 設置搜索確認按鈕
        searchConfirmButton.setOnClickListener(view -> {
            String query = searchMusic.getText().toString();
            performSearch(query);
            drawerLayout.closeDrawer(GravityCompat.END); // 關閉側邊欄
            hideKeyboard();
            searchMusic.setText("");
        });

        //跑馬燈效果
        songNameTextView.setMarqueeRepeatLimit(-1); // -1 無限次重複
        songNameTextView.setSelected(true);

        //退出
        ImageButton closeButton = findViewById(R.id.close);
        closeButton.setOnClickListener(this::onCloseButtonClick);

        //播放和暫停
        playButton2.setOnClickListener(v -> {
            if (musicService != null) {
                if (musicService.isPlaying()) {
                    musicService.pauseSong();
//                    Log.d("MyMusic", "Music paused");
                } else {
                    musicService.resumeSong();
//                    Log.d("MyMusic", "Music resumed");
                }
                updatePlayButtonIcon(musicService.isPlaying());
            }
        });

        //切換上一首
        previousbutton2.setOnClickListener(v -> {
            AllSongsFragment allSongsFragment = (AllSongsFragment) getSupportFragmentManager().findFragmentByTag("f0");
            if (allSongsFragment != null) {
                allSongsFragment.playPreviousSong();
            }
        });
        //切換下一首
        nextButton2.setOnClickListener(v -> {
            AllSongsFragment allSongsFragment = (AllSongsFragment) getSupportFragmentManager().findFragmentByTag("f0");
            if (allSongsFragment != null) {
                allSongsFragment.playNextSong();
            }
        });

    }

    @Override
    protected void onStart() {
        super.onStart();
        bindMusicService();

    }

    @Override
    protected void onStop() {
        super.onStop();
        if (isBound) {
            unbindService(serviceConnection);
            isBound = false;
        }
    }

    public void updateSongName(String songName) {
        if (songNameTextView != null) {
            songNameTextView.setText(songName);
        }
    }

    public MediaPlayer getMediaPlayer() {
        if (isBound && musicService != null) {
            return musicService.getMediaPlayer();
        }
        return null;
    }

    //音樂搜索
    private void performSearch(String query) {
        AllSongsFragment allSongsFragment = (AllSongsFragment) getSupportFragmentManager().findFragmentByTag("f0");
        if (allSongsFragment != null) {
            allSongsFragment.searchSongs(query);
        }
    }

    //搜索完後隱藏鍵盤
    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        View currentFocus = getCurrentFocus();
        if (currentFocus != null) {
            imm.hideSoftInputFromWindow(currentFocus.getWindowToken(), 0);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    private void checkPermissions() {

        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.READ_MEDIA_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_MEDIA_AUDIO},
                    REQUEST_PERMISSION);
        } else {
            Intent intent = new Intent(MyMusic.this, ScanActivity.class);
            startActivityForResult(intent, SCAN_REQUEST_CODE);
        }
    }

    // 處理權限請求的結果
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // 如果用戶授予了權限，則執行
                Intent intent = new Intent(MyMusic.this, ScanActivity.class);
                startActivityForResult(intent, SCAN_REQUEST_CODE);
            } else {
                // 如果用戶拒絕了權限，則顯示一條提示信息
                Toast.makeText(this, "需要授予讀取存儲權限才能匯入音樂", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public MusicService getMusicService() {
        return musicService;
    }

    // 更新播放按鈕圖標的方法
    public void updatePlayButtonIcon(boolean isPlaying) {
        if (playButton2 != null) {
            if (isPlaying) {
                playButton2.setImageResource(R.drawable.pause);
                Log.d("MyMusic", "Music paused");
            } else {
                playButton2.setImageResource(R.drawable.play);
                Log.d("MyMusic", "Music resumed");
            }
        }
    }

    // 顯示按鈕
    public void showButtons() {
        previousbutton2.setVisibility(View.VISIBLE);
        playButton2.setVisibility(View.VISIBLE);
        nextButton2.setVisibility(View.VISIBLE);
        songNameTextView.setVisibility(View.VISIBLE);
    }

    public void bindMusicService() {
        Intent intent = new Intent(this, MusicService.class);
        bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    public void onCloseButtonClick(View view) {
        // 返回到主介面
        Intent intent = new Intent(MyMusic.this, MainActivity.class);
        startActivity(intent);
        finish(); // 可選：結束當前 MyMusic 的 Activity
    }
}
