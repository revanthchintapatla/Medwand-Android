package com.medwand.clientapp.model;

/**
 * Created by Yadrian Serrano Garcia on 11/4/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class BloodPressureResult {
    private int upperSystolic;
    private int lowerDiastolic;
    private int heartBeat;

    public BloodPressureResult (int upperSystolic, int lowerDiastolic) {
        this.upperSystolic = upperSystolic;
        this.lowerDiastolic = lowerDiastolic;
    }

    public BloodPressureResult(int upperSystolic, int lowerDiastolic, int heartBeat) {
        this.upperSystolic = upperSystolic;
        this.lowerDiastolic = lowerDiastolic;
        this.heartBeat = heartBeat;
    }

    public BloodPressureResult() {
    }

    public int getUpperSystolic() {
        return upperSystolic;
    }

    public void setUpperSystolic(int upperSystolic) {
        this.upperSystolic = upperSystolic;
    }

    public int getLowerDiastolic() {
        return lowerDiastolic;
    }

    public void setLowerDiastolic(int lowerDiastolic) {
        this.lowerDiastolic = lowerDiastolic;
    }

    public int getHeartBeat() {
        return heartBeat;
    }

    public void setHeartBeat(int heartBeat) {
        this.heartBeat = heartBeat;
    }
}
