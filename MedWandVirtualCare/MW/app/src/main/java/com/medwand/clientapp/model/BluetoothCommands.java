package com.medwand.clientapp.model;

/**
 * Created by Yadrian Serrano Garcia on 2/8/23
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public enum BluetoothCommands {
    SET_CURRENT_TIME(new byte[]{ /* TODO */ }),
    TURN_OFF_DEVICE(new byte[]{(byte)81, (byte)80, (byte)0, (byte)0, (byte)0, (byte)0, (byte)163, (byte)68}),
    GET_NUMBER_OF_RECORDS(new byte[]{(byte)81, (byte)43, (byte)0, (byte)0, (byte)0, (byte)0, (byte)163, (byte)31}),
    CLEAR_ALL_MEMORY(new byte[]{ (byte)0x52, (byte) 0x1, (byte) 0x00, (byte) 0x00, 0x00}),
    GET_MODEL_NUMBER(new byte[]{81, (byte)(0x24), 0, 0, 0, 0, (byte)163}),
    GET_SERIAL_NUMBER_1(new byte[]{(byte)81, (byte)0x27, (byte)0, (byte)0, (byte)0, (byte)0, (byte)163, (byte)27}),
    GET_SERIAL_NUMBER_2(new byte[]{(byte)81, (byte)0x28, (byte)0, (byte)0, (byte)0, (byte)0, (byte)163, (byte)28})
    ;

    private byte[] bytes;
    BluetoothCommands(byte[] bytes) {
        this.bytes = bytes;
    }

    public byte[] getBytes() {
        return bytes;
    }

}
