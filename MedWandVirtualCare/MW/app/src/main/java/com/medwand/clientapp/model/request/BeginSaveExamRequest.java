package com.medwand.clientapp.model.request;

/**
 * Created by Yadrian Serrano Garcia on 12/18/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class BeginSaveExamRequest {
    private String examId;
    private String startDateUtc;
    private String endDateUtc;
    private String notesForDoctor;
    private String notesForPatient;
    private String clientDeviceOs;
    private String clientVersion;
    private String webDeviceOs;
    private String webVersion;

    public BeginSaveExamRequest() {
    }

    public BeginSaveExamRequest(String examId, String startDateUtc, String endDateUtc, String notesForDoctor, String notesForPatient, String clientDeviceOs, String clientVersion, String webDeviceOs, String webVersion) {
        this.examId = examId;
        this.startDateUtc = startDateUtc;
        this.endDateUtc = endDateUtc;
        this.notesForDoctor = notesForDoctor;
        this.notesForPatient = notesForPatient;
        this.clientDeviceOs = clientDeviceOs;
        this.clientVersion = clientVersion;
        this.webDeviceOs = webDeviceOs;
        this.webVersion = webVersion;
    }

    public String getExamId() {
        return examId;
    }

    public void setExamId(String examId) {
        this.examId = examId;
    }

    public String getStartDateUtc() {
        return startDateUtc;
    }

    public void setStartDateUtc(String startDateUtc) {
        this.startDateUtc = startDateUtc;
    }

    public String getEndDateUtc() {
        return endDateUtc;
    }

    public void setEndDateUtc(String endDateUtc) {
        this.endDateUtc = endDateUtc;
    }

    public String getNotesForDoctor() {
        return notesForDoctor;
    }

    public void setNotesForDoctor(String notesForDoctor) {
        this.notesForDoctor = notesForDoctor;
    }

    public String getNotesForPatient() {
        return notesForPatient;
    }

    public void setNotesForPatient(String notesForPatient) {
        this.notesForPatient = notesForPatient;
    }

    public String getClientDeviceOs() {
        return clientDeviceOs;
    }

    public void setClientDeviceOs(String clientDeviceOs) {
        this.clientDeviceOs = clientDeviceOs;
    }

    public String getClientVersion() {
        return clientVersion;
    }

    public void setClientVersion(String clientVersion) {
        this.clientVersion = clientVersion;
    }

    public String getWebDeviceOs() {
        return webDeviceOs;
    }

    public void setWebDeviceOs(String webDeviceOs) {
        this.webDeviceOs = webDeviceOs;
    }

    public String getWebVersion() {
        return webVersion;
    }

    public void setWebVersion(String webVersion) {
        this.webVersion = webVersion;
    }
}
