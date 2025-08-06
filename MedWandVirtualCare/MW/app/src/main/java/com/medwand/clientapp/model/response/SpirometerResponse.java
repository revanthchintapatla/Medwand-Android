package com.medwand.clientapp.model.response;

/**
 * Created by Yadrian Serrano Garcia on 11/17/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class SpirometerResponse {
    private Integer pef;
    private Float fev1;
    private Float fvc;

    public SpirometerResponse(Integer pef, Float fev1, Float fvc) {
        this.pef = pef;
        this.fev1 = fev1;
        this.fvc = fvc;
    }

    public Integer getPef() {
        return pef;
    }

    public void setPef(Integer pef) {
        this.pef = pef;
    }

    public Float getFev1() {
        return fev1;
    }

    public void setFev1(Float fev1) {
        this.fev1 = fev1;
    }

    public Float getFvc() {
        return fvc;
    }

    public void setFvc(Float fvc) {
        this.fvc = fvc;
    }
}
