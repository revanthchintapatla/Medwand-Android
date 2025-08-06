package com.medwand.clientapp.model.response;

/**
 * Created by Yadrian Serrano Garcia on 4/20/23
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class FirmwareCheckResponse {
    private String version;
    private String updateByDateUtc;
    private boolean actionResult;
    private String actionResponse;
    private String actionMessages;
    private String actionDateUtc;
    private String environment;
    private boolean isSSLHandshakeException = false;

    public FirmwareCheckResponse() {
    }

    public FirmwareCheckResponse(String version, String updateByDateUtc, boolean actionResult, String actionResponse, String actionMessages, String actionDateUtc, String environment) {
        this.version = version;
        this.updateByDateUtc = updateByDateUtc;
        this.actionResult = actionResult;
        this.actionResponse = actionResponse;
        this.actionMessages = actionMessages;
        this.actionDateUtc = actionDateUtc;
        this.environment = environment;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getUpdateByDateUtc() {
        return updateByDateUtc;
    }

    public void setUpdateByDateUtc(String updateByDateUtc) {
        this.updateByDateUtc = updateByDateUtc;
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
    }

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public void setIsSSLHandshakeException(boolean isSSLHandshakeException) { this.isSSLHandshakeException = isSSLHandshakeException; }

    public boolean getIsSSLHandshakeException() { return isSSLHandshakeException; }
}
