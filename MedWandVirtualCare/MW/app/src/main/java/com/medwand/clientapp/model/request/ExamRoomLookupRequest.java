package com.medwand.clientapp.model.request;

/**
 * Created by Yadrian Serrano Garcia on 3/21/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class ExamRoomLookupRequest {
    private String token;
    private int durationMinutes;

    public ExamRoomLookupRequest() {
    }

    public ExamRoomLookupRequest(String token, int durationMinutes) {
        this.token = token;
        this.durationMinutes = durationMinutes;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}
