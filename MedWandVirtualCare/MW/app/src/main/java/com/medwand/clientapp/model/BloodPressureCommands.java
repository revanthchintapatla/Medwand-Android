package com.medwand.clientapp.model;

/**
 * Created by Yadrian Serrano Garcia on 2/8/23
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public enum BloodPressureCommands {
    TURN_OFF_DEVICE(new byte[]{(byte)81, (byte)80, (byte)0, (byte)0, (byte)0, (byte)0, (byte)163, (byte)68}),
    GET_NUMBER_OF_RECORDS(new byte[]{(byte)81, (byte)43, (byte)0, (byte)0, (byte)0, (byte)0, (byte)163, (byte)31}),
    CLEAR_ALL_MEMORY(new byte[]{ (byte)0x52, (byte) 0x1, (byte) 0x00, (byte) 0x00, 0x00})
    ;

    private byte[] bytes;
    BloodPressureCommands(byte[] bytes) {
        this.bytes = bytes;
    }

    public byte[] getBytes() {
        return bytes;
    }

}
