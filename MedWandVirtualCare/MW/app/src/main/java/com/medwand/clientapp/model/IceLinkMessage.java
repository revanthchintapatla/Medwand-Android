package com.medwand.clientapp.model;

/**
 * Created by Yadrian Serrano Garcia on 11/3/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class IceLinkMessage {
    private String userName;
    private String textMsg;

    public IceLinkMessage(String userName, String textMsg) {
        this.userName = userName;
        this.textMsg = textMsg;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getTextMsg() {
        return textMsg;
    }

    public void setTextMsg(String textMsg) {
        this.textMsg = textMsg;
    }
}
