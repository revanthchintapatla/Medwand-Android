package com.medwand.clientapp.ui.custom;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;

import com.medwand.clientapp.R;

/**
 * Created by Yadrian Serrano Garcia on 11/30/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class MWPlotGraph extends View {
    private int maxX;
    private int maxY;
    private float mValue;
    private Paint linePaint;
    private Paint plotPaint;

    public MWPlotGraph(Context context) {
        super(context);
        initView();
    }

    public MWPlotGraph(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView();
    }

    public MWPlotGraph(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView();
    }

    public MWPlotGraph(Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        initView();
    }

    public void initView(){
        updateMaxValues(1000, 100);


        linePaint = new Paint();
        linePaint.setColor(ResourcesCompat.getColor(getResources(), android.R.color.darker_gray, null));
        linePaint.setStrokeWidth(1);
        linePaint.setAntiAlias(true);

        plotPaint = new Paint();
        plotPaint.setColor(ResourcesCompat.getColor(getResources(), android.R.color.holo_red_dark, null));
        plotPaint.setStrokeWidth(1);
        plotPaint.setAntiAlias(true);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        //Here we assume that the widht and the height will always be equals
        int width = canvas.getWidth();
        int height = canvas.getHeight();

        int totalLine = 10;

        int maxXY = Math.max(maxX, maxY);

        float addX = maxXY / totalLine;
        float addValue = addX * width / maxXY;
        for (int i = 0; i < totalLine; i++) {
            canvas.drawLine(i * addValue, 0, i * addValue, height, linePaint);
        }
        for (int i = 0; i < totalLine; i++) {
            canvas.drawLine(0, i * addValue, width, i * addValue, linePaint);
        }

        float currentMax = 0;
        float x = 0;
        float y = 0;
        float previousX = 0;
        float previousY = 0;
        while(currentMax < maxXY){

            x++;
            y = (float)Math.pow((1.0f/mValue * x), 2);

            canvas.drawLine(previousX * width / maxXY, height - previousY * width / maxXY, x * width / maxXY, height - y * width / maxXY, plotPaint);

            previousX = x;
            previousY = y;
            currentMax = Math.max(x, y);
        }
    }


    public void updateMaxValues(int maxX, int maxY){
        this.maxX = maxX;
        this.maxY = maxY;
        this.mValue = ((float)maxX) / (float)Math.sqrt(maxY);
        invalidate();
    }

}
