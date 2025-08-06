package com.medwand.clientapp.model;

/**
 * Created by Yadrian Serrano Garcia on 9/23/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class SDKTestExport {
    private String ExamId;
    private boolean IsRemote;
    private String SiteName;
    private String SubjectIdNumber;
    private String StartDateUtc;
    private String EndDateUtc;
    private String AppVersion;
    private String MedwandFirmwareVersion;
    private String MedwandDeviceUdi;
    private String MedwandDeviceId;
    private String MedwandGeneration;
    private String StethoscopeDeviceId;
    private String CameraDeviceId;
    private String TemperatureScale;
    private double Temperature;
    private double Spo2;
    private double PulseRate;
    private String MeasurementScale;
    private double BloodPressureSystolic;
    private double BloodPressureDiastolic;
    private double BloodGlucose;
    private double SpirometerPFV;
    private double SpirometerTVE;
    private double HeightPrimary;
    private double HeightSecondary;
    private double WeightPrimary;
    private SDKTestCaptures[] StethoscopeRecordings;
    private SDKTestCaptures[] CameraCaptures;

    public SDKTestExport() {
    }

    public SDKTestExport(String examId, boolean isRemote, String siteName, String subjectIdNumber, String startDateUtc, String endDateUtc, String appVersion, String medwandFirmwareVersion, String medwandDeviceUdi, String medwandDeviceId, String medwandGeneration, String stethoscopeDeviceId, String cameraDeviceId, String temperatureScale, double temperatureF, double spo2, double pulseRate, String measurementScale, double bloodPressureSystolic, double bloodPressureDiastolic, double bloodGlucose, double spirometerPFV, double spirometerTVE, double heightPrimary, double heightSecondary, double weightPrimary, SDKTestCaptures[] stethoscopeRecordings, SDKTestCaptures[] cameraCaptures, SDKTestCaptures[] ecgCaptures) {
        ExamId = examId;
        IsRemote = isRemote;
        SiteName = siteName;
        SubjectIdNumber = subjectIdNumber;
        StartDateUtc = startDateUtc;
        EndDateUtc = endDateUtc;
        AppVersion = appVersion;
        MedwandFirmwareVersion = medwandFirmwareVersion;
        MedwandDeviceUdi = medwandDeviceUdi;
        MedwandDeviceId = medwandDeviceId;
        MedwandGeneration = medwandGeneration;
        StethoscopeDeviceId = stethoscopeDeviceId;
        CameraDeviceId = cameraDeviceId;
        TemperatureScale = temperatureScale;
        Temperature = temperatureF;
        Spo2 = spo2;
        PulseRate = pulseRate;
        MeasurementScale = measurementScale;
        BloodPressureSystolic = bloodPressureSystolic;
        BloodPressureDiastolic = bloodPressureDiastolic;
        BloodGlucose = bloodGlucose;
        SpirometerPFV = spirometerPFV;
        SpirometerTVE = spirometerTVE;
        HeightPrimary = heightPrimary;
        HeightSecondary = heightSecondary;
        WeightPrimary = weightPrimary;
        StethoscopeRecordings = stethoscopeRecordings;
        CameraCaptures = cameraCaptures;
    }

    public String getExamId() {
        return ExamId;
    }

    public void setExamId(String examId) {
        ExamId = examId;
    }

    public boolean isRemote() {
        return IsRemote;
    }

    public void setRemote(boolean remote) {
        IsRemote = remote;
    }

    public String getSiteName() {
        return SiteName;
    }

    public void setSiteName(String siteName) {
        SiteName = siteName;
    }

    public String getSubjectIdNumber() {
        return SubjectIdNumber;
    }

    public void setSubjectIdNumber(String subjectIdNumber) {
        SubjectIdNumber = subjectIdNumber;
    }

    public String getStartDateUtc() {
        return StartDateUtc;
    }

    public void setStartDateUtc(String startDateUtc) {
        StartDateUtc = startDateUtc;
    }

    public String getEndDateUtc() {
        return EndDateUtc;
    }

    public void setEndDateUtc(String endDateUtc) {
        EndDateUtc = endDateUtc;
    }

    public String getAppVersion() {
        return AppVersion;
    }

    public void setAppVersion(String appVersion) {
        AppVersion = appVersion;
    }

    public String getMedwandFirmwareVersion() {
        return MedwandFirmwareVersion;
    }

    public void setMedwandFirmwareVersion(String medwandFirmwareVersion) {
        MedwandFirmwareVersion = medwandFirmwareVersion;
    }

    public String getMedwandDeviceUdi() {
        return MedwandDeviceUdi;
    }

    public void setMedwandDeviceUdi(String medwandDeviceUdi) {
        MedwandDeviceUdi = medwandDeviceUdi;
    }

    public String getMedwandDeviceId() {
        return MedwandDeviceId;
    }

    public void setMedwandDeviceId(String medwandDeviceId) {
        MedwandDeviceId = medwandDeviceId;
    }

    public String getMedwandGeneration() {
        return MedwandGeneration;
    }

    public void setMedwandGeneration(String medwandGeneration) {
        MedwandGeneration = medwandGeneration;
    }

    public String getStethoscopeDeviceId() {
        return StethoscopeDeviceId;
    }

    public void setStethoscopeDeviceId(String stethoscopeDeviceId) {
        StethoscopeDeviceId = stethoscopeDeviceId;
    }

    public String getCameraDeviceId() {
        return CameraDeviceId;
    }

    public void setCameraDeviceId(String cameraDeviceId) {
        CameraDeviceId = cameraDeviceId;
    }

    public String getTemperatureScale() {
        return TemperatureScale;
    }

    public void setTemperatureScale(String temperatureScale) {
        TemperatureScale = temperatureScale;
    }

    public double getTemperature() {
        return Temperature;
    }

    public void setTemperature(double temperature) {
        Temperature = temperature;
    }

    public double getSpo2() {
        return Spo2;
    }

    public void setSpo2(double spo2) {
        Spo2 = spo2;
    }

    public double getPulseRate() {
        return PulseRate;
    }

    public void setPulseRate(double pulseRate) {
        PulseRate = pulseRate;
    }

    public String getMeasurementScale() {
        return MeasurementScale;
    }

    public void setMeasurementScale(String measurementScale) {
        MeasurementScale = measurementScale;
    }

    public double getBloodPressureSystolic() {
        return BloodPressureSystolic;
    }

    public void setBloodPressureSystolic(double bloodPressureSystolic) {
        BloodPressureSystolic = bloodPressureSystolic;
    }

    public double getBloodPressureDiastolic() {
        return BloodPressureDiastolic;
    }

    public void setBloodPressureDiastolic(double bloodPressureDiastolic) {
        BloodPressureDiastolic = bloodPressureDiastolic;
    }

    public double getBloodGlucose() {
        return BloodGlucose;
    }

    public void setBloodGlucose(double bloodGlucose) {
        BloodGlucose = bloodGlucose;
    }

    public double getSpirometerPFV() {
        return SpirometerPFV;
    }

    public void setSpirometerPFV(double spirometerPFV) {
        SpirometerPFV = spirometerPFV;
    }

    public double getSpirometerTVE() {
        return SpirometerTVE;
    }

    public void setSpirometerTVE(double spirometerTVE) {
        SpirometerTVE = spirometerTVE;
    }

    public double getHeightPrimary() {
        return HeightPrimary;
    }

    public void setHeightPrimary(double heightPrimary) {
        HeightPrimary = heightPrimary;
    }

    public double getHeightSecondary() {
        return HeightSecondary;
    }

    public void setHeightSecondary(double heightSecondary) {
        HeightSecondary = heightSecondary;
    }

    public double getWeightPrimary() {
        return WeightPrimary;
    }

    public void setWeightPrimary(double weightPrimary) {
        WeightPrimary = weightPrimary;
    }

    public SDKTestCaptures[] getStethoscopeRecordings() {
        return StethoscopeRecordings;
    }

    public void setStethoscopeRecordings(SDKTestCaptures[] stethoscopeRecordings) {
        StethoscopeRecordings = stethoscopeRecordings;
    }

    public SDKTestCaptures[] getCameraCaptures() {
        return CameraCaptures;
    }

    public void setCameraCaptures(SDKTestCaptures[] cameraCaptures) {
        CameraCaptures = cameraCaptures;
    }
}
