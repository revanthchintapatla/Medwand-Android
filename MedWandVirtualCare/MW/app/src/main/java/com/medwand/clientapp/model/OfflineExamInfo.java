package com.medwand.clientapp.model;

import java.util.Date;

public class OfflineExamInfo {
    public String locationId ="";
    public String patientId = "";
    public String patientNumber = "";
    public String clinicianName = "";
    public String medicalOfficer = "";
    public String dateOfBirth = "";
    public Sex sex = Sex.NOT_SPECIFIED;
    public String startDateString = "";
    public Date startDate = null;

    public enum Sex {
        MALE,
        FEMALE,
        NOT_SPECIFIED
    }
}