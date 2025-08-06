package com.medwand.clientapp.model;

/**
 * Created by Yadrian Serrano Garcia on 1/10/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public enum BleSensorConnectionStatus {
    DISCOVERING,
    CONNECTED,
    DONE,
    DISCONNECTING,
    DISCONNECTED;

    public String getNaming(){
        switch (this){
            case DISCOVERING:
                return "Connecting";
            case CONNECTED:
                return "Reading";
            case DONE:
                return "Connected";
            case DISCONNECTING:
                return "Disconnecting";
            case DISCONNECTED:
                return "Device Not Connected";
        }

        return "";
    }
}
