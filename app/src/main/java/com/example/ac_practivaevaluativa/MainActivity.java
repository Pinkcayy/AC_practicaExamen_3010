package com.example.ac_practivaevaluativa;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.example.ac_practivaevaluativa.R;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

public class MainActivity extends FragmentActivity implements OnMapReadyCallback, SensorEventListener {

    private GoogleMap myMap;
    private SensorManager sensorManager;
    private Sensor sensor;
    private TextView tvX, tvY, tvZ, tvEstado;

    private float lastMag = -1f;
    private boolean moving = false;
    private final float THRESHOLD = 1.5f;
    private Marker marker;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvX = findViewById(R.id.tvX);
        tvY = findViewById(R.id.tvY);
        tvZ = findViewById(R.id.tvZ);
        tvEstado = findViewById(R.id.tvEstado);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        sensor = sensorManager != null ? sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) : null;
        if (sensor == null) {
            tvEstado.setText("Estado: Sin acelerómetro");
            Toast.makeText(this, "Tu dispositivo no tiene acelerómetro", Toast.LENGTH_LONG).show();
        }

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorManager != null && sensor != null) {
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) return;

        float x = event.values[0], y = event.values[1], z = event.values[2];
        tvX.setText("X: " + String.format("%.2f", x));
        tvY.setText("Y: " + String.format("%.2f", y));
        tvZ.setText("Z: " + String.format("%.2f", z));

        float mag = (float) Math.sqrt(x * x + y * y + z * z);
        if (lastMag < 0f) { lastMag = mag; return; }

        boolean nowMoving = Math.abs(mag - lastMag) > THRESHOLD;
        lastMag = mag;

        if (nowMoving != moving) {
            moving = nowMoving;
            tvEstado.setText(moving ? "Estado: En movimiento" : "Estado: Quieto");
            if (marker != null) {
                marker.setIcon(BitmapDescriptorFactory.defaultMarker(
                        moving ? BitmapDescriptorFactory.HUE_RED : BitmapDescriptorFactory.HUE_BLUE));
                marker.setTitle(moving ? "Santa Cruz Puej (MOVIMIENTO)" : "Santa Cruz Puej");
            }
        }
    }

    @Override public void onAccuracyChanged(Sensor sensor, int accuracy) { }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        myMap = googleMap;
        LatLng santaCruz = new LatLng(-17.724273931936406, -63.15568287015286);

        MarkerOptions options = new MarkerOptions()
                .position(santaCruz)
                .title("Santa Cruz Puej")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE));

        marker = myMap.addMarker(options);
        myMap.moveCamera(CameraUpdateFactory.newLatLngZoom(santaCruz, 12));
    }

    @Override
    public void onPointerCaptureChanged(boolean hasCapture) { }
}
