package com.medwand.clientapp;

import android.content.Intent;
import android.content.IntentFilter;

import androidx.multidex.MultiDexApplication;

import com.medwand.clientapp.dagger.MedWandModule;
import com.medwand.clientapp.dagger.DaggerIMedWandComponent;
import com.medwand.clientapp.dagger.IMedWandComponent;
import com.medwand.clientapp.ui.adapters.ScreenOffReceiver;

/**
 * Created by Yadrian Serrano Garcia on 5/4/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class MedWandApplication extends MultiDexApplication {

    private static MedWandApplication medWandApplication;
    private IMedWandComponent medWandComponent;
    public static boolean updatedRecordList;

    private ScreenOffReceiver screenOffReceiver;

    @Override
    public void onCreate() {
        super.onCreate();

        //FFmpegHelper.load(this, null);

        this.medWandApplication = this;
        this.medWandComponent = DaggerIMedWandComponent.builder().medWandModule(new MedWandModule(this)).build();

        fm.liveswitch.License.setKey("fmeyJpZCI6IjM4NWE1Mjc0LTk3ODktNDk5ZS05Njc3LWFiZTUwMTRmYzAzOCIsImFpZCI6Ijk4ZTQyODE0LTBlNTAtNDcxZi1iYjE5LWFiYzcwMTY2NjY4MyIsInBjIjoiSWNlTGluayIsIml0IjpmYWxzZSwidmYiOjYzNzI2MDQ4MDAwMDAwMDAwMCwidnQiOjYzNzU3NTg0MDAwMDAwMDAwMH0=.bkcjql9Fu5stLC9xdfbCVeggsGSATYIKkI235xiwhk+dsKBbjlXZat+WwUpEtfWTORDVcrh274/INbyhbB4fB3FFXw2bYiewLBIy/EAmhXwd9WOzITocFoOj8B2l74YNPsYKPJWFj+MacL63e9PPYgHWukc7283ITP0FRgGyXS4=");

        screenOffReceiver = new ScreenOffReceiver();
        registerReceiver(screenOffReceiver, new IntentFilter(Intent.ACTION_SCREEN_OFF));
    }

    public static MedWandApplication getInstance() {
        return medWandApplication;
    }

    public IMedWandComponent getMedWandComponent() {
        return medWandComponent;
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        unregisterReceiver(screenOffReceiver);
    }
}
