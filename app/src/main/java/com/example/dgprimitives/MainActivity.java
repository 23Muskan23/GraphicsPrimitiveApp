package com.example.dgprimitives;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        findViewById(R.id.btnRectangle).setOnClickListener(v ->
                openCanvas("RECTANGLE"));

        findViewById(R.id.btnCircle).setOnClickListener(v ->
                openCanvas("CIRCLE"));

        findViewById(R.id.btnTriangle).setOnClickListener(v ->
                openCanvas("TRIANGLE"));

        findViewById(R.id.btnSquare).setOnClickListener(v ->
                openCanvas("SQUARE"));

        findViewById(R.id.btnLine).setOnClickListener(v ->
                openCanvas("LINE"));
    }

    private void openCanvas(String shapeType) {
        Intent intent = new Intent(MainActivity.this, CanvasActivity.class);
        intent.putExtra("SHAPE_TYPE", shapeType);
        startActivity(intent);
    }
}
