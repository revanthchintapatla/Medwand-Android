package com.medwand.clientapp.model.pcc;

/**
 * Created by Yadrian Serrano Garcia on 11/29/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class PCCCreateAppointmentRequest {
    public String tokenId;
    public String customerId;
    public String customerDoctorId;
    public String doctorName;
    public String customerPatientId;
    public String patientName;
    public String examType;
    public String scheduledDateUtc;
}
