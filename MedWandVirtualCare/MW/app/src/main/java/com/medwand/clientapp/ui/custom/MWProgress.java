package com.medwand.clientapp.ui.custom;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;

import com.medwand.clientapp.R;

public class MWProgress extends View {

    private Paint paintBackground;
    private Paint paintForeground;
    private int strokeWidth;
    private int percentage;

    public MWProgress(Context context) {
        super(context);
        initView();
    }

    public MWProgress(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView();
    }

    public MWProgress(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView();
    }

    public MWProgress(Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        initView();
    }

    private void initView(){
        strokeWidth = getResources().getDimensionPixelSize(R.dimen.progressStrokeWidth);

        paintBackground = new Paint();
        paintBackground.setColor(ResourcesCompat.getColor(getResources(), android.R.color.white, null));
        paintBackground.setStrokeWidth(strokeWidth);
        paintBackground.setStyle(Paint.Style.STROKE);
        paintBackground.setAlpha(50);

        paintForeground = new Paint();
        paintForeground.setColor(ResourcesCompat.getColor(getResources(), android.R.color.white, null));
        paintForeground.setStrokeWidth(strokeWidth);
        paintForeground.setStyle(Paint.Style.STROKE);
        paintForeground.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float centerX = canvas.getWidth()/2;
        float centerY = canvas.getHeight()/2;

        canvas.drawCircle(centerX, centerY, centerX-strokeWidth, paintBackground);
        canvas.drawArc(strokeWidth, strokeWidth, canvas.getWidth() - strokeWidth , canvas.getHeight() - strokeWidth , -90, percentage * 360 / 100, false, paintForeground);

    }

    public void updatePercentage(int percentage){
        this.percentage = percentage;
        invalidate();
    }
}
