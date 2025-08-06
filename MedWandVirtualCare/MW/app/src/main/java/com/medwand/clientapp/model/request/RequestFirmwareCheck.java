package com.medwand.clientapp.model.request;

/**
 * Created by Yadrian Serrano Garcia on 4/20/23
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class RequestFirmwareCheck {
    private String udi;
    private String version;
    private String generation;

    public RequestFirmwareCheck() {
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getGeneration() {
        return generation;
    }

    public void setGeneration(String generation) {
        this.generation = generation;
    }

    public String getUdi() {
        return udi;
    }

    public void setUdi(String udi) {
        this.udi = udi;
    }
}
