package com.medwand.clientapp.ui.fragments.sensors;

import android.app.Activity;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Observer;

import com.medwand.clientapp.model.GenericCharacteristic;
import com.medwand.clientapp.R;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.UtilityManager;


import java.util.Calendar;

/**
 * Created by Yadrian Serrano Garcia on 11/3/21
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public abstract class BleBaseFragment extends BaseExamFragment implements Observer<MedWandStatusNaming> {

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
//        examViewModel.getLiveDataBleSensorConnectionStatus().observe(getViewLifecycleOwner(), this);
    }

    @Override
    public void onResume() {
        super.onResume();
        examViewModel.getLiveDataMedWandStatusNaming().observe(getViewLifecycleOwner(), this);

//        if(isRemoteExam() && firstTimeResumingTheView) {
//            remoteExamViewModel.getLiveSwitch().sendCommand("$status!" + getString(R.string.waiting_for_device_selection) + "|true");
//            firstTimeResumingTheView = true;
//        }

    }

    @Override
    public void onPause() {
        super.onPause();
        hideDialog();
    }

    @Override
    public View getCurrentView() {
        return null;
    }


    public void onDeviceFound(BluetoothDevice btDevice){}

    public void onBleDataUpdate(GenericCharacteristic genericCharacteristic) {}

    public void onBleDeviceConnected(){
        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.CONNECTED);
    }

    public void onBleDeviceDisconnected(){
        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.NO_STARTED);
        SelfExamFragment.sensorButtonsEnabled = true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        switch (requestCode) {
            case Constants.PERMISSION_REQUESTED_BLUETOOTH: {
                if(UtilityManager.allPermissionGranted(grantResults)){
                    //mwBleConnection.startBleConnection();
                }else{
                    UtilityManager.showAlert(getActivity(), getString(R.string.error), getString(R.string.location_permission_required), null, null);
                }
                break;
            }
        }

    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if(requestCode == Constants.REQUEST_START_SCANNING || requestCode == Constants.REQUEST_ENABLE_BLUETOOTH){
            if(resultCode == Activity.RESULT_OK){
                //mwBleConnection.initBluetooth();
            }else{
                UtilityManager.showAlert(getActivity(), getString(R.string.error), getString(R.string.bluetooth_enabled_required), null, null);
            }
        }

    }

    public abstract String getSensorName();

    @Override
    public void onChanged(MedWandStatusNaming medWandStatusNaming) {
        if(isRemoteExam()){
            String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
            remoteExamViewModel.getLiveSwitch().sendCommandData("$status!" + medWandStatusNaming.getNamingStatus());
//            remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$" + getSensorName() + "|" + bleSensorConnectionStatus.getNaming() + "|" + timestamp + "|" + getEmptyReading());
        }
    }

    public String getEmptyReading(){
        return "<-->";
    }
}
