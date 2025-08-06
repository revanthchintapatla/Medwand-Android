package com.medwand.clientapp.model.request;

/**
 * Created by Yadrian Serrano Garcia on 3/23/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class ExamReadingRequest<T> {
    private String examId;
    private int sortOrder;
    private String deviceName;
    private String deviceModel;
    private String deviceSerial;
    private String deviceFirmware;
    private String sensor;
    private String sensorId;
    private String sensorMode;
    private String sensorSettings;
    private T sensorData;
    private String key;

    public ExamReadingRequest() {
    }

    public ExamReadingRequest(String examId, int sortOrder, String deviceName, String deviceModel, String deviceSerial, String deviceFirmware, String sensor, String sensorId, String sensorMode, String sensorSettings, T sensorData) {
        this.examId = examId;
        this.sortOrder = sortOrder;
        this.deviceName = deviceName;
        this.deviceModel = deviceModel;
        this.deviceSerial = deviceSerial;
        this.deviceFirmware = deviceFirmware;
        this.sensor = sensor;
        this.sensorId = sensorId;
        this.sensorMode = sensorMode;
        this.sensorSettings = sensorSettings;
        this.sensorData = sensorData;
    }

    public ExamReadingRequest(String examId, int sortOrder, String deviceName, String deviceModel, String deviceSerial, String deviceFirmware, String sensor, String sensorId, String sensorMode, String sensorSettings, T sensorData, String key) {
        this.examId = examId;
        this.sortOrder = sortOrder;
        this.deviceName = deviceName;
        this.deviceModel = deviceModel;
        this.deviceSerial = deviceSerial;
        this.deviceFirmware = deviceFirmware;
        this.sensor = sensor;
        this.sensorId = sensorId;
        this.sensorMode = sensorMode;
        this.sensorSettings = sensorSettings;
        this.sensorData = sensorData;
        this.key = key;
    }

    public String getExamId() {
        return examId;
    }

    public void setExamId(String examId) {
        this.examId = examId;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getDeviceModel() {
        return deviceModel;
    }

    public void setDeviceModel(String deviceModel) {
        this.deviceModel = deviceModel;
    }

    public String getDeviceSerial() {
        return deviceSerial;
    }

    public void setDeviceSerial(String deviceSerial) {
        this.deviceSerial = deviceSerial;
    }

    public String getDeviceFirmware() {
        return deviceFirmware;
    }

    public void setDeviceFirmware(String deviceFirmware) {
        this.deviceFirmware = deviceFirmware;
    }

    public String getSensor() {
        return sensor;
    }

    public void setSensor(String sensor) {
        this.sensor = sensor;
    }

    public String getSensorId() {
        return sensorId;
    }

    public void setSensorId(String sensorId) {
        this.sensorId = sensorId;
    }

    public String getSensorMode() {
        return sensorMode;
    }

    public void setSensorMode(String sensorMode) {
        this.sensorMode = sensorMode;
    }

    public String getSensorSettings() {
        return sensorSettings;
    }

    public void setSensorSettings(String sensorSettings) {
        this.sensorSettings = sensorSettings;
    }

    public T getSensorData() {
        return sensorData;
    }

    public void setSensorData(T sensorData) {
        this.sensorData = sensorData;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }
}
