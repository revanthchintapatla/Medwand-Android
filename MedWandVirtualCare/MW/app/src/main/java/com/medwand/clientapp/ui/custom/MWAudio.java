package com.medwand.clientapp.ui.custom;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;

import com.medwand.clientapp.R;
import com.medwand.clientapp.utility.Constants;

import java.util.LinkedList;
import java.util.List;

/**
 * Copyright (c) 2020 MedWand Solutions, Inc
 *
 * @author Created by Yadrian Serrano Garcia on 6/8/20
 */
public class MWAudio extends View {

    private List<Float> listAmplitude;
    private Paint paintBackground;
    private Paint paintAudioSignal;
    private final int MAX_HEIGHT_AMPLITUDE = 40000; //Short.MAX_VALUE;
    private int amplitudeXSeparation = 6;
    private Context context;

    public MWAudio(Context context) {
        super(context);
        initView(context);
    }

    public MWAudio(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        initView(context);
    }

    public MWAudio(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initView(context);
    }

    public MWAudio(Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        initView(context);
    }

    public void initView(Context context){
        this.context = context;
        amplitudeXSeparation = context.getResources().getDimensionPixelSize(R.dimen.audioAmplitudeSeparation);
        listAmplitude = new LinkedList<>();
        paintBackground = new Paint();
        paintBackground.setColor(ResourcesCompat.getColor(getResources(), R.color.mw_audio_background, null));

        paintAudioSignal = new Paint();
        paintAudioSignal.setColor(ResourcesCompat.getColor(getResources(), R.color.mw_audio_signal, null));
        paintAudioSignal.setStrokeWidth(context.getResources().getDimensionPixelSize(R.dimen.audioStrokeWidth));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

//        canvas.drawRect(0, 0, getWidth(), getHeight(), paintBackground);

        drawAudioAmplitude(canvas);
    }

    private void drawAudioAmplitude(Canvas canvas){

        float middle = getHeight()/2;

        float xPos = 0;
        float yPos = middle;

        int maxAmount = getWidth()/amplitudeXSeparation;
        int i = listAmplitude.size() - maxAmount;
        if(i < 0)
            i = 0;

        for (; i < listAmplitude.size(); i++) {
            yPos = (listAmplitude.get(i) * getHeight() / MAX_HEIGHT_AMPLITUDE) /2;
            if(yPos < 0.50f) yPos = 0.50f;
            canvas.drawLine(xPos,  middle - yPos, xPos, middle + yPos, paintAudioSignal);
            xPos += amplitudeXSeparation;
        }
    }

    public void updateAmplitude(float amplitude){
        listAmplitude.add(amplitude);
        invalidate();
    }

    public void cleanAmplitude(int audioStatus){
        listAmplitude = new LinkedList<>();
        setTheme(audioStatus);
    }

    public void setTheme(int audioStatus){
        switch (audioStatus){
            case Constants.START_LISTENING:
                paintAudioSignal.setColor(ResourcesCompat.getColor(getResources(), R.color.mw_audio_signal, null));
                break;
            case Constants.START_PLAYING:
                paintAudioSignal.setColor(ResourcesCompat.getColor(getResources(), R.color.mw_audio_signal_play, null));
                break;
            case Constants.START_RECORDING:
                paintAudioSignal.setColor(ResourcesCompat.getColor(getResources(), R.color.mw_audio_signal_recording, null));
                break;
            default:
                paintAudioSignal.setColor(ResourcesCompat.getColor(getResources(), R.color.mw_audio_signal, null));
        }
    }
}
