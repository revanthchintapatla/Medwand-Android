package com.medwand.clientapp.model.ihealth;

/**
 * Created by Yadrian Serrano Garcia on 6/8/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class GlucometerOfflineData {
    private GlucometerData[] offline_data;

    public GlucometerOfflineData() {
    }

    public GlucometerOfflineData(GlucometerData[] offline_data) {
        this.offline_data = offline_data;
    }

    public GlucometerData[] getOffline_data() {
        return offline_data;
    }

    public void setOffline_data(GlucometerData[] offline_data) {
        this.offline_data = offline_data;
    }
}
