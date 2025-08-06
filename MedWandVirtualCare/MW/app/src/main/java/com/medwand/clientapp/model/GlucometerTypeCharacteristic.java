package com.medwand.clientapp.model;

import java.util.UUID;

/**
 * Created by Yadrian Serrano Garcia on 11/4/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public enum GlucometerTypeCharacteristic {

//    MANUFACTURER_NAME ("00002a00-0000-1000-8000-00805f9b34fb", 0), //0 mean the data format is string
    GLUCOSE_MEASUREMENT ("00002a18-0000-1000-8000-00805f9b34fb", -2),
    GLUCOSE_MEASUREMENT_CONTEXT ("00002a34-0000-1000-8000-00805f9b34fb", -2),
    WRITE ("00001524-1212-efde-1523-785feabcd123", -2),
    DEVICE_NAME ("00002a00-0000-1000-8000-00805f9b34fb", 0), //0 mean the data format is string
    MANUFACTURER_NAME ("00002a29-0000-1000-8000-00805f9b34fb", 0), //0 mean the data format is string
    MODEL_NUMBER ("00002a24-0000-1000-8000-00805f9b34fb", 0),
    SERIAL_NUMBER ("00002a25-0000-1000-8000-00805f9b34fb", 0),
    FIRMWARE_REVISION ("00002a26-0000-1000-8000-00805f9b34fb", 0),
    SOFTWARE_REVISION ("00002a28-0000-1000-8000-00805f9b34fb", 0)
//    READ ("0000ffe4-0000-1000-8000-00805f9b34fb", -3) //byte array that needs to be parsed
    ;

    private final String name;
    private final int format;

    GlucometerTypeCharacteristic(String name, int format){
        this.name = name;
        this.format = format;
    }

    public static GlucometerTypeCharacteristic findByUuid(UUID uuid){
        for(GlucometerTypeCharacteristic typeCharacteristic : GlucometerTypeCharacteristic.values()){
            if(uuid.compareTo(typeCharacteristic.getUuid()) == 0)
                return typeCharacteristic;
        }

        return null;
    }

    public static boolean containsUuid(UUID uuid){
        return findByUuid(uuid) != null;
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
