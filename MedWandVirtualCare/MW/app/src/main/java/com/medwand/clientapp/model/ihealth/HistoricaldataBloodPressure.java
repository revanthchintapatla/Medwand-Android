package com.medwand.clientapp.model.ihealth;

/**
 * Created by Yadrian Serrano Garcia on 6/8/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class HistoricaldataBloodPressure {
    private BloodPressureOfflineData[] data;

    public HistoricaldataBloodPressure() {
    }

    public HistoricaldataBloodPressure(BloodPressureOfflineData[] data) {
        this.data = data;
    }

    public BloodPressureOfflineData[] getData() {
        return data;
    }

    public void setData(BloodPressureOfflineData[] data) {
        this.data = data;
    }
}
