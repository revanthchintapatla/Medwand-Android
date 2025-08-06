package com.medwand.clientapp.model;

import android.bluetooth.BluetoothGattCharacteristic;

import java.util.UUID;

/**
 * Created by Yadrian Serrano Garcia on 11/4/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public enum BloodPressureTypeCharacteristic {

    MANUFACTURER_NAME ("00002a29-0000-1000-8000-00805f9b34fb", 0), //0 mean the data format is string
    MODEL_NUMBER ("00002a24-0000-1000-8000-00805f9b34fb", 0),
    SERIAL_NUMBER ("00002a25-0000-1000-8000-00805f9b34fb", 0),
    WRITE ("00001524-1212-efde-1523-785feabcd123", -2),
    DEVICE_NAME ("00002a00-0000-1000-8000-00805f9b34fb", 0), //0 mean the data format is string
    FIRMWARE_REVISION ("00002a26-0000-1000-8000-00805f9b34fb", 0),
    SOFTWARE_REVISION ("00002a28-0000-1000-8000-00805f9b34fb", 0),
    SYSTEM_ID ("00002a23-0000-1000-8000-00805f9b34fb", -1), // -1 MEAN hexadecimal

    BLOOD_PRESSURE ("00001524-1212-efde-1523-785feabcd123", -3), // array of byte to be split
    OMRON_BP_MEASUREMENT ("00002a35-0000-1000-8000-00805f9b34fb", -3),

    BATTERY_LEVEL ("00002a19-0000-1000-8000-00805f9b34fb", BluetoothGattCharacteristic.FORMAT_UINT8);

    private final String name;
    private final int format;

    BloodPressureTypeCharacteristic(String name, int format){
        this.name = name;
        this.format = format;
    }

    public static BloodPressureTypeCharacteristic findByUuid(UUID uuid){
        for(BloodPressureTypeCharacteristic typeCharacteristic : BloodPressureTypeCharacteristic.values()){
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
