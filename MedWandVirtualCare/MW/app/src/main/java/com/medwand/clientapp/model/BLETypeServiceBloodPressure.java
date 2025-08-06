package com.medwand.clientapp.model;

import java.util.UUID;

/**
 * Created by Yadrian Serrano Garcia on 11/4/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public enum BLETypeServiceBloodPressure {

    DEVICE_INFORMATION_SERVICE ("0000180a-0000-1000-8000-00805f9b34fb"),
    BLOOD_PRESSURE_SERVICE ("00001810-0000-1000-8000-00805f9b34fb"),
    DEVICE_BATTERY_SERVICE ("0000180f-0000-1000-8000-00805f9b34fb")
    ;

    private final String name;

    BLETypeServiceBloodPressure(String name){
        this.name = name;
    }

    public UUID getUuid(){
        return UUID.fromString(this.name);
    }

    public static boolean containsUuid(UUID uuid){
        for(BLETypeServiceBloodPressure typeService : BLETypeServiceBloodPressure.values()){
            if(uuid.compareTo(typeService.getUuid()) == 0)
                return true;
        }

        return false;
    }
}
