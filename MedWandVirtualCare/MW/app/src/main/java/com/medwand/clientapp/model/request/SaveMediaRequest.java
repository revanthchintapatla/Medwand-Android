package com.medwand.clientapp.model.request;

/**
 * Created by Yadrian Serrano Garcia on 12/18/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class SaveMediaRequest {
    private String examId;
    private int type;
    private int sortOrder;
    private String settings;
    private String mode;
    private String data;

    public SaveMediaRequest() {
    }

    public SaveMediaRequest(String examId, int type, int sortOrder, String settings, String mode, String data) {
        this.examId = examId;
        this.type = type;
        this.sortOrder = sortOrder;
        this.settings = settings;
        this.mode = mode;
        this.data = data;
    }

    public String getExamId() {
        return examId;
    }

    public void setExamId(String examId) {
        this.examId = examId;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getSettings() {
        return settings;
    }

    public void setSettings(String settings) {
        this.settings = settings;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getData() {
        return data;
    }

    public void setData(String data) {
        this.data = data;
    }
}
