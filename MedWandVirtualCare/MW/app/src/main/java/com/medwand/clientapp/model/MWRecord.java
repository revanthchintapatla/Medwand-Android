package com.medwand.clientapp.model;

import java.util.Date;

/**
 * Created by Yadrian Serrano Garcia on 12/30/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class MWRecord<T> {
    private String id;
    private String name;
    private Date date;
    private String mode;
    private T data;

    public MWRecord() {
    }

    public MWRecord(String id, String name, Date date, String mode, T data) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.mode = mode;
        this.data = data;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

}
