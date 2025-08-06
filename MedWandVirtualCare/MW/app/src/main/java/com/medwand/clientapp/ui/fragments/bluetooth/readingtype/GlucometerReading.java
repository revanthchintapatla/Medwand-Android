package com.medwand.clientapp.ui.fragments.bluetooth;

public class GlucometerReading {
    public String readingHexString;
    public int readingValue;

    public GlucometerReading(int readingValue, String readingHexString) {
        this.readingValue = readingValue;
        this.readingHexString = readingHexString;
    }
}
