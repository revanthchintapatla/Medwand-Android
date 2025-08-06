package com.medwand.clientapp.model;

import android.bluetooth.BluetoothGattCharacteristic;

import java.util.UUID;

/**
 * Created by Yadrian Serrano Garcia on 11/4/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public enum WeightScaleTypeCharacteristic {

    WRITE ("00001524-1212-efde-1523-785feabcd123", 0), //0 mean the data format is string
    DEVICE_NAME ("00002a00-0000-1000-8000-00805f9b34fb", 0), //0 mean the data format is string
    MANUFACTURER_NAME ("00002a29-0000-1000-8000-00805f9b34fb", 0), //0 mean the data format is string
    MODEL_NUMBER ("00002a24-0000-1000-8000-00805f9b34fb", 0),
    SERIAL_NUMBER ("00002a25-0000-1000-8000-00805f9b34fb", 0),
    FIRMWARE_REVISION ("00002a26-0000-1000-8000-00805f9b34fb", 0),
    SOFTWARE_REVISION ("00002a28-0000-1000-8000-00805f9b34fb", 0),
    SYSTEM_ID ("00002a23-0000-1000-8000-00805f9b34fb", -1), // -1 MEAN hexadecimal

    WEIGHT_MEASUREMENT ("00002a9d-0000-1000-8000-00805f9b34fb", -2), // unknown to me yet

    BATTERY_LEVEL ("00002a19-0000-1000-8000-00805f9b34fb", BluetoothGattCharacteristic.FORMAT_UINT8);

    private final String name;
    private final int format;

    WeightScaleTypeCharacteristic(String name, int format){
        this.name = name;
        this.format = format;
    }

    public static WeightScaleTypeCharacteristic findByUuid(UUID uuid){
        for(WeightScaleTypeCharacteristic typeCharacteristic : WeightScaleTypeCharacteristic.values()){
            if(uuid.compareTo(typeCharacteristic.getUuid()) == 0)
                return typeCharacteristic;
        }

        return null;
    }

    public UUID getUuid(){
        return UUID.fromString(this.name);
    }

    public String getName() {
        return this.name;
    }

    public int getFormat() {
        return this.format;
    }
}
