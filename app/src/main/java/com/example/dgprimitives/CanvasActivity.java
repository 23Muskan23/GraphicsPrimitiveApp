package com.example.dgprimitives;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.SeekBar;
import android.widget.ToggleButton;

import androidx.appcompat.app.AppCompatActivity;

public class CanvasActivity extends AppCompatActivity implements SensorEventListener {

    private DrawingView drawingView;
    private SensorManager sensorManager;
    private Sensor accelerometer;

    private boolean gravityEnabled = true;
    private boolean slowMotion = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_canvas);

        String shapeType = getIntent().getStringExtra("SHAPE_TYPE");

        FrameLayout container = findViewById(R.id.canvasContainer);
        drawingView = new DrawingView(this, shapeType);
        container.addView(drawingView);

        ToggleButton btnGravity = findViewById(R.id.btnGravity);
        ToggleButton btnSlow = findViewById(R.id.btnSlow);
        Button btnClear = findViewById(R.id.btnClear);

        SeekBar seekGravity = findViewById(R.id.seekGravity);
        SeekBar seekBounce = findViewById(R.id.seekBounce);
        SeekBar seekFriction = findViewById(R.id.seekFriction);

        btnGravity.setOnCheckedChangeListener((b, isChecked) ->
                gravityEnabled = isChecked);

        btnSlow.setOnCheckedChangeListener((b, isChecked) -> {
            slowMotion = isChecked;
            drawingView.setSlowMotion(isChecked);
        });

        btnClear.setOnClickListener(v -> drawingView.clearAllShapes());

        seekGravity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                drawingView.setGravityStrength(progress / 50f);
            }
            public void onStartTrackingTouch(SeekBar seekBar) {}
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        seekBounce.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                drawingView.setBounceStrength(progress / 100f);
            }
            public void onStartTrackingTouch(SeekBar seekBar) {}
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        seekFriction.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                drawingView.setFrictionLevel(progress / 100f);
            }
            public void onStartTrackingTouch(SeekBar seekBar) {}
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
    }

    @Override
    protected void onResume() {
        super.onResume();
        sensorManager.registerListener(this, accelerometer,
                SensorManager.SENSOR_DELAY_GAME);
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (!gravityEnabled) return;

        float x = event.values[0];
        float y = event.values[1];

        if (slowMotion) {
            x *= 0.3f;
            y *= 0.3f;
        }

        drawingView.applyGravity(-x, y);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}
