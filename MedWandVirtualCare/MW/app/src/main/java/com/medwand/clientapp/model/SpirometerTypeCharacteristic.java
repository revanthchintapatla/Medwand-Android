package com.medwand.clientapp.model;

import java.util.UUID;

/**
 * Created by Yadrian Serrano Garcia on 11/17/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public enum SpirometerTypeCharacteristic {
    NOTIFY_READ_WRITE ("0000ffe1-0000-1000-8000-00805f9b34fb", -2),
    ;

    private final String name;
    private final int format;

    SpirometerTypeCharacteristic(String name, int format){
        this.name = name;
        this.format = format;
    }

    public static SpirometerTypeCharacteristic findByUuid(UUID uuid){
        for(SpirometerTypeCharacteristic typeCharacteristic : SpirometerTypeCharacteristic.values()){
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
