package com.medwand.clientapp.model;

import java.util.UUID;

/**
 * Created by Yadrian Serrano Garcia on 11/4/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public enum BLETypeServiceGlucometer {

//    SEND_DEVICE_INFO ("00001800-0000-1000-8000-00805f9b34fb"),

//    SEND_COMMANDS_SERVICE ("0000ffe5-0000-1000-8000-00805f9b34fb"),
//    NOTIFY_SERVICE ("0000ffe0-0000-1000-8000-00805f9b34fb")
    DEVICE_NAME_SERVICE ("00001800-0000-1000-8000-00805f9b34fb"),
    DEVICE_INFORMATION ("0000180a-0000-1000-8000-00805f9b34fb"),
    NOTIFY_SERVICE ("00001808-0000-1000-8000-00805f9b34fb"),
    CUSTOM_SERVICE ("00001523-1212-efde-1523-785feabcd123")
    ;

    private final String name;

    BLETypeServiceGlucometer(String name){
        this.name = name;
    }

    public UUID getUuid(){
        return UUID.fromString(this.name);
    }

    public static boolean containsUuid(UUID uuid){
        for(BLETypeServiceGlucometer typeService : BLETypeServiceGlucometer.values()){
            if(uuid.compareTo(typeService.getUuid()) == 0)
                return true;
        }

        return false;
    }
}
