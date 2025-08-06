package com.medwand.clientapp.model.response;

/**
 * Created by Yadrian Serrano Garcia on 11/13/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class GlucometerResponse {
    private int year;
    private int month;
    private int day;
    private int hour;
    private int minutes;
    private int seconds;
    private int event;
    private Integer glucoseResult;
    private int bloodTemperature;
    private String errorMessage;



    public GlucometerResponse(int year, int month, int day, int hour, int minutes, int seconds, int event, int glucoseResult, int bloodTemperature) {
        this.year = year;
        this.month = month;
        this.day = day;
        this.hour = hour;
        this.minutes = minutes;
        this.seconds = seconds;
        this.event = event;
        this.glucoseResult = glucoseResult;
        this.bloodTemperature = bloodTemperature;
    }

    public GlucometerResponse(int year, int month, int day, int hour, int minutes, int seconds, int event, int glucoseResult, int bloodTemperature, String errorMessage) {
        this.year = year;
        this.month = month;
        this.day = day;
        this.hour = hour;
        this.minutes = minutes;
        this.seconds = seconds;
        this.event = event;
        this.glucoseResult = glucoseResult;
        this.bloodTemperature = bloodTemperature;
        this.errorMessage = errorMessage;
    }

    public GlucometerResponse() {
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public int getHour() {
        return hour;
    }

    public void setHour(int hour) {
        this.hour = hour;
    }

    public int getMinutes() {
        return minutes;
    }

    public void setMinutes(int minutes) {
        this.minutes = minutes;
    }

    public int getSeconds() {
        return seconds;
    }

    public void setSeconds(int seconds) {
        this.seconds = seconds;
    }

    public int getEvent() {
        return event;
    }

    public void setEvent(int event) {
        this.event = event;
    }

    public Integer getGlucoseResult() {
        return glucoseResult;
    }

    public void setGlucoseResult(Integer glucoseResult) {
        this.glucoseResult = glucoseResult;
    }

    public int getBloodTemperature() {
        return bloodTemperature;
    }

    public void setBloodTemperature(int bloodTemperature) {
        this.bloodTemperature = bloodTemperature;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
