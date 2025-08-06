package com.medwand.clientapp.model.pcc;

import com.medwand.clientapp.model.request.ExamReadingRequest;

import java.util.List;

/**
 * Created by Yadrian Serrano Garcia on 12/14/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class PCCSyncObject {
    List<ExamReadingRequest<String>> reading;

    public PCCSyncObject(List<ExamReadingRequest<String>> reading) {
        this.reading = reading;
    }

    public List<ExamReadingRequest<String>> getReading() {
        return reading;
    }

    public void setReading(List<ExamReadingRequest<String>> reading) {
        this.reading = reading;
    }

}
