package com.medwand.clientapp.ui.fragments.sensors;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.lifecycle.Observer;

import com.medwand.clientapp.R;
import com.medwand.clientapp.model.MedWandStatusNaming;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.UtilityManager;

import java.util.Calendar;

/**
 * Created by Yadrian Serrano Garcia on 6/7/22
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class ManualEntryBaseFragment extends BaseExamFragment implements Observer<MedWandStatusNaming> {

    @Override
    public void initView() {
        super.initView();
    }

    @Override
    public void onResume() {
        super.onResume();
        examViewModel.getLiveDataMedWandStatusNaming().observe(getViewLifecycleOwner(), this);
//        iHealthBleHelper.registerCallback(this);
    }

    @Override
    public void onPause() {
        super.onPause();
        if(getActivity() != null)
            UtilityManager.hideKeyboard(getActivity());
    }

    @Override
    public void onChanged(MedWandStatusNaming medWandStatusNaming) {
        if(isRemoteExam()){
            String timestamp = UtilityManager.formatDateTimeStamp(Calendar.getInstance().getTime());
            remoteExamViewModel.getLiveSwitch().sendCommandData("$status!" + medWandStatusNaming.getNamingStatus());
//            remoteExamViewModel.getLiveSwitch().sendCommandData("$read!$" + getSensorName() + "|" + bleSensorConnectionStatus.getNaming() + "|" + timestamp + "|" + getEmptyReading());
        }
    }

    @Override
    public View getCurrentView() {
        return null;
    }

    public void onConnectedToDevice(String mac){
        examViewModel.setLiveDataMedWandStatusNaming(MedWandStatusNaming.CONNECTED);
    }

    public void onPermissionGranted(){

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        switch (requestCode) {
            case Constants.PERMISSION_REQUESTED_BLUETOOTH: {
                if(UtilityManager.allPermissionGranted(grantResults)){
                    onPermissionGranted();
                }else{
                    UtilityManager.showAlert(getActivity(), getString(R.string.error), getString(R.string.location_permission_required), null, null);
                }
                break;
            }
        }

    }

}
