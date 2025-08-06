package com.medwand.clientapp.model;

/**
 * Created by Yadrian Serrano Garcia on 12/18/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class RemoteExamData {
    private String webAppDevice;
    private String webAppVersion;
    private String patientNotes;
    private String doctorNotes;

    public RemoteExamData() {
    }

    public RemoteExamData(String webAppDevice, String webAppVersion, String patientNotes, String doctorNotes) {
        this.webAppDevice = webAppDevice;
        this.webAppVersion = webAppVersion;
        this.patientNotes = patientNotes;
        this.doctorNotes = doctorNotes;
    }

    public String getWebAppDevice() {
        return webAppDevice;
    }

    public void setWebAppDevice(String webAppDevice) {
        this.webAppDevice = webAppDevice;
    }

    public String getWebAppVersion() {
        return webAppVersion;
    }

    public void setWebAppVersion(String webAppVersion) {
        this.webAppVersion = webAppVersion;
    }

    public String getPatientNotes() {
        return patientNotes;
    }

    public void setPatientNotes(String patientNotes) {
        this.patientNotes = patientNotes;
    }

    public String getDoctorNotes() {
        return doctorNotes;
    }

    public void setDoctorNotes(String doctorNotes) {
        this.doctorNotes = doctorNotes;
    }
}
