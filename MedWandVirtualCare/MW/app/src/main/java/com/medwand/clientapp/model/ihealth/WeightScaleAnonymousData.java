package com.medwand.clientapp.model.ihealth;

/**
 * Created by Yadrian Serrano Garcia on 6/7/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class WeightScaleAnonymousData {
    private String dataID;
    private String weight;
    private int user_num;
    private int gender;
    private int age;
    private int height;
    private long measure_time;
    private long right_time;
    private int body_building;
    private int instruction_type;

    public WeightScaleAnonymousData() {
    }

    public WeightScaleAnonymousData(String dataID, String weight, int user_num, int gender, int age, int height, long measure_time, long right_time, int body_building, int instruction_type) {
        this.dataID = dataID;
        this.weight = weight;
        this.user_num = user_num;
        this.gender = gender;
        this.age = age;
        this.height = height;
        this.measure_time = measure_time;
        this.right_time = right_time;
        this.body_building = body_building;
        this.instruction_type = instruction_type;
    }

    public String getDataID() {
        return dataID;
    }

    public void setDataID(String dataID) {
        this.dataID = dataID;
    }

    public String getWeight() {
        return weight;
    }

    public void setWeight(String weight) {
        this.weight = weight;
    }

    public int getUser_num() {
        return user_num;
    }

    public void setUser_num(int user_num) {
        this.user_num = user_num;
    }

    public int getGender() {
        return gender;
    }

    public void setGender(int gender) {
        this.gender = gender;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public long getMeasure_time() {
        return measure_time;
    }

    public void setMeasure_time(long measure_time) {
        this.measure_time = measure_time;
    }

    public long getRight_time() {
        return right_time;
    }

    public void setRight_time(long right_time) {
        this.right_time = right_time;
    }

    public int getBody_building() {
        return body_building;
    }

    public void setBody_building(int body_building) {
        this.body_building = body_building;
    }

    public int getInstruction_type() {
        return instruction_type;
    }

    public void setInstruction_type(int instruction_type) {
        this.instruction_type = instruction_type;
    }
}
