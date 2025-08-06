package com.medwand.clientapp.model;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Created by Yadrian Serrano Garcia on 6/23/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class RemoteExam implements Parcelable {
    private String examRoom;
    private String patientName;

    public RemoteExam(String examRoom, String patientName) {
        this.examRoom = examRoom;
        this.patientName = patientName;
    }

    protected RemoteExam(Parcel in) {
        examRoom = in.readString();
        patientName = in.readString();
    }

    public static final Creator<RemoteExam> CREATOR = new Creator<RemoteExam>() {
        @Override
        public RemoteExam createFromParcel(Parcel in) {
            return new RemoteExam(in);
        }

        @Override
        public RemoteExam[] newArray(int size) {
            return new RemoteExam[size];
        }
    };

    public String getExamRoom() {
        return examRoom;
    }

    public void setExamRoom(String examRoom) {
        this.examRoom = examRoom;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(examRoom);
        parcel.writeString(patientName);
    }
}
