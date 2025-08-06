package com.medwand.clientapp.model;

import java.util.UUID;

/**
 * Created by Yadrian Serrano Garcia on 11/3/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public enum BLETypeService {

    DEVICE_NAME_SERVICE ("00001800-0000-1000-8000-00805f9b34fb"),
    DEVICE_INFORMATION_SERVICE ("0000180a-0000-1000-8000-00805f9b34fb"),
    WEIGHT_SCALE_SERVICE ("0000181d-0000-1000-8000-00805f9b34fb"),
    DEVICE_BATTERY_SERVICE ("0000180f-0000-1000-8000-00805f9b34fb"),
    CUSTOM_WRITE_SERVICE ("00001523-1212-efde-1523-785feabcd123"),
    OMRON_BLOOD_PRESSURE_SERVICE("00001810-0000-1000-8000-00805f9b34fb");

    private final String name;

    BLETypeService(String name){
        this.name = name;
    }

    public UUID getUuid(){
        return UUID.fromString(this.name);
    }

    public static boolean containsUuid(UUID uuid){
        for(BLETypeService typeService : BLETypeService.values()){
            if(uuid.compareTo(typeService.getUuid()) == 0)
                return true;
        }

        return false;
    }
}
