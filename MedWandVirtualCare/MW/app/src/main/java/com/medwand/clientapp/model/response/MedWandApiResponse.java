package com.medwand.clientapp.model.response;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/**
 * Created by Yadrian Serrano Garcia on 3/21/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class MedWandApiResponse {
    protected boolean actionResult;
    protected String actionResponse;
    protected String actionMessages;
    protected String actionDateUtc;
    protected Date actionDate;
    protected String environment;
    protected String value;

    public MedWandApiResponse() {
        actionResult = false;
        actionResponse = "";
        actionMessages = "";
        actionDateUtc = "";
        actionDate = null;
        environment = "";
        value = "";
    }

    public MedWandApiResponse(boolean actionResult, String actionResponse, String actionMessages, String actionDateUtc, String environment) {
        this.actionResult = actionResult;
        this.actionResponse = actionResponse;
        this.actionMessages = actionMessages;
        this.actionDateUtc = actionDateUtc;
        this.environment = environment;
    }

    public boolean isActionResult() {
        return actionResult;
    }

    public void setActionResult(boolean actionResult) {
        this.actionResult = actionResult;
    }

    public String getActionResponse() {
        return actionResponse;
    }

    public void setActionResponse(String actionResponse) {
        this.actionResponse = actionResponse;
    }

    public String getActionMessages() {
        return actionMessages;
    }

    public void setActionMessages(String actionMessages) {
        this.actionMessages = actionMessages;
    }

    public String getActionDateUtc() {
        return actionDateUtc;
    }

    public void setActionDateUtc(String actionDateUtc) {
        this.actionDateUtc = actionDateUtc;
        updateActionDateTime();
    }

    public Date getActionDate() {
        if(actionDate == null)
            updateActionDateTime();
        return actionDate;
    }

    public void setActionDate(Date actionDate) {
        this.actionDate = actionDate;
    }

    public void updateActionDateTime(){
        if(actionDateUtc == null || actionDateUtc.isEmpty()) return;

        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");//2021-12-05T07:59:31Z
        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        try {
            this.actionDate = formatter.parse(actionDateUtc);
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
