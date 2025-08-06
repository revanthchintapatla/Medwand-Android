package com.medwand.clientapp.model.ihealth;

/**
 * Created by Yadrian Serrano Garcia on 6/8/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class BloodPressureOfflineData {
    private String time;
    private int sys;
    private int dia;
    private int heartRate;
    private int startAngle;
    private int measureAngleChange;
    private boolean arrhythmia;
    private boolean hsd;
    private int chooseHand;
    private String dataID;

    public BloodPressureOfflineData() {
    }

    public BloodPressureOfflineData(String time, int sys, int dia, int heartRate, int startAngle, int measureAngleChange, boolean arrhythmia, boolean hsd, int chooseHand, String dataID) {
        this.time = time;
        this.sys = sys;
        this.dia = dia;
        this.heartRate = heartRate;
        this.startAngle = startAngle;
        this.measureAngleChange = measureAngleChange;
        this.arrhythmia = arrhythmia;
        this.hsd = hsd;
        this.chooseHand = chooseHand;
        this.dataID = dataID;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public int getSys() {
        return sys;
    }

    public void setSys(int sys) {
        this.sys = sys;
    }

    public int getDia() {
        return dia;
    }

    public void setDia(int dia) {
        this.dia = dia;
    }

    public int getHeartRate() {
        return heartRate;
    }

    public void setHeartRate(int heartRate) {
        this.heartRate = heartRate;
    }

    public int getStartAngle() {
        return startAngle;
    }

    public void setStartAngle(int startAngle) {
        this.startAngle = startAngle;
    }

    public int getMeasureAngleChange() {
        return measureAngleChange;
    }

    public void setMeasureAngleChange(int measureAngleChange) {
        this.measureAngleChange = measureAngleChange;
    }

    public boolean isArrhythmia() {
        return arrhythmia;
    }

    public void setArrhythmia(boolean arrhythmia) {
        this.arrhythmia = arrhythmia;
    }

    public boolean isHsd() {
        return hsd;
    }

    public void setHsd(boolean hsd) {
        this.hsd = hsd;
    }

    public int getChooseHand() {
        return chooseHand;
    }

    public void setChooseHand(int chooseHand) {
        this.chooseHand = chooseHand;
    }

    public String getDataID() {
        return dataID;
    }

    public void setDataID(String dataID) {
        this.dataID = dataID;
    }
}
