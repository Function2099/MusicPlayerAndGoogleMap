package com.example.hw3;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;

import android.content.Intent;
import android.location.Address;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.widget.Toast;
import android.view.Menu;
import android.view.MenuItem;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.io.IOException;
import java.util.List;

import android.location.Geocoder;

/**
 * 顯示地圖並提供多種功能，包括位置搜索、縮放控制和地圖類型切換的 Activity。
 */
public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {
    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;

    private static final float DEFAULT_ZOOM_LEVEL = 15.0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.map);

        setTitle("地圖");

        // 初始化地圖片段
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map_fragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this); // 異步獲取地圖實例
        }

        // 初始化位置服務客戶端
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // 設置位置回調，用於更新地圖上的位置信息
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                for (Location location : locationResult.getLocations()) {
                    LatLng currentLocation = new LatLng(location.getLatitude(), location.getLongitude());
                    updateMapWithCurrentLocation(currentLocation);
                }
            }
        };
    }

    // 更新地圖顯示當前位置的方法
    private void updateMapWithCurrentLocation(LatLng currentLocation) {
        if (mMap == null) {
            return;
        }

        mMap.clear(); // 清除地圖上的所有標記和線條
        mMap.addMarker(new MarkerOptions().position(currentLocation).title("Current Location"));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLocation, DEFAULT_ZOOM_LEVEL));
    }

    /**
     * 處理位置權限請求的回調方法。
     * @param requestCode 請求碼。
     * @param permissions 請求的權限列表。
     * @param grantResults 權限授予結果。
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1) {
            if (grantResults.length > 0 && (grantResults[0] == PackageManager.PERMISSION_GRANTED || grantResults[1] == PackageManager.PERMISSION_GRANTED)) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    mMap.setMyLocationEnabled(true);
                }
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
    /**
     * 當地圖準備好使用時的回調方法。
     * @param googleMap 由 SupportMapFragment 提供的 GoogleMap 實例。
     */
    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // 檢查並請求位置權限
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 1);
        }

        // 設置地圖初始位置為台灣中心點
        LatLng taiwanCenter = new LatLng(23.6978, 120.9605);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(taiwanCenter, 7.0f)); // 使用較遠的縮放級別，這裡設定為7.0f
    }


    /**
     * 當 Activity 銷毀時清理資源。
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        fusedLocationClient.removeLocationUpdates(locationCallback);
    }

    /**
     * 初始化 Activity 選單的內容。
     * @param menu 放置選單項目的選單物件。
     * @return 必須返回 true 以顯示菜單；如果返回 false，則不會顯示菜單。
     */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.gmap_menu, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();

        assert searchView != null;
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                searchLocation(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });

        return true;
    }

    /**
     * 處理選單項目的選擇事件。
     * @param item 選中的選單項目。
     * @return 如果要在此處消耗選單事件，則返回 true；否則返回 false，以允許正常的選單處理流程繼續。
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_search) {
            return true;
        } else if (id == R.id.action_zoom_in) {
            mMap.animateCamera(CameraUpdateFactory.zoomBy(2.0f)); //放大
            return true;
        } else if (id == R.id.action_zoom_out) {
            mMap.animateCamera(CameraUpdateFactory.zoomBy(-2.0f));//縮小
            return true;
        } else if (id == R.id.action_enable_3d_map) {
            enable3DMap();
            return true;
        } else if (id == R.id.action_disable_3d_map) {
            disable3DMap();
            return true;
        } else if (id == R.id.action_back_to_main) {
            // 返回主程式
            Intent intent = new Intent(MapActivity.this, MainActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }



    /**
     * 啟用 3D 地圖功能。
     */
    private void enable3DMap() {
        if (mMap == null) {
            return; // 確保地圖物件不為空
        }

        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        mMap.setBuildingsEnabled(true);
        mMap.setIndoorEnabled(true);

        CameraPosition currentCameraPosition = mMap.getCameraPosition();

        CameraPosition cameraPosition = new CameraPosition.Builder()
                .target(currentCameraPosition.target)
                .zoom(20)
                .tilt(45) // 傾斜角度
                .bearing(currentCameraPosition.bearing)
                .build();

        // 使用動畫效果移動相機位置
        mMap.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));

        // 顯示Toast提示
        Toast.makeText(this, "地圖已設置為3D模式", Toast.LENGTH_SHORT).show();
    }


    /**
     * 停用 3D 地圖功能。
     */
    private void disable3DMap() {
        if (mMap != null) {
            mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
            mMap.setBuildingsEnabled(false);
            mMap.setIndoorEnabled(false);
            CameraPosition cameraPosition = new CameraPosition.Builder()
                    .target(mMap.getCameraPosition().target)
                    .zoom(mMap.getCameraPosition().zoom)
                    .bearing(mMap.getCameraPosition().bearing)
                    .build();
            mMap.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));
            Toast.makeText(this, "關閉", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * 根據地名進行地點搜索。
     * @param locationName 要搜索的地點名稱。
     */
    private void searchLocation(String locationName) {
        Geocoder geocoder = new Geocoder(this);
        List<Address> addressList;

        try {
            addressList = geocoder.getFromLocationName(locationName, 1);

            if (addressList == null || addressList.isEmpty()) {
                Toast.makeText(this, "Location not found: " + locationName, Toast.LENGTH_SHORT).show();
                return;
            }

            Address address = addressList.get(0);
            LatLng latLng = new LatLng(address.getLatitude(), address.getLongitude());

            mMap.clear(); // 清除地圖上的所有標記和線條

            MarkerOptions markerOptions = new MarkerOptions()
                    .position(latLng)
                    .title(locationName);

            mMap.addMarker(markerOptions); // 添加新的標記
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, DEFAULT_ZOOM_LEVEL));

        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Geocoder service not available", Toast.LENGTH_SHORT).show();
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            Toast.makeText(this, "Invalid location name", Toast.LENGTH_SHORT).show();
        }
    }

}
