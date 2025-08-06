package com.medwand.clientapp.model;

import com.medwand.clientapp.utility.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Yadrian Serrano Garcia on 6/8/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class MWSettings {
    private boolean autoPlayVideoHome;
    private boolean autoPlayVideoTemperature;
    private boolean autoPlayVideoStethoscope;
    private boolean showHelpInstructions;
    private boolean thermometerScaleIsCelsius;
    private boolean isWeightScaleUnitKg;
    private boolean heightScaleIsCentimeter;
    private boolean currentReadingThermometerScaleIsCelsius;
    private boolean currentReadingWeightScaleIsKilograms;
    private boolean currentWaistUnitIsCentimeters;
    private String liveSwitchConnectionType;
    private boolean hardwareButtonSetStethoscope;
    private List<String> favoriteSensors;

    public MWSettings() {
//        this.autoPlayVideoHome = true;
//        this.autoPlayVideoTemperature = true;
//        this.autoPlayVideoStethoscope = true;
//        this.thermometerScaleIsCelsius = false;
//        this.currentReadingThermometerScaleIsCelsius = false;
//        this.currentReadingWeightScaleIsKilograms = false;
        this.liveSwitchConnectionType = "SFU";
        initFavoriteSensors();
    }

    public void initFavoriteSensors(){
        this.favoriteSensors = new ArrayList<>(Constants.MAX_FAV_SENSORS);
        this.favoriteSensors.add("temperature");
        this.favoriteSensors.add("spo2");
        this.favoriteSensors.add("stethoscope");
        this.favoriteSensors.add("camera");
    }

    public MWSettings(boolean autoPlayVideoHome, boolean autoPlayVideoTemperature, boolean autoPlayVideoStethoscope, boolean thermometerScaleIsCelsius) {
        this.autoPlayVideoHome = autoPlayVideoHome;
        this.autoPlayVideoTemperature = autoPlayVideoTemperature;
        this.autoPlayVideoStethoscope = autoPlayVideoStethoscope;
        this.thermometerScaleIsCelsius = thermometerScaleIsCelsius;
        this.currentReadingThermometerScaleIsCelsius = false;
        this.currentReadingWeightScaleIsKilograms = false;
        this.liveSwitchConnectionType = "SFU";
        this.hardwareButtonSetStethoscope = false;
        this.showHelpInstructions = false;
        initFavoriteSensors();
    }

    public MWSettings(boolean autoPlayVideoHome, boolean autoPlayVideoTemperature, boolean autoPlayVideoStethoscope, boolean thermometerScaleIsCelsius, boolean currentReadingThermometerScaleIsCelsius, boolean currentReadingWeightScaleIsKilograms, String liveSwitchConnectionType, boolean hardwareButtonSetStethoscope) {
        this.autoPlayVideoHome = autoPlayVideoHome;
        this.autoPlayVideoTemperature = autoPlayVideoTemperature;
        this.autoPlayVideoStethoscope = autoPlayVideoStethoscope;
        this.thermometerScaleIsCelsius = thermometerScaleIsCelsius;
        this.currentReadingThermometerScaleIsCelsius = currentReadingThermometerScaleIsCelsius;
        this.currentReadingWeightScaleIsKilograms = currentReadingWeightScaleIsKilograms;
        this.liveSwitchConnectionType = liveSwitchConnectionType;
        this.hardwareButtonSetStethoscope = hardwareButtonSetStethoscope;
        initFavoriteSensors();
    }

    public MWSettings(boolean autoPlayVideoHome, boolean autoPlayVideoTemperature, boolean autoPlayVideoStethoscope, boolean thermometerScaleIsCelsius, boolean isWeightScaleUnitKg, boolean heightScaleIsCentimeter, boolean thermometerScaleIsCelsius1, boolean currentReadingThermometerScaleIsCelsius, boolean currentReadingWeightScaleIsKilograms, String liveSwitchConnectionType, boolean hardwareButtonSetStethoscope, List<String> favoriteSensors) {
        this.autoPlayVideoHome = autoPlayVideoHome;
        this.autoPlayVideoTemperature = autoPlayVideoTemperature;
        this.autoPlayVideoStethoscope = autoPlayVideoStethoscope;
        this.thermometerScaleIsCelsius = thermometerScaleIsCelsius;
        this.isWeightScaleUnitKg = isWeightScaleUnitKg;
        this.heightScaleIsCentimeter = heightScaleIsCentimeter;
        this.thermometerScaleIsCelsius = thermometerScaleIsCelsius1;
        this.currentReadingThermometerScaleIsCelsius = currentReadingThermometerScaleIsCelsius;
        this.currentReadingWeightScaleIsKilograms = currentReadingWeightScaleIsKilograms;
        this.liveSwitchConnectionType = liveSwitchConnectionType;
        this.hardwareButtonSetStethoscope = hardwareButtonSetStethoscope;
        this.favoriteSensors = favoriteSensors;
        initFavoriteSensors();
    }

    public MWSettings(boolean autoPlayVideoHome, boolean autoPlayVideoTemperature, boolean autoPlayVideoStethoscope, boolean thermometerScaleIsCelsius, boolean isWeightScaleUnitKg, boolean heightScaleIsCentimeter, boolean thermometerScaleIsCelsius1, boolean currentReadingThermometerScaleIsCelsius, boolean currentReadingWeightScaleIsKilograms, String liveSwitchConnectionType, boolean hardwareButtonSetStethoscope, List<String> favoriteSensors, boolean showHelpInstructions) {
        this.autoPlayVideoHome = autoPlayVideoHome;
        this.autoPlayVideoTemperature = autoPlayVideoTemperature;
        this.autoPlayVideoStethoscope = autoPlayVideoStethoscope;
        this.thermometerScaleIsCelsius = thermometerScaleIsCelsius;
        this.isWeightScaleUnitKg = isWeightScaleUnitKg;
        this.heightScaleIsCentimeter = heightScaleIsCentimeter;
        this.thermometerScaleIsCelsius = thermometerScaleIsCelsius1;
        this.currentReadingThermometerScaleIsCelsius = currentReadingThermometerScaleIsCelsius;
        this.currentReadingWeightScaleIsKilograms = currentReadingWeightScaleIsKilograms;
        this.liveSwitchConnectionType = liveSwitchConnectionType;
        this.hardwareButtonSetStethoscope = hardwareButtonSetStethoscope;
        this.showHelpInstructions = showHelpInstructions;
        this.favoriteSensors = favoriteSensors;
        initFavoriteSensors();
    }



    public boolean isShowHelpInstructions() {
        return showHelpInstructions;
    }

    public void setShowHelpInstructions(boolean showHelpInstructions) {
        this.showHelpInstructions = showHelpInstructions;
    }

    public boolean isAutoPlayVideoHome() {
        return autoPlayVideoHome;
    }

    public void setAutoPlayVideoHome(boolean autoPlayVideoHome) {
        this.autoPlayVideoHome = autoPlayVideoHome;
    }

    public boolean isAutoPlayVideoTemperature() {
        return autoPlayVideoTemperature;
    }

    public void setAutoPlayVideoTemperature(boolean autoPlayVideoTemperature) {
        this.autoPlayVideoTemperature = autoPlayVideoTemperature;
    }

    public boolean isAutoPlayVideoStethoscope() {
        return autoPlayVideoStethoscope;
    }

    public void setAutoPlayVideoStethoscope(boolean autoPlayVideoStethoscope) {
        this.autoPlayVideoStethoscope = autoPlayVideoStethoscope;
    }

    public boolean isThermometerScaleIsCelsius() {
        return thermometerScaleIsCelsius;
    }

    public void setThermometerScaleIsCelsius(boolean thermometerScaleIsCelsius) {
        this.thermometerScaleIsCelsius = thermometerScaleIsCelsius;
    }

    public boolean isCurrentReadingThermometerScaleIsCelsius() {
        return currentReadingThermometerScaleIsCelsius;
    }

    public void setCurrentReadingThermometerScaleIsCelsius(boolean currentReadingThermometerScaleIsCelsius) {
        this.currentReadingThermometerScaleIsCelsius = currentReadingThermometerScaleIsCelsius;
    }

    public boolean isCurrentReadingWeightScaleIsKilograms() {
        return currentReadingWeightScaleIsKilograms;
    }

    public boolean isWaistUnitCentimeters() {
        return currentWaistUnitIsCentimeters;
    }
    public void setWaistUnitIsCentimeters(boolean waistUnitIsCentimeters) { this.currentWaistUnitIsCentimeters = waistUnitIsCentimeters; }

    public void setCurrentReadingWeightScaleIsKilograms(boolean currentReadingWeightScaleIsKilograms) {
        this.currentReadingWeightScaleIsKilograms = currentReadingWeightScaleIsKilograms;
    }

    public String getLiveSwitchConnectionType() {
        return liveSwitchConnectionType;
    }

    public void setLiveSwitchConnectionType(String liveSwitchConnectionType) {
        this.liveSwitchConnectionType = liveSwitchConnectionType;
    }

    public boolean isHardwareButtonSetStethoscope() {
        return hardwareButtonSetStethoscope;
    }

    public void setHardwareButtonSetStethoscope(boolean hardwareButtonSetStethoscope) {
        this.hardwareButtonSetStethoscope = hardwareButtonSetStethoscope;
    }

    public void addFavoriteSensor(String sensor){
        if(favoriteSensors.size() >= Constants.MAX_FAV_SENSORS) throw new IllegalArgumentException("Only 3 items allowed");
        favoriteSensors.add(sensor);
    }

    public void removeFavoriteSensor(String sensor){
        favoriteSensors.remove(sensor);
    }

    public List<String> getFavoriteSensors() {
        return favoriteSensors;
    }

    public void setFavoriteSensors(List<String> favoriteSensors) {
        this.favoriteSensors = favoriteSensors;
    }

    public boolean isFavoriteSensor(String sensor){
        return favoriteSensors.contains(sensor);
    }

    public boolean isWeightScaleUnitKg() {
        return isWeightScaleUnitKg;
    }

    public void setIsWeightScaleUnitKg(boolean isWeightScaleUnitKg) {
        this.isWeightScaleUnitKg = isWeightScaleUnitKg;
    }

    public boolean isHeightScaleIsCentimeter() {
        return heightScaleIsCentimeter;
    }

    public void setHeightScaleIsCentimeter(boolean heightScaleIsCentimeter) {
        this.heightScaleIsCentimeter = heightScaleIsCentimeter;
    }
}
