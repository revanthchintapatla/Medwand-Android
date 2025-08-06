package com.medwand.clientapp.model.ihealth;

/**
 * Created by Yadrian Serrano Garcia on 6/8/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class GlucometerResult {
    private int result_value;
    private String dataID;

    public GlucometerResult() {
    }

    public GlucometerResult(int result_value, String dataID) {
        this.result_value = result_value;
        this.dataID = dataID;
    }

    public int getResult_value() {
        return result_value;
    }

    public void setResult_value(int result_value) {
        this.result_value = result_value;
    }

    public String getDataID() {
        return dataID;
    }

    public void setDataID(String dataID) {
        this.dataID = dataID;
    }
}
