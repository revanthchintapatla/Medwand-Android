package com.medwand.clientapp.data;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

/**
 * Created by Yadrian Serrano Garcia on 8/27/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class ConnectToDeviceViewModel extends ViewModel {
    private MutableLiveData<Boolean> isConnecting = new MutableLiveData<>();

    public ConnectToDeviceViewModel() {
        isConnecting.setValue(false);
    }

    public void setIsConnecting(boolean value){
        isConnecting.setValue(value);
    }

    public boolean isConnecting(){
        return isConnecting.getValue();
    }
}
