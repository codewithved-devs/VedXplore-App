package com.example.vedcreationapp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

public class BarVisualizerView extends View {

    private byte[] mBytes;
    private Paint mPaint;

    public BarVisualizerView(Context context) {
        super(context);
        init();
    }

    public BarVisualizerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public BarVisualizerView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        mBytes = null;
        mPaint = new Paint();
        mPaint.setStrokeWidth(8f); // Bar thickness
        mPaint.setAntiAlias(true);
    }

    public void updateVisualizer(byte[] bytes) {
        mBytes = bytes;
        invalidate(); // Redraw the view
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (mBytes == null) return;

        int width = getWidth();
        int height = getHeight();

        int barCount = mBytes.length / 2;
        float barWidth = (float) width / (float) barCount;

        for (int i = 0; i < barCount; i++) {
            int bytePosition = i * 2;
            int value = mBytes[bytePosition];
            int barHeight = (value + 128) * height / 256;
            int top = height - barHeight;

            // 🎨 Rainbow color logic
            float hue = (i * 360f) / barCount;
            mPaint.setColor(Color.HSVToColor(new float[]{hue, 1f, 1f}));

            float left = i * barWidth;
            float right = left + barWidth;

            // 🟩 Draw rounded bars
            canvas.drawRoundRect(left, top, right, height, 8f, 8f, mPaint);
        }
    }
}
