package com.medwand.clientapp.ui.fragments.bluetooth.readingtype;

public class SpirometerReading {
    public int pefValue;
    public float fev1Value;
    public float fvcValue;

    public SpirometerReading(int pefValue, float fev1Value, float fvcValue) {
        this.pefValue = pefValue;
        this.fev1Value = fev1Value;
        this.fvcValue = fvcValue;
    }
}
