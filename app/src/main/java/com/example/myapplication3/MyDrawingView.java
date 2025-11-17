package com.example.myapplication3;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.os.Handler;

public class MyDrawingView extends View {
    private Paint paint;
    private Path path;
    private Handler handler;

    // переменные для анимации
    private float sunX;           // положение солнца по горизонтали
    private float cloudOffset;    // сдвиг облаков
    private int skyColor;         // текущий цвет неба

    private boolean isNight = false; // флаг ночи

    public MyDrawingView(Context context) {
        super(context);
        paint = new Paint();
        paint.setAntiAlias(true);
        path = new Path();
        handler = new Handler();

        sunX = 0;                 // солнце начинается с левой стороны
        cloudOffset = 0;
        skyColor = Color.rgb(135, 206, 235); // дневное небо

        startAnimation();
    }

    private void startAnimation() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                // движение облаков
                cloudOffset += 2;
                if (cloudOffset > getWidth() + 200) cloudOffset = -400;

                // движение солнца / луны слева направо
                if (!isNight) {
                    sunX += 3;
                    if (sunX > getWidth() + 100) {
                        isNight = true;
                        sunX = -100; // появляется луна с левой стороны
                    }
                } else {
                    sunX += 5;
                    if (sunX > getWidth() + 100) {
                        isNight = false;
                        sunX = -100; // возвращаем солнце
                    }
                }

                // плавное изменение цвета неба (день → ночь)
                if (isNight) {
                    skyColor = blendColors(skyColor, Color.rgb(10, 10, 60), 0.05f);
                } else {
                    skyColor = blendColors(skyColor, Color.rgb(135, 206, 235), 0.05f);
                }

                invalidate();
                handler.postDelayed(this, 30);
            }
        }, 30);
    }

    // плавный переход цвета
    private int blendColors(int from, int to, float ratio) {
        int r1 = Color.red(from);
        int g1 = Color.green(from);
        int b1 = Color.blue(from);

        int r2 = Color.red(to);
        int g2 = Color.green(to);
        int b2 = Color.blue(to);

        int r = (int) (r1 + (r2 - r1) * ratio);
        int g = (int) (g1 + (g2 - g1) * ratio);
        int b = (int) (b1 + (b2 - b1) * ratio);

        return Color.rgb(r, g, b);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();

        //  Небо
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(skyColor);
        canvas.drawRect(0, 0, width, height, paint);

        //  Земля
        paint.setColor(Color.rgb(85, 107, 47));
        canvas.drawRect(0, height * 0.7f, width, height, paint);

        //  Солнце и Луна
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(isNight ? Color.rgb(250, 250, 220) : Color.YELLOW);
        float sunY = (float) (height * 0.2 - 200 * Math.sin(Math.PI * sunX / width)); // дуга движения
        canvas.drawCircle(sunX, sunY, 100, paint);

        //  Облака
        paint.setColor(Color.WHITE);
        drawCloud(canvas, 200 + cloudOffset, 100);
        drawCloud(canvas, 450 + cloudOffset, 140);
        drawCloud(canvas, 100 + cloudOffset, 120);

        //  Дом
        paint.setColor(Color.rgb(210, 105, 30));
        canvas.drawRect(200, height * 0.5f, 500, height * 0.7f, paint);

        // Крыша
        paint.setColor(Color.RED);
        path.reset();
        path.moveTo(180, height * 0.5f);
        path.lineTo(520, height * 0.5f);
        path.lineTo(350, height * 0.35f);
        path.close();
        canvas.drawPath(path, paint);

        // Окно
        paint.setColor(isNight ? Color.YELLOW : Color.CYAN);
        canvas.drawRect(280, height * 0.55f, 360, height * 0.63f, paint);

        // Дверь
        paint.setColor(Color.rgb(139, 69, 19));
        canvas.drawRect(400, height * 0.58f, 480, height * 0.7f, paint);

        //  Дерево
        float treeOffsetX = 800;

        // Ствол
        paint.setColor(Color.rgb(101, 67, 33));
        canvas.drawRect(80 + treeOffsetX, height * 0.55f, 120 + treeOffsetX, height * 0.7f, paint);

        // (листья)
        paint.setColor(Color.GREEN);
        canvas.drawCircle(100 + treeOffsetX, height * 0.5f, 50, paint);
        canvas.drawCircle(60 + treeOffsetX, height * 0.53f, 50, paint);
        canvas.drawCircle(140 + treeOffsetX, height * 0.53f, 50, paint);

        //  Дорога
        paint.setColor(Color.DKGRAY);
        canvas.drawRect(0, height * 0.85f, width, height, paint);

        // Разметка
        paint.setColor(Color.YELLOW);
        paint.setStrokeWidth(10);
        for (int i = 0; i < width; i += 100) {
            canvas.drawLine(i, height * 0.925f, i + 50, height * 0.925f, paint);
        }
    }

    private void drawCloud(Canvas canvas, float x, float y) {
        canvas.drawOval(new RectF(x, y, x + 200, y + 80), paint);
        canvas.drawOval(new RectF(x + 50, y - 20, x + 250, y + 60), paint);
        canvas.drawOval(new RectF(x - 40, y - 10, x + 150, y + 70), paint);
    }
}
