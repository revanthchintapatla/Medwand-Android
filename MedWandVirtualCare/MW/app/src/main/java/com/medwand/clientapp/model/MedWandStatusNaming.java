package com.medwand.clientapp.model;

import android.content.Context;

import com.medwand.clientapp.R;
import com.medwand.clientapp.utility.UtilityManager;

/**
 * Created by Yadrian Serrano Garcia on 3/17/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public enum MedWandStatusNaming {
    CONNECTING,
    CONNECTING_BLE,
    CONNECTING_MANUAL,
    CONNECTED,
    CONNECTED_OSCOPES,
    CONNECTED_OSCOPES_FALSE,
    READING,
    DISCONNECTING,
    NOT_FOUND_WAITING_FOR_USER,
    NOT_FOUND,
    NO_STARTED,
    PERMISSION_REQUESTED,
    PERMISSION_DENIED,
    DEVICE_DISCONNECTED,
    RECORDING,
    SAVING,
    UPDATING_FIRMWARE
    ;

    public String getNaming(){
        Context context = UtilityManager.currentActivity;
        switch (this){
            case CONNECTING:
                return context.getString(R.string.state_connecting);
            case CONNECTING_BLE:
                return context.getString(R.string.state_connecting_ble);
            case CONNECTING_MANUAL:
                return context.getString(R.string.state_connecting_ble);
            case CONNECTED:
                return context.getString(R.string.state_connected);
            case CONNECTED_OSCOPES:
                return context.getString(R.string.state_connected) + " - <FILTER>";
            case READING:
                return context.getString(R.string.state_reading);
            case DISCONNECTING:
                return context.getString(R.string.state_disconnecting);
            case NOT_FOUND_WAITING_FOR_USER:
                return context.getString(R.string.state_device_not_found_waiting_for_user);
            case NOT_FOUND:
                return context.getString(R.string.state_device_not_found);
            case NO_STARTED:
                return "";
            case PERMISSION_REQUESTED:
                return context.getString(R.string.state_waiting_for_permission);
            case PERMISSION_DENIED:
                return context.getString(R.string.state_permission_denied);
            case DEVICE_DISCONNECTED:
                return context.getString(R.string.state_device_not_connected);
            case RECORDING:
                return context.getString(R.string.state_recording);
            case SAVING:
                return context.getString(R.string.please_wait);
            case UPDATING_FIRMWARE:
                return context.getString(R.string.updating_medwand_firmware);
        }

        return "";
    }

    public String getNamingStatus(){
        Context context = UtilityManager.currentActivity;

        switch (this){
            case CONNECTING:
                return context.getString(R.string.state_connecting) + "|false";
            case CONNECTING_BLE:
                return context.getString(R.string.state_connecting_ble) + "|true";
            case CONNECTING_MANUAL:
                return context.getString(R.string.state_connecting_ble) + "|false";
            case CONNECTED:
                return context.getString(R.string.state_connected) + "|true";
            case CONNECTED_OSCOPES:
                return context.getString(R.string.state_connected) +" - <FILTER>|true";//true
            case CONNECTED_OSCOPES_FALSE:
                return context.getString(R.string.state_connected) +" - <FILTER>|false";
            case READING:
                return context.getString(R.string.state_reading) +"|true";
            case DISCONNECTING:
                return context.getString(R.string.state_disconnecting) + "|true";
            case NOT_FOUND_WAITING_FOR_USER:
                return context.getString(R.string.state_device_not_found_waiting_for_user) + "|false";
            case NOT_FOUND:
                return context.getString(R.string.state_device_not_found) + "|false";
            case NO_STARTED:
                return "|false";
            case PERMISSION_REQUESTED:
                return context.getString(R.string.state_waiting_for_permission) + "|false";
            case PERMISSION_DENIED:
                return context.getString(R.string.state_permission_denied) + "|false";
            case DEVICE_DISCONNECTED:
                return context.getString(R.string.state_device_not_connected) + "|false";

            case RECORDING:
                return context.getString(R.string.state_recording) + " - <FILTER>|true";
            case SAVING:
                return context.getString(R.string.please_wait) + "|false";
            case UPDATING_FIRMWARE:
                return context.getString(R.string.updating_medwand_firmware) + "|false";
        }

        return "";
    }

}
