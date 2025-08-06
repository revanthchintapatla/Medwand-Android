package com.medwand.clientapp.data;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import android.net.Uri;

import mw.medwandcomm.UpdaterStatus;

/**
 * Created by Yadrian Serrano Garcia on 8/27/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class SoftwareUpgradeViewModel extends ViewModel {
    private MutableLiveData<Boolean> isRunningFirmwareUpdate = new MutableLiveData<>();
    private MutableLiveData<Boolean> showDotsAnimation = new MutableLiveData<>();
    private MutableLiveData<Uri> liveDataFileUri = new MutableLiveData<>();
    private MutableLiveData<UpdaterStatus> liveDataPreviousFirmwareStatus = new MutableLiveData<>();
    private MutableLiveData<Boolean> liveDataDeleteTheFile = new MutableLiveData<>();

    public SoftwareUpgradeViewModel() {
        isRunningFirmwareUpdate.setValue(false);
        showDotsAnimation.setValue(false);
        liveDataDeleteTheFile.setValue(true);
    }

    public void setFileUri(Uri uri){
        liveDataFileUri.setValue(uri);
    }

    public Uri getFileUri(){
        return liveDataFileUri.getValue();
    }

    public UpdaterStatus getPreviousFirmwareStatus(){
        return liveDataPreviousFirmwareStatus.getValue();
    }

    public void setMWFirmwareUpdateStatus(UpdaterStatus status){
        liveDataPreviousFirmwareStatus.postValue(status);
    }

    public boolean isRunningFirmwareUpdate() {
        return isRunningFirmwareUpdate.getValue();
    }

    public void setIsRunningFirmwareUpdate(boolean isRunning) {
        isRunningFirmwareUpdate.setValue(isRunning);
    }

    public boolean getShowDotsAnimation() {
        return showDotsAnimation.getValue();
    }

    public void setShowDotsAnimation(boolean show) {
        showDotsAnimation.setValue(show);
    }

    public void setDeleteTheFile(boolean deleteTheFile) {
        if(this.liveDataDeleteTheFile == null)
            this.liveDataDeleteTheFile = new MutableLiveData<>();
        this.liveDataDeleteTheFile.setValue(deleteTheFile);
    }

    public MutableLiveData<Boolean> getLiveDataDeleteTheFile() {
        return liveDataDeleteTheFile;
    }
}
