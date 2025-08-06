package com.medwand.clientapp.model;

import com.medwand.clientapp.model.request.ExamReadingRequest;

import java.util.List;

public class ExamResultsJson {
    public String appointmentId;
    public String doctorName;
    public String patientName;
    public String examType;
    public String doctorEnterDateUtc;
    public String patientEnterDateUtc;
    public String startDateUtc;
    public String endDateUtc;
    public String durationInMinutes;
    public String practitionerNotes;
    public String patientNotes;
    public String htmlDocument;
    public String locationIdentifier;
    public String patientIdentifier;
    public String patientNumber;
    public String clinicianName;
    public String medicalOfficer;
    public String dateOfBirth;
    public String sex;
    public List<ExamReadingRequest<String>> readings;
    public boolean actionResult;
    public String actionResponse;
    public String actionMessages;
    public String actionDateUtc;
    public String environment;
}
