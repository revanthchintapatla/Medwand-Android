package com.medwand.clientapp.model;

/**
 * Created by Yadrian Serrano Garcia on 1/17/23
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class DeviceInformation {
    public String deviceName;
    public String deviceModel;
    public String deviceSerialNumber;
    public String deviceFirmware;
    public String deviceSensorId;

    public DeviceInformation(){
        this.deviceName = "Manual Entry";
        this.deviceModel = "--";
        this.deviceSerialNumber = "MedWand App";
        this.deviceFirmware = "--";
        this.deviceSensorId = "--";
    }

    public DeviceInformation(String deviceName, String deviceModel, String deviceSerialNumber, String deviceFirmware, String deviceSensorId) {
        this.deviceName = deviceName;
        this.deviceModel = deviceModel;
        this.deviceSerialNumber = deviceSerialNumber;
        this.deviceFirmware = deviceFirmware;
        this.deviceSensorId = deviceSensorId;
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

    public String getDeviceSerialNumber() {
        return deviceSerialNumber;
    }

    public void setDeviceSerialNumber(String deviceSerialNumber) {
        this.deviceSerialNumber = deviceSerialNumber;
    }

    public String getDeviceFirmware() {
        return deviceFirmware;
    }

    public void setDeviceFirmware(String deviceFirmware) {
        this.deviceFirmware = deviceFirmware;
    }

    public String getDeviceSensorId() {
        return deviceSensorId;
    }

    public void setDeviceSensorId(String deviceSensorId) {
        this.deviceSensorId = deviceSensorId;
    }

    @Override
    public String toString() {
        return "DeviceInformation{" +
                "deviceName='" + deviceName + '\'' +
                ", deviceModel='" + deviceModel + '\'' +
                ", deviceSerialNumber='" + deviceSerialNumber + '\'' +
                ", deviceFirmware='" + deviceFirmware + '\'' +
                ", deviceSensorId='" + deviceSensorId + '\'' +
                '}';
    }
}
