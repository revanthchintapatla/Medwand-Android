package com.medwand.clientapp.utility;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Created by Yadrian Serrano Garcia on 8/18/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class MWTutorial {
    public static final int INTRODUCTION = 0;
    public static final int TEMPERATURE = 1;
    public static final int SPO2 = 2;
    public static final int STETHOSCOPE = 3;
    public static final int ECG = 4;
    public static final int CAMERA = 5;
    public static final int STETHOSCOPE_HEART = 6;
    public static final int STETHOSCOPE_LUNG = 7;
    public static final int STETHOSCOPE_ABDOMINAL = 8;
    public static final int WEIGHT_SCALE = 9;
    public static final int BLOOD_PRESSURE = 10;
    public static final int GLUCOMETER = 11;
    public static final int SPIROMETER = 12;
    public static final int RESPIRATORY = 13;
    public static final int HEIGHT = 14;
    public static final int PAIN_LEVEL = 15;
    public static final int QT_MEDICAL = 16;
    public static final int WEIGHT_SCALE_BLE = 17;
    public static final int BLOOD_PRESSURE_BLE = 18;
//    public static final int BLOOD_PRESSURE_BLE_FORA = 18;
//    public static final int BLOOD_PRESSURE_BLE_OMRON = 19;
    public static final int GLUCOMETER_BLE = 19;
    public static final int SPIROMETER_BLE = 20;
    public static final int SPO2_MANUAL = 21;
    public static final int WAIST_SIZE = 22;
    public static final int GLUCOSE_TOLERANCE_TEST = 23;
    public static final int CHOLESTEROL = 24;
    public static final int LAB_NOTES = 25;

    @IntDef({
            MWTutorial.INTRODUCTION,
            MWTutorial.TEMPERATURE,
            MWTutorial.SPO2,
            MWTutorial.STETHOSCOPE,
            MWTutorial.ECG,
            MWTutorial.CAMERA,
            MWTutorial.STETHOSCOPE_HEART,
            MWTutorial.STETHOSCOPE_LUNG,
            MWTutorial.STETHOSCOPE_ABDOMINAL,
            MWTutorial.WEIGHT_SCALE,
            MWTutorial.BLOOD_PRESSURE,
            MWTutorial.GLUCOMETER,
            MWTutorial.SPIROMETER,
            MWTutorial.RESPIRATORY,
            MWTutorial.HEIGHT,
            MWTutorial.PAIN_LEVEL,
            MWTutorial.QT_MEDICAL,
            MWTutorial.WEIGHT_SCALE_BLE,
            MWTutorial.BLOOD_PRESSURE_BLE,
            MWTutorial.GLUCOMETER_BLE,
            MWTutorial.SPIROMETER_BLE,
            MWTutorial.SPO2_MANUAL,
            MWTutorial.WAIST_SIZE,
            MWTutorial.GLUCOSE_TOLERANCE_TEST,
            MWTutorial.CHOLESTEROL,
            MWTutorial.LAB_NOTES
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface MWTutorialType{}
}
