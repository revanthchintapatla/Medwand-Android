package com.medwand.clientapp.model;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Created by Yadrian Serrano Garcia on 11/18/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class RemoteExamSessionInfo implements Parcelable {
    //Conference Context
    private String username;
    private String channelName;

    //MedWand Context
    private String medWandDeviceName;
    private String medWandChannelName;

    public RemoteExamSessionInfo(String username, String channelName) {
        this.username = username;
        this.channelName = channelName;
        this.medWandChannelName = channelName;
        this.medWandDeviceName = "MedWandDevice";
    }

    protected RemoteExamSessionInfo(Parcel in) {
        username = in.readString();
        channelName = in.readString();
        medWandDeviceName = in.readString();
        medWandChannelName = in.readString();
    }

    public static final Creator<RemoteExamSessionInfo> CREATOR = new Creator<RemoteExamSessionInfo>() {
        @Override
        public RemoteExamSessionInfo createFromParcel(Parcel in) {
            return new RemoteExamSessionInfo(in);
        }

        @Override
        public RemoteExamSessionInfo[] newArray(int size) {
            return new RemoteExamSessionInfo[size];
        }
    };

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getChannelName() {
        return channelName;
    }

    public void setChannelName(String channelName) {
        this.channelName = channelName;
    }

    public String getMedWandDeviceName() {
        return medWandDeviceName;
    }

    public void setMedWandDeviceName(String medWandDeviceName) {
        this.medWandDeviceName = medWandDeviceName;
    }

    public String getMedWandChannelName() {
        return medWandChannelName + "D";
    }

    public void setMedWandChannelName(String medWandChannelName) {
        this.medWandChannelName = medWandChannelName;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(username);
        parcel.writeString(channelName);
        parcel.writeString(medWandDeviceName);
        parcel.writeString(medWandChannelName);
    }
}
