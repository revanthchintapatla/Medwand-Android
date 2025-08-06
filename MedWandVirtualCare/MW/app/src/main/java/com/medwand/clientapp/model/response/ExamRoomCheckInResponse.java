package com.medwand.clientapp.model.response;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/**
 * Created by Yadrian Serrano Garcia on 12/4/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class ExamRoomCheckInResponse extends MedWandApiResponse{
    private String examId;
    private boolean isDoctor;
    private String doctorToken;
    private String doctorName;
    private String patientToken;
    private String patientName;
    private String scheduledDateUtc;
    private String doctorEnterDateUtc;
    private String patientEnterDateUtc;
    private String customerName;

    private Date scheduledDate;

    public ExamRoomCheckInResponse() {
    }

    public ExamRoomCheckInResponse(boolean actionResult, String actionResponse, String actionMessages, String actionDateUtc, String environment, String examId, boolean isDoctor, String doctorToken, String doctorName, String patientToken, String patientName, String scheduledDateUtc, String doctorEnterDateUtc, String patientEnterDateUtc, String customerName, Date scheduledDate) {
        super(actionResult, actionResponse, actionMessages, actionDateUtc, environment);
        this.examId = examId;
        this.isDoctor = isDoctor;
        this.doctorToken = doctorToken;
        this.doctorName = doctorName;
        this.patientToken = patientToken;
        this.patientName = patientName;
        this.scheduledDateUtc = scheduledDateUtc;
        this.doctorEnterDateUtc = doctorEnterDateUtc;
        this.patientEnterDateUtc = patientEnterDateUtc;
        this.customerName = customerName;
        this.scheduledDate = scheduledDate;
    }

    public String getExamId() {
        return examId;
    }

    public void setExamId(String examId) {
        this.examId = examId;
    }

    public boolean isDoctor() {
        return isDoctor;
    }

    public void setDoctor(boolean doctor) {
        isDoctor = doctor;
    }

    public String getDoctorToken() {
        return doctorToken;
    }

    public void setDoctorToken(String doctorToken) {
        this.doctorToken = doctorToken;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public String getPatientToken() {
        return patientToken;
    }

    public void setPatientToken(String patientToken) {
        this.patientToken = patientToken;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getScheduledDateUtc() {
        return scheduledDateUtc;
    }

    public void setScheduledDateUtc(String scheduledDateUtc) {
        this.scheduledDateUtc = scheduledDateUtc;
        updateScheduledDate();
    }

    public String getDoctorEnterDateUtc() {
        return doctorEnterDateUtc;
    }

    public void setDoctorEnterDateUtc(String doctorEnterDateUtc) {
        this.doctorEnterDateUtc = doctorEnterDateUtc;
    }

    public String getPatientEnterDateUtc() {
        return patientEnterDateUtc;
    }

    public void setPatientEnterDateUtc(String patientEnterDateUtc) {
        this.patientEnterDateUtc = patientEnterDateUtc;
    }

    public Date getScheduledDate() {
        if(scheduledDate == null)
            updateScheduledDate();
        return scheduledDate;
    }

    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerName() { return customerName; }

    public void updateScheduledDate(){
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");//2021-12-05T07:59:31Z
        formatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        try {
            this.scheduledDate = formatter.parse(this.scheduledDateUtc);
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

}
