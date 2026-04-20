package com.example.dgprimitives;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

import java.util.ArrayList;
import java.util.Random;

public class DrawingView extends View {

    private Paint paint;
    private String selectedShapeType;

    private ArrayList<ShapeObject> shapes = new ArrayList<>();
    private ShapeObject activeShape = null;

    private ScaleGestureDetector scaleDetector;
    private GestureDetector gestureDetector;

    private float gravityMultiplier = 1f;
    private float bounceStrength = 0.6f;
    private float frictionLevel = 0.98f;
    private boolean slowMotion = false;

    private final float GRAVITY_SCALE = 0.8f;
    private final float VELOCITY_THRESHOLD = 0.25f;

    private Random random = new Random();

    private int[] colors = {
            Color.WHITE, Color.RED, Color.GREEN,
            Color.BLUE, Color.YELLOW, Color.CYAN, Color.MAGENTA
    };

    public DrawingView(Context context, String shapeType) {
        super(context);

        this.selectedShapeType = shapeType;

        setBackgroundColor(Color.BLACK);

        paint = new Paint();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(8f);
        paint.setAntiAlias(true);

        scaleDetector = new ScaleGestureDetector(context, new ScaleListener());
        gestureDetector = new GestureDetector(context, new GestureListener());
    }

    // ================== SETTINGS FROM UI ==================

    public void setGravityStrength(float value) {
        gravityMultiplier = value;
    }

    public void setBounceStrength(float value) {
        bounceStrength = value;
    }

    public void setFrictionLevel(float value) {
        frictionLevel = 0.90f + (value * 0.1f);
    }

    public void setSlowMotion(boolean slow) {
        slowMotion = slow;
    }

    public void clearAllShapes() {
        shapes.clear();
        invalidate();
    }

    // ================== DRAW ==================

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        for (ShapeObject shape : shapes) {

            paint.setColor(shape.color);

            switch (shape.type) {

                case "RECTANGLE":
                    canvas.drawRect(shape.x - 250 * shape.scale,
                            shape.y - 150 * shape.scale,
                            shape.x + 250 * shape.scale,
                            shape.y + 150 * shape.scale,
                            paint);
                    break;

                case "CIRCLE":
                    canvas.drawCircle(shape.x, shape.y,
                            200 * shape.scale, paint);
                    break;

                case "SQUARE":
                    canvas.drawRect(shape.x - 200 * shape.scale,
                            shape.y - 200 * shape.scale,
                            shape.x + 200 * shape.scale,
                            shape.y + 200 * shape.scale,
                            paint);
                    break;

                case "LINE":
                    canvas.drawLine(shape.x - 300 * shape.scale,
                            shape.y,
                            shape.x + 300 * shape.scale,
                            shape.y,
                            paint);
                    break;

                case "TRIANGLE":
                    Path path = new Path();
                    path.moveTo(shape.x,
                            shape.y - 250 * shape.scale);
                    path.lineTo(shape.x - 250 * shape.scale,
                            shape.y + 250 * shape.scale);
                    path.lineTo(shape.x + 250 * shape.scale,
                            shape.y + 250 * shape.scale);
                    path.close();
                    canvas.drawPath(path, paint);
                    break;
            }
        }
    }

    // ================== TOUCH ==================

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        scaleDetector.onTouchEvent(event);
        gestureDetector.onTouchEvent(event);

        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {

            case MotionEvent.ACTION_DOWN:

                activeShape = getTouchedShape(x, y);

                if (activeShape == null) {

                    ShapeObject newShape = new ShapeObject();
                    newShape.type = selectedShapeType;
                    newShape.x = x;
                    newShape.y = y;
                    newShape.scale = 1.0f;
                    newShape.color = colors[random.nextInt(colors.length)];

                    newShape.mass = 1f + random.nextFloat();
                    newShape.velocityX = 0;
                    newShape.velocityY = 0;

                    shapes.add(newShape);
                    activeShape = newShape;
                }

                activeShape.lastTouchX = x;
                activeShape.lastTouchY = y;
                break;

            case MotionEvent.ACTION_MOVE:

                if (activeShape != null && !scaleDetector.isInProgress()) {

                    float dx = x - activeShape.lastTouchX;
                    float dy = y - activeShape.lastTouchY;

                    activeShape.x += dx;
                    activeShape.y += dy;

                    activeShape.velocityX = dx;
                    activeShape.velocityY = dy;

                    activeShape.lastTouchX = x;
                    activeShape.lastTouchY = y;

                    invalidate();
                }
                break;

            case MotionEvent.ACTION_UP:
                activeShape = null;
                break;
        }

        return true;
    }

    // ================== GRAVITY ==================

    public void applyGravity(float gx, float gy) {

        for (ShapeObject shape : shapes) {

            float ax = (gx * GRAVITY_SCALE * gravityMultiplier) / shape.mass;
            float ay = (gy * GRAVITY_SCALE * gravityMultiplier) / shape.mass;

            shape.velocityX += ax;
            shape.velocityY += ay;

            shape.velocityX *= frictionLevel;
            shape.velocityY *= frictionLevel;

            if (Math.abs(shape.velocityX) < VELOCITY_THRESHOLD)
                shape.velocityX = 0;

            if (Math.abs(shape.velocityY) < VELOCITY_THRESHOLD)
                shape.velocityY = 0;

            if (slowMotion) {
                shape.x += shape.velocityX * 0.4f;
                shape.y += shape.velocityY * 0.4f;
            } else {
                shape.x += shape.velocityX;
                shape.y += shape.velocityY;
            }

            float radius = getBoundingRadius(shape);

            if (shape.x - radius < 0) {
                shape.x = radius;
                shape.velocityX = -shape.velocityX * bounceStrength;
            }

            if (shape.x + radius > getWidth()) {
                shape.x = getWidth() - radius;
                shape.velocityX = -shape.velocityX * bounceStrength;
            }

            if (shape.y - radius < 0) {
                shape.y = radius;
                shape.velocityY = -shape.velocityY * bounceStrength;
            }

            if (shape.y + radius > getHeight()) {
                shape.y = getHeight() - radius;
                shape.velocityY = -shape.velocityY * bounceStrength;
            }
        }

        handleShapeCollision();
        invalidate();
    }

    // ================== COLLISION ==================

    private void handleShapeCollision() {

        for (int i = 0; i < shapes.size(); i++) {
            for (int j = i + 1; j < shapes.size(); j++) {

                ShapeObject s1 = shapes.get(i);
                ShapeObject s2 = shapes.get(j);

                float dx = s2.x - s1.x;
                float dy = s2.y - s1.y;

                float distance = (float) Math.sqrt(dx * dx + dy * dy);

                float r1 = getBoundingRadius(s1);
                float r2 = getBoundingRadius(s2);

                float minDistance = r1 + r2;

                if (distance < minDistance && distance > 0) {

                    float nx = dx / distance;
                    float ny = dy / distance;

                    float overlap = minDistance - distance;

                    s1.x -= nx * overlap * 0.5f;
                    s1.y -= ny * overlap * 0.5f;

                    s2.x += nx * overlap * 0.5f;
                    s2.y += ny * overlap * 0.5f;
                }
            }
        }
    }

    private float getBoundingRadius(ShapeObject shape) {

        switch (shape.type) {

            case "RECTANGLE":
                return 300 * shape.scale;

            case "SQUARE":
                return 280 * shape.scale;

            case "CIRCLE":
                return 200 * shape.scale;

            case "TRIANGLE":
                return 300 * shape.scale;

            case "LINE":
                return 320 * shape.scale;

            default:
                return 250 * shape.scale;
        }
    }

    private ShapeObject getTouchedShape(float x, float y) {

        for (int i = shapes.size() - 1; i >= 0; i--) {

            ShapeObject shape = shapes.get(i);

            RectF bounds = new RectF(
                    shape.x - 300 * shape.scale,
                    shape.y - 300 * shape.scale,
                    shape.x + 300 * shape.scale,
                    shape.y + 300 * shape.scale
            );

            if (bounds.contains(x, y)) {
                return shape;
            }
        }

        return null;
    }

    // ================== GESTURES ==================

    private class ScaleListener extends ScaleGestureDetector.SimpleOnScaleGestureListener {
        @Override
        public boolean onScale(ScaleGestureDetector detector) {

            if (activeShape != null) {
                activeShape.scale *= detector.getScaleFactor();
                activeShape.scale = Math.max(0.3f,
                        Math.min(activeShape.scale, 3.0f));
                invalidate();
            }
            return true;
        }
    }

    private class GestureListener extends GestureDetector.SimpleOnGestureListener {

        @Override
        public boolean onDoubleTap(MotionEvent e) {

            ShapeObject shape = getTouchedShape(e.getX(), e.getY());

            if (shape != null) {
                shape.color = colors[random.nextInt(colors.length)];
                invalidate();
            }
            return true;
        }

        @Override
        public void onLongPress(MotionEvent e) {

            ShapeObject shape = getTouchedShape(e.getX(), e.getY());

            if (shape != null) {
                shapes.remove(shape);
                invalidate();
            }
        }
    }

    // ================== SHAPE MODEL ==================

    private static class ShapeObject {

        String type;
        float x, y;
        float scale;
        int color;

        float velocityX;
        float velocityY;

        float lastTouchX, lastTouchY;

        float mass;
    }
}
