package com.medwand.clientapp.model;

import com.medwand.clientapp.model.request.ExamReadingRequest;

import java.util.ArrayList;

public class SyncModel {
    ArrayList<ExamReadingRequest<String>> readings;
    String patientNotes;
    String practitionerNotes;
    boolean isEcgEnabled;

    public SyncModel(ArrayList<ExamReadingRequest<String>> readings, String patientNotes, String practitionerNotes, boolean isEcgEnabled) {
        this.readings = readings;
        this.patientNotes = patientNotes;
        this.practitionerNotes = practitionerNotes;
        this.isEcgEnabled = isEcgEnabled;
    }
}
