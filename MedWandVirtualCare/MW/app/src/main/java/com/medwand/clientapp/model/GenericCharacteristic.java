package com.medwand.clientapp.model;

/**
 * Created by Yadrian Serrano Garcia on 11/4/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class GenericCharacteristic<C, T> {
    private C typeCharacteristic;
    private T value;
    private DeviceInformation deviceInformation;

    public GenericCharacteristic(C typeCharacteristic, T value) {
        this.typeCharacteristic = typeCharacteristic;
        this.value = value;
    }

    public GenericCharacteristic(C typeCharacteristic, T value, DeviceInformation deviceInformation) {
        this.typeCharacteristic = typeCharacteristic;
        this.value = value;
        this.deviceInformation = deviceInformation;
    }

    public GenericCharacteristic() {
    }

    public C getTypeCharacteristic() {
        return typeCharacteristic;
    }

    public void setTypeCharacteristic(C typeCharacteristic) {
        this.typeCharacteristic = typeCharacteristic;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
    }

    public DeviceInformation getDeviceInformation() {
        return deviceInformation;
    }

    public void setDeviceInformation(DeviceInformation deviceInformation) {
        this.deviceInformation = deviceInformation;
    }
}
