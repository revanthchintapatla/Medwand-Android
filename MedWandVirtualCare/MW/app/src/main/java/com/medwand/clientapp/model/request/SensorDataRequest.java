package com.medwand.clientapp.model.request;

/**
 * Created by Yadrian Serrano Garcia on 12/18/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class SensorDataRequest {
    private String examId;
    private float temperatureF;
    private int spo2;
    private int pulseRate;
    private int bloodPressureSystolic;
    private int bloodPressureDiastolic;
    private int bloodGlucose;
    private int spirometerPef;
    private float spirometerFev1;
    private float spirometerFvc;
    private double weightLbs;
    private String notesForDoctor;
    private String notesForPatient;

    public SensorDataRequest() {
    }

    public SensorDataRequest(String examId, float temperatureF, int spo2, int pulseRate, int bloodPressureSystolic, int bloodPressureDiastolic, int bloodGlucose, int spirometerPef, float spirometerFev1, float spirometerFvc, double weightLbs, String notesForDoctor, String notesForPatient) {
        this.examId = examId;
        this.temperatureF = temperatureF;
        this.spo2 = spo2;
        this.pulseRate = pulseRate;
        this.bloodPressureSystolic = bloodPressureSystolic;
        this.bloodPressureDiastolic = bloodPressureDiastolic;
        this.bloodGlucose = bloodGlucose;
        this.spirometerPef = spirometerPef;
        this.spirometerFev1 = spirometerFev1;
        this.spirometerFvc = spirometerFvc;
        this.weightLbs = weightLbs;
        this.notesForDoctor = notesForDoctor;
        this.notesForPatient = notesForPatient;
    }

    public String getExamId() {
        return examId;
    }

    public void setExamId(String examId) {
        this.examId = examId;
    }

    public float getTemperatureF() {
        return temperatureF;
    }

    public void setTemperatureF(float temperatureF) {
        this.temperatureF = temperatureF;
    }

    public int getSpo2() {
        return spo2;
    }

    public void setSpo2(int spo2) {
        this.spo2 = spo2;
    }

    public int getPulseRate() {
        return pulseRate;
    }

    public void setPulseRate(int pulseRate) {
        this.pulseRate = pulseRate;
    }

    public int getBloodPressureSystolic() {
        return bloodPressureSystolic;
    }

    public void setBloodPressureSystolic(int bloodPressureSystolic) {
        this.bloodPressureSystolic = bloodPressureSystolic;
    }

    public int getBloodPressureDiastolic() {
        return bloodPressureDiastolic;
    }

    public void setBloodPressureDiastolic(int bloodPressureDiastolic) {
        this.bloodPressureDiastolic = bloodPressureDiastolic;
    }

    public int getBloodGlucose() {
        return bloodGlucose;
    }

    public void setBloodGlucose(int bloodGlucose) {
        this.bloodGlucose = bloodGlucose;
    }

    public int getSpirometerPef() {
        return spirometerPef;
    }

    public void setSpirometerPef(int spirometerPef) {
        this.spirometerPef = spirometerPef;
    }

    public float getSpirometerFev1() {
        return spirometerFev1;
    }

    public void setSpirometerFev1(float spirometerFev1) {
        this.spirometerFev1 = spirometerFev1;
    }

    public float getSpirometerFvc() {
        return spirometerFvc;
    }

    public void setSpirometerFvc(float spirometerFvc) {
        this.spirometerFvc = spirometerFvc;
    }

    public double getWeightLbs() {
        return weightLbs;
    }

    public void setWeightLbs(double weightLbs) {
        this.weightLbs = weightLbs;
    }

    public String getNotesForDoctor() {
        return notesForDoctor;
    }

    public void setNotesForDoctor(String notesForDoctor) {
        this.notesForDoctor = notesForDoctor;
    }

    public String getNotesForPatient() {
        return notesForPatient;
    }

    public void setNotesForPatient(String notesForPatient) {
        this.notesForPatient = notesForPatient;
    }
}
