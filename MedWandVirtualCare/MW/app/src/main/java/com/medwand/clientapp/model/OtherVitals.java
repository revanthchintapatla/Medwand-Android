package com.medwand.clientapp.model;

/**
 * Created by Yadrian Serrano Garcia on 6/17/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class OtherVitals {
    private Integer bloodPressureSystolic;
    private Integer bloodPressureDiastolic;
    private Integer glucoseLevel;
    private Integer spirometerPEF;
    private Float spirometerFEV1;
    private Integer heightFt;
    private Integer heightIn;
    private Double weight;
    private Float spirometerFVC;
    private boolean isWeightUnitKg;
    private boolean isHeightUnitCm;
    private Float height;
    private Float respiratoryRate;
    private boolean storedPainLevel;
    private boolean isNumericalScale;
    private int numericalValue;
    private int breathingValue;
    private int vocalizationValue;
    private int facialValue;
    private int bodyValue;
    private int consolabilityValue;
    private Float waistSize;
    private boolean isWaistSizeUnitCm;
    private Integer gttInitial;
    private Integer gtt1Hour;
    private Integer gtt2Hour;
    private Integer gtt3Hour;
    private Integer cholesterolHdl;
    private Integer cholesterolLdl;
    private Integer cholesterolTotal;
    private String labNotes;

    public OtherVitals() {
    }

    public OtherVitals(int bloodPressureSystolic, int bloodPressureDiastolic, int glucoseLevel, int spirometerPEF, float spirometerFEV1, int heightFt, int heightIn, double weight, float spirometerFVC) {
        this.bloodPressureSystolic = bloodPressureSystolic;
        this.bloodPressureDiastolic = bloodPressureDiastolic;
        this.glucoseLevel = glucoseLevel;
        this.spirometerPEF = spirometerPEF;
        this.spirometerFEV1 = spirometerFEV1;
        this.heightFt = heightFt;
        this.heightIn = heightIn;
        this.weight = weight;
        this.spirometerFVC = spirometerFVC;
    }

    public OtherVitals(int bloodPressureSystolic, int bloodPressureDiastolic, int glucoseLevel, int spirometerPEF, float spirometerFEV1, int heightFt, int heightIn, double weight, float spirometerFVC, boolean isWeightUnitKg) {
        this.bloodPressureSystolic = bloodPressureSystolic;
        this.bloodPressureDiastolic = bloodPressureDiastolic;
        this.glucoseLevel = glucoseLevel;
        this.spirometerPEF = spirometerPEF;
        this.spirometerFEV1 = spirometerFEV1;
        this.heightFt = heightFt;
        this.heightIn = heightIn;
        this.weight = weight;
        this.spirometerFVC = spirometerFVC;
        this.isWeightUnitKg = isWeightUnitKg;
    }

    public OtherVitals(int bloodPressureSystolic, int bloodPressureDiastolic, int glucoseLevel, int spirometerPEF, float spirometerFEV1, int heightFt, int heightIn, double weight, float spirometerFVC, boolean isWeightUnitKg, float height, float respiratoryRate) {
        this.bloodPressureSystolic = bloodPressureSystolic;
        this.bloodPressureDiastolic = bloodPressureDiastolic;
        this.glucoseLevel = glucoseLevel;
        this.spirometerPEF = spirometerPEF;
        this.spirometerFEV1 = spirometerFEV1;
        this.heightFt = heightFt;
        this.heightIn = heightIn;
        this.weight = weight;
        this.spirometerFVC = spirometerFVC;
        this.isWeightUnitKg = isWeightUnitKg;
        this.height = height;
        this.respiratoryRate = respiratoryRate;
    }

    public OtherVitals(int bloodPressureSystolic, int bloodPressureDiastolic, int glucoseLevel, int spirometerPEF, float spirometerFEV1, int heightFt, int heightIn, double weight, float spirometerFVC, boolean isWeightUnitKg, boolean isHeightUnitCm, float height, float respiratoryRate, boolean storedPainLevel, boolean isNumericalScale, int numericalValue, int breathingValue, int vocalizationValue, int facialValue, int bodyValue, int consolabilityValue) {
        this.bloodPressureSystolic = bloodPressureSystolic;
        this.bloodPressureDiastolic = bloodPressureDiastolic;
        this.glucoseLevel = glucoseLevel;
        this.spirometerPEF = spirometerPEF;
        this.spirometerFEV1 = spirometerFEV1;
        this.heightFt = heightFt;
        this.heightIn = heightIn;
        this.weight = weight;
        this.spirometerFVC = spirometerFVC;
        this.isWeightUnitKg = isWeightUnitKg;
        this.isHeightUnitCm = isHeightUnitCm;
        this.height = height;
        this.respiratoryRate = respiratoryRate;
        this.storedPainLevel = storedPainLevel;
        this.isNumericalScale = isNumericalScale;
        this.numericalValue = numericalValue;
        this.breathingValue = breathingValue;
        this.vocalizationValue = vocalizationValue;
        this.facialValue = facialValue;
        this.bodyValue = bodyValue;
        this.consolabilityValue = consolabilityValue;
    }

    public Integer getBloodPressureSystolic() {
        return bloodPressureSystolic;
    }

    public void setBloodPressureSystolic(Integer bloodPressureSystolic) {
        this.bloodPressureSystolic = bloodPressureSystolic;
    }

    public Integer getBloodPressureDiastolic() {
        return bloodPressureDiastolic;
    }

    public void setBloodPressureDiastolic(Integer bloodPressureDiastolic) {
        this.bloodPressureDiastolic = bloodPressureDiastolic;
    }

    public Integer getGlucoseLevel() {
        return glucoseLevel;
    }

    public void setGlucoseLevel(Integer glucoseLevel) {
        this.glucoseLevel = glucoseLevel;
    }

    public Integer getSpirometerPEF() {
        return spirometerPEF;
    }

    public void setSpirometerPEF(Integer spirometerPEF) {
        this.spirometerPEF = spirometerPEF;
    }

    public Float getSpirometerFEV1() {
        return spirometerFEV1;
    }

    public void setSpirometerFEV1(Float spirometerFEV1) {
        this.spirometerFEV1 = spirometerFEV1;
    }

    public Integer getHeightFt() {
        return heightFt;
    }

    public void setHeightFt(Integer heightFt) {
        this.heightFt = heightFt;
    }

    public Integer getHeightIn() {
        return heightIn;
    }

    public void setHeightIn(Integer heightIn) {
        this.heightIn = heightIn;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public Float getSpirometerFVC() {
        return spirometerFVC;
    }

    public void setSpirometerFVC(Float spirometerFVC) {
        this.spirometerFVC = spirometerFVC;
    }

    public boolean isWeightUnitKg() {
        return isWeightUnitKg;
    }

    public void setWeightUnitKg(boolean weightUnitKg) {
        isWeightUnitKg = weightUnitKg;
    }

    public Float getHeight() {
        return height;
    }

    public void setHeight(Float height) {
        this.height = height;
    }

    public Float getRespiratoryRate() {
        return respiratoryRate;
    }

    public void setRespiratoryRate(Float respiratoryRate) {
        this.respiratoryRate = respiratoryRate;
    }

    public boolean isHeightUnitCm() {
        return isHeightUnitCm;
    }

    public void setHeightUnitCm(boolean heightUnitCm) {
        isHeightUnitCm = heightUnitCm;
    }


    public boolean isNumericalScale() {
        return isNumericalScale;
    }

    public void setNumericalScale(boolean numericalScale) {
        isNumericalScale = numericalScale;
    }


    public boolean isStoredPainLevel() {
        return storedPainLevel;
    }

    public void setStoredPainLevel(boolean storedPainLevel) {
        this.storedPainLevel = storedPainLevel;
    }

    public int getNumericalValue() {
        return numericalValue;
    }

    public void setNumericalValue(int numericalValue) {
        this.numericalValue = numericalValue;
    }

    public int getNoneNumericalValue(){
        return getBreathingValue() + getVocalizationValue() + getFacialValue() + getBodyValue() + getConsolabilityValue();
    }

    public int getBreathingValue() {
        return breathingValue;
    }

    public void setBreathingValue(int breathingValue) {
        this.breathingValue = breathingValue;
    }

    public int getVocalizationValue() {
        return vocalizationValue;
    }

    public void setVocalizationValue(int vocalizationValue) {
        this.vocalizationValue = vocalizationValue;
    }

    public int getFacialValue() {
        return facialValue;
    }

    public void setFacialValue(int facialValue) {
        this.facialValue = facialValue;
    }

    public int getBodyValue() {
        return bodyValue;
    }

    public void setBodyValue(int bodyValue) {
        this.bodyValue = bodyValue;
    }

    public int getConsolabilityValue() {
        return consolabilityValue;
    }

    public void setConsolabilityValue(int consolabilityValue) {
        this.consolabilityValue = consolabilityValue;
    }

    public Float getWaistSize() { return waistSize; }
    public void setWaistSize(Float waistSize) {this.waistSize = waistSize;}
    public boolean isWaistSizeUnitCm() { return isWaistSizeUnitCm; }
    public void setWaistSizeUnitCm(boolean waistSizeUnitCm) { this.isWaistSizeUnitCm = waistSizeUnitCm; }

    public Integer getGttInitial() { return gttInitial; }
    public Integer getGtt1Hour() { return gtt1Hour; }
    public Integer getGtt2Hour() { return gtt2Hour; }
    public Integer getGtt3Hour() { return gtt3Hour; }
    public void setGttInitial(Integer gttInitial) { this.gttInitial = gttInitial; }
    public void setGtt1Hour(Integer gtt1Hour) { this.gtt1Hour = gtt1Hour; }
    public void setGtt2Hour(Integer gtt2Hour) { this.gtt2Hour = gtt2Hour; }
    public void setGtt3Hour(Integer gtt3Hour) { this.gtt3Hour = gtt3Hour; }

    public Integer getCholesterolHdl() { return cholesterolHdl; }
    public Integer getCholesterolLdl() { return cholesterolLdl; }
    public Integer getCholesterolTotal() { return cholesterolTotal; }
    public void setCholesterolHdl(Integer cholesterolHdl) { this.cholesterolHdl = cholesterolHdl; }
    public void setCholesterolLdl(Integer cholesterolLdl) { this.cholesterolLdl = cholesterolLdl; }
    public void setCholesterolTotal(Integer cholesterolTotal) { this.cholesterolTotal = cholesterolTotal; }

    public String getLabNotes() { return labNotes; }
    public void setLabNotes(String labNotes) { this.labNotes = labNotes; }
}
