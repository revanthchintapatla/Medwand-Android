package com.medwand.clientapp.model;

/**
 * Created by Yadrian Serrano Garcia on 9/23/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class SDKTestCaptures {
    private int SortOrder;
    private String Key;
    private String Name;
    private String Filename;
    private String Value;

    public SDKTestCaptures() {
    }

    public SDKTestCaptures(int sortOrder, String key, String name, String filename, String value) {
        SortOrder = sortOrder;
        Key = key;
        Name = name;
        Filename = filename;
        Value = value;
    }

    public int getSortOrder() {
        return SortOrder;
    }

    public void setSortOrder(int sortOrder) {
        SortOrder = sortOrder;
    }

    public String getKey() {
        return Key;
    }

    public void setKey(String key) {
        Key = key;
    }

    public String getName() {
        return Name;
    }

    public void setName(String name) {
        Name = name;
    }

    public String getFilename() {
        return Filename;
    }

    public void setFilename(String filename) {
        Filename = filename;
    }

    public String getValue() {
        return Value;
    }

    public void setValue(String value) {
        Value = value;
    }
}
