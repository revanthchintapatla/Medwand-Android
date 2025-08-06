package com.medwand.clientapp.model.ihealth;

/**
 * Created by Yadrian Serrano Garcia on 9/9/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class WeightScaleOnlineResult {
    private String dataID;
    private int status;
    private double weight;

    public WeightScaleOnlineResult(String dataID, int status, double weight) {
        this.dataID = dataID;
        this.status = status;
        this.weight = weight;
    }

    public String getDataID() {
        return dataID;
    }

    public void setDataID(String dataID) {
        this.dataID = dataID;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }
}
