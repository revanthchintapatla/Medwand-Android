package com.medwand.clientapp.model;

import java.util.UUID;

/**
 * Created by Yadrian Serrano Garcia on 11/17/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public enum  BLETypeServiceSpirometer {
    DEVICE_INFORMATION ("0000180a-0000-1000-8000-00805f9b34fb"),
    GENERIC_SERVICE ("00001801-0000-1000-8000-00805f9b34fb"),
    MAIN_SERVICE ("0000ffe0-0000-1000-8000-00805f9b34fb");

    private final String name;

    BLETypeServiceSpirometer(String name){
        this.name = name;
    }

    public UUID getUuid(){
        return UUID.fromString(this.name);
    }

    public static boolean containsUuid(UUID uuid){
        for(BLETypeServiceSpirometer typeService : BLETypeServiceSpirometer.values()){
            if(uuid.compareTo(typeService.getUuid()) == 0)
                return true;
        }

        return false;
    }
}
