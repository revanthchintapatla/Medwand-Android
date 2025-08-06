package com.medwand.clientapp.model;


import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import mw.medwandcomm.MedWandReading;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;

/**
 * Created by Yadrian Serrano Garcia on 8/31/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */

public class PatientRecord implements Serializable {
    public static final String TABLE_NAME = "patient_record";

    private Date dateStarted;

    private Date dateEnded;
    private MedWandReading medWandReading;

    private OtherVitals otherVitals;

    private List<MWRecord<String>> stethoscopeRecords;
    private List<MWRecord<String>> cameraPhotos;
    private List<MWRecord<String>> irCameraPhotos;
    private int totalCameraPhotos;
    private int totalStethoscopeRecords;

    public DeviceInformation TempDeviceInfo;
    public DeviceInformation SPo2DeviceInfo;
    public DeviceInformation StethoscopeDeviceInfo;
    public DeviceInformation CameraDeviceInfo;
    public DeviceInformation QtMedicalDeviceInfo;
    public DeviceInformation WeightDeviceInfo = new DeviceInformation();
    public DeviceInformation BloodPressureDeviceInfo = new DeviceInformation();
    public DeviceInformation GlucometerDeviceInfo = new DeviceInformation();
    public DeviceInformation SpirometerDeviceInfo = new DeviceInformation();
    public DeviceInformation RespiratoryDeviceInfo = new DeviceInformation();
    public DeviceInformation HeightDeviceInfo = new DeviceInformation();
    public DeviceInformation PainLevelDeviceInfo = new DeviceInformation();
    public DeviceInformation WaistSizeDeviceInfo = new DeviceInformation();
    public DeviceInformation GlucoseToleranceTestDeviceInfo = new DeviceInformation();
    public DeviceInformation CholesterolDeviceInfo = new DeviceInformation();
    public DeviceInformation LabNotesDeviceInfo = new DeviceInformation();

    private MWRecord<QtMedicalData> qtMedicalRecord;

    public PatientRecord() {
        this.dateStarted = Calendar.getInstance().getTime();
    }

    public Date getDateStarted() {
        return dateStarted;
    }

    public void setDateStarted(Date dateStarted) {
        this.dateStarted = dateStarted;
    }

    public Date getDateEnded() {
        return dateEnded;
    }

    public void setDateEnded(Date dateEnded) {
        this.dateEnded = dateEnded;
    }

    public MedWandReading getMedWandReading() {
        if(medWandReading == null)
            medWandReading = new MedWandReading();
        return medWandReading;
    }

    public void setMedWandReading(MedWandReading medWandReading) {
        this.medWandReading = medWandReading;
    }

    public List<MWRecord<String>> getStethoscopeRecords() {
        if(stethoscopeRecords == null)
            stethoscopeRecords = new LinkedList<>();
        return stethoscopeRecords;
    }

    public void setStethoscopeRecords(List<MWRecord<String>> stethoscopeRecords) {
        this.stethoscopeRecords = stethoscopeRecords;
    }

    public List<MWRecord<String>> getCameraPhotos() {
        if(cameraPhotos == null)
            cameraPhotos = new ArrayList<>();
        return cameraPhotos;
    }

    public List<MWRecord<String>> getCopyOf(List<MWRecord<String>> listObject) {
        if(listObject == null)
            return new ArrayList<>();

        Gson gson = new Gson();
        String cloningText = gson.toJson(listObject);
        Type objType = new TypeToken<List<MWRecord<String>>>() {}.getType();
        List<MWRecord<String>> copyOfObject = gson.fromJson(cloningText, objType);

        return copyOfObject;
    }

    public List<MWRecord<QtMedicalData>> getCopyOfQtMedical(List<MWRecord<QtMedicalData>> listObject) {
        if(listObject == null)
            return new ArrayList<>();

        Gson gson = new Gson();
        String cloningText = gson.toJson(listObject);
        Type objType = new TypeToken<List<MWRecord<QtMedicalData>>>() {}.getType();
        List<MWRecord<QtMedicalData>> copyOfObject = gson.fromJson(cloningText, objType);

        return copyOfObject;
    }

    public MWRecord<String> getCameraPhotoById(String id){
        if(cameraPhotos == null) return null;
        for (int i = 0; i < cameraPhotos.size(); i++) {
            if(cameraPhotos.get(i).getId().equals(id)){
                return cameraPhotos.get(i);
            }
        }

        return null;
    }

    public MWRecord<String> getStethoscopeRecordById(String id){
        if(stethoscopeRecords == null) return null;
        for (int i = 0; i < stethoscopeRecords.size(); i++) {
            if(stethoscopeRecords.get(i).getId().equals(id)){
                return stethoscopeRecords.get(i);
            }
        }

        return null;
    }

    public void setCameraPhotos(List<MWRecord<String>> cameraPhotos) {
        this.cameraPhotos = cameraPhotos;
    }

    public List<MWRecord<String>> getIrCameraPhotos() {
        if(irCameraPhotos == null)
            irCameraPhotos = new ArrayList<>();
        return irCameraPhotos;
    }

    public void setIrCameraPhotos(List<MWRecord<String>> irCameraPhotos) {
        this.irCameraPhotos = irCameraPhotos;
    }

    public MWRecord<QtMedicalData> getQtMedicalRecord() {
        return qtMedicalRecord;
    }

    public void setQtMedicalRecord(MWRecord<QtMedicalData> qtMedicalRecord) {
        this.qtMedicalRecord = qtMedicalRecord;
    }

    public OtherVitals getOtherVitals() {
        return otherVitals;
    }

    public void setOtherVitals(OtherVitals otherVitals) {
        this.otherVitals = otherVitals;
    }

    public int getTotalCameraPhotos() {
        return totalCameraPhotos;
    }

    public void setTotalCameraPhotos(int totalCameraPhotos) {
        this.totalCameraPhotos = totalCameraPhotos;
    }

    public int getTotalStethoscopeRecords() {
        return totalStethoscopeRecords;
    }

    public void setTotalStethoscopeRecords(int totalStethoscopeRecords) {
        this.totalStethoscopeRecords = totalStethoscopeRecords;
    }
}
