package com.medwand.clientapp.data;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.medwand.clientapp.model.ExamType;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.model.OtherVitals;
import com.medwand.clientapp.utility.UtilityManager;

import java.util.Timer;
import java.util.TimerTask;

import mw.medwandcomm.MedWandReading;

/**
 * Created by Yadrian Serrano Garcia on 8/27/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class ExamViewModel extends ViewModel {

    private MutableLiveData<MedWandReading> liveDataMedWandReading = new MutableLiveData<>();
    private MutableLiveData<Boolean> liveDataIsStreaming = new MutableLiveData<>();
    private MutableLiveData<Boolean> liveDataIsCelsius = new MutableLiveData<>();
    private MutableLiveData<Boolean> liveDataIsKilograms = new MutableLiveData<>();
    private MutableLiveData<Integer> liveDataTimerCount = new MutableLiveData<>();
    private Timer timer;
    private MutableLiveData<Integer> liveDataCurrentExam = new MutableLiveData<>();
    private MutableLiveData<Boolean> liveDataIsStopping = new MutableLiveData<>();
    private MutableLiveData<OtherVitals> liveDataOtherVitals = new MutableLiveData<>();

    private MutableLiveData<MedWandStatusNaming> liveDataMedWandStatusNaming = new MutableLiveData<>();

    public ExamViewModel() {
        liveDataIsStreaming.setValue(false);
        liveDataIsCelsius.setValue( UtilityManager.examType != ExamType.DEMO_MODE && UtilityManager.examType != ExamType.OFFLINE ? UtilityManager.getMWSettings().isCurrentReadingThermometerScaleIsCelsius() : UtilityManager.getMWSettings().isThermometerScaleIsCelsius());
        liveDataIsKilograms.setValue(UtilityManager.getMWSettings().isCurrentReadingWeightScaleIsKilograms());
        liveDataTimerCount.setValue(0);
        liveDataIsStopping.setValue(false);
//        liveDataMedWandStatusNaming.setValue(MedWandStatusNaming.NO_STARTED);
    }

    public MutableLiveData<MedWandReading> getLiveDataMedWandReading() {
        return liveDataMedWandReading;
    }

    public void setMedWandReading(MedWandReading medWandReading){
        liveDataMedWandReading.postValue(medWandReading);
    }

    public MutableLiveData<OtherVitals> getLiveDataOtherVitals() {
        return liveDataOtherVitals;
    }

    public OtherVitals getOtherVitals(){
        return this.liveDataOtherVitals.getValue();
    }

    public void setOtherVitals(OtherVitals otherVitals) {
        this.liveDataOtherVitals.setValue(otherVitals);
    }

    public MedWandReading getMedWandReading(){
        return this.liveDataMedWandReading.getValue();
    }

    public void setIsStreaming(boolean isStreaming){
        liveDataIsStreaming.setValue(isStreaming);
    }

    public boolean isStreaming(){
        return liveDataIsStreaming.getValue();
    }

    public boolean isCelsius(){
        return liveDataIsCelsius.getValue();
    }

    public boolean isKilograms(){
        return liveDataIsKilograms.getValue();
    }

    public void setIsCelsius(boolean value){
        liveDataIsCelsius.setValue(value);
    }

    public void startTimer(){
        startTimer(60000000);
    }

    public void startTimer(int totalMilliseconds){
        final int TOTAL_SECONDS = totalMilliseconds / 1000;
        if(Boolean.FALSE.equals(liveDataIsStreaming.getValue())) return;
        liveDataTimerCount.setValue(0);

        if(timer != null)
            timer.cancel();

        timer = new Timer();
        timer.schedule(new TimerTask() {
            int counter = 0;
            final Handler handler = new Handler(Looper.getMainLooper());
            @Override
            public void run() {
                counter++;
                if(Boolean.FALSE.equals(liveDataIsStreaming.getValue()) || Boolean.TRUE.equals(liveDataIsStopping.getValue())){
                    timer.cancel();
                    return;
                }
                if(counter <= TOTAL_SECONDS)
                    handler.post(() -> liveDataTimerCount.setValue(counter));
                else timer.cancel();
            }
        },1000,1000);
    }

    public MutableLiveData<Integer> getLiveDataTimerCount() {
        return liveDataTimerCount;
    }

    public MutableLiveData<Integer> getLiveDataCurrentExam() {
        return liveDataCurrentExam;
    }

    public MutableLiveData<Boolean> getLiveDataIsStopping() {
        return liveDataIsStopping;
    }

    public MutableLiveData<MedWandStatusNaming> getLiveDataMedWandStatusNaming() {
        return liveDataMedWandStatusNaming;
    }

    public void setLiveDataMedWandStatusNaming(MedWandStatusNaming medWandStatusNaming) {
        this.liveDataMedWandStatusNaming.postValue(medWandStatusNaming);
    }

    public MutableLiveData<Boolean> getLiveDataIsKilograms() {
        return liveDataIsKilograms;
    }

    public void setLiveDataIsKilograms(MutableLiveData<Boolean> liveDataIsKilograms) {
        this.liveDataIsKilograms = liveDataIsKilograms;
    }

    public void cleanAllData() {
        liveDataMedWandReading = new MutableLiveData<>();
        liveDataIsStreaming = new MutableLiveData<>();
        liveDataIsCelsius = new MutableLiveData<>();
        liveDataIsKilograms = new MutableLiveData<>();
        liveDataTimerCount = new MutableLiveData<>();
        timer = null;
        liveDataCurrentExam = new MutableLiveData<>();
        liveDataIsStopping = new MutableLiveData<>();
        liveDataOtherVitals = new MutableLiveData<>();
    }
}
