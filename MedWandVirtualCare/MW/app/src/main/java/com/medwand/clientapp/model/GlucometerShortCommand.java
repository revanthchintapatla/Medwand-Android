package com.medwand.clientapp.model;

/**
 * Created by Yadrian Serrano Garcia on 11/12/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public enum GlucometerShortCommand {
    GET_NUMBER_OF_RECORDS( (byte) 0x01),
    GET_RECORD((byte)38),
    GET_CURRENT_TIME((byte)0x04),
    SET_CURRENT_TIME((byte)0x05),
    GET_DEVICE_ID((byte)0x0C),;

    private byte command;
    GlucometerShortCommand(byte byteCommand) {
        this.command = byteCommand;
    }

    public static GlucometerShortCommand find(byte byteCommand){
        for(GlucometerShortCommand typeCommand : GlucometerShortCommand.values()){
            if(typeCommand.getByte() == byteCommand)
                return typeCommand;
        }

        return null;
    }

    public byte getByte() {
        return command;
    }
}
