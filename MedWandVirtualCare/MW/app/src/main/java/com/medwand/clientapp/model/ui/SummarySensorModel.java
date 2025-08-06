package com.medwand.clientapp.model.ui;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

public class SummarySensorModel {
    @DrawableRes Integer iconId = null;
    String title = null;
    String deviceName = null;
    String label1 = null;
    String label2 = null;
    String label3 = null;
    String label4 = null;
    String value1 = null;
    String value2 = null;
    String value3 = null;
    String value4 = null;
    String unit1 = null;
    String unit2 = null;
    String unit3 = null;
    String unit4 = null;
    int numComponents = 0;

    public SummarySensorModel(@DrawableRes Integer iconId, String title, String deviceName,
                              String label1, String value1, String unit1) {
        this.iconId = iconId;
        this.title = title;
        this.deviceName = deviceName;
        this.label1 = label1;
        this.value1 = value1;
        this.unit1 = unit1;
        numComponents = 1;
    }
    public SummarySensorModel(@DrawableRes Integer iconId, String title, String deviceName,
                              String label1, String value1, String unit1,
                              String label2, String value2, String unit2) {
        this.iconId = iconId;
        this.title = title;
        this.deviceName = deviceName;
        this.label1 = label1;
        this.value1 = value1;
        this.unit1 = unit1;
        this.label2 = label2;
        this.value2 = value2;
        this.unit2 = unit2;
        numComponents = 2;
    }
    public SummarySensorModel(@DrawableRes Integer iconId, String title, String deviceName,
                              String label1, String value1, String unit1,
                              String label2, String value2, String unit2,
                              String label3, String value3, String unit3) {
        this.iconId = iconId;
        this.title = title;
        this.deviceName = deviceName;
        this.label1 = label1;
        this.value1 = value1;
        this.unit1 = unit1;
        this.label2 = label2;
        this.value2 = value2;
        this.unit2 = unit2;
        this.label3 = label3;
        this.value3 = value3;
        this.unit3 = unit3;
        numComponents = 3;
    }

    public SummarySensorModel(@DrawableRes Integer iconId, String title, String deviceName,
                              String label1, String value1, String unit1,
                              String label2, String value2, String unit2,
                              String label3, String value3, String unit3,
                              String label4, String value4, String unit4) {
        this.iconId = iconId;
        this.title = title;
        this.deviceName = deviceName;
        this.label1 = label1;
        this.value1 = value1;
        this.unit1 = unit1;
        this.label2 = label2;
        this.value2 = value2;
        this.unit2 = unit2;
        this.label3 = label3;
        this.value3 = value3;
        this.unit3 = unit3;
        this.label4 = label4;
        this.value4 = value4;
        this.unit4 = unit4;
        numComponents = 4;
    }

    public Integer getIconId() {return iconId;}
    public String getTitle() {return title;}
    public String getDeviceName() {return deviceName;}
    public String getLabel1() {return label1;}
    public String getLabel2() {return label2;}
    public String getLabel3() {return label3;}
    public String getLabel4() {return label4;}
    public String getValue1() {return value1;}
    public String getValue2() {return value2;}
    public String getValue3() {return value3;}
    public String getValue4() {return value4;}
    public String getUnit1() {return unit1;}
    public String getUnit2() {return unit2;}
    public String getUnit3() {return unit3;}
    public String getUnit4() {return unit4;}
    public int getNumComponents() {return numComponents;}
}
