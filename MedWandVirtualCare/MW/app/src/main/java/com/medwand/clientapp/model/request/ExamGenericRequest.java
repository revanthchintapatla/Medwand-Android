package com.medwand.clientapp.model.request;

/**
 * Created by Yadrian Serrano Garcia on 3/21/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class ExamGenericRequest {
    private String examId;
    private String token;

    public ExamGenericRequest() {
    }

    public ExamGenericRequest(String examId, String token) {
        this.examId = examId;
        this.token = token;
    }

    public String getExamId() {
        return examId;
    }

    public void setExamId(String examId) {
        this.examId = examId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}
