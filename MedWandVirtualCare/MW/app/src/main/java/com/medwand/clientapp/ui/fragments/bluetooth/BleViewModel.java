package com.medwand.clientapp.ui.fragments.bluetooth;
import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;
import com.medwand.clientapp.bluetooth.DeviceCategory;
import com.medwand.clientapp.bluetooth.MwBleManager;
import com.medwand.clientapp.bluetooth.MwBleObject;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class BleViewModel extends AndroidViewModel {
    public MutableLiveData<BleNavigation> bleNavCommand = new MutableLiveData<>(null);
    public MwBleManager mwBleManager;
    // State Properties
    public DeviceCategory selectedDeviceCategory = null;
    public List<MwBleObject> excludedScanDevices = new ArrayList<>();


    public BleViewModel(@NotNull Application application) {
        super(application);
        mwBleManager = new MwBleManager(application);
    }

    public void resetState() {
        selectedDeviceCategory = null;
        excludedScanDevices = new ArrayList<>();
    }

    public enum BleNavigation {
        GLUCOMETER_MANUAL_ENTRY,
        SPIROMETER_MANUAL_ENTRY,
        BLOOD_PRESSURE_MANUAL_ENTRY,
        WEIGHT_SCALE_MANUAL_ENTRY,
        CLOSE_KNOWN_DEVICES,
        GLUCOMETER_FRAGMENT,
        SPIROMETER_FRAGMENT,
        BLOOD_PRESSURE_FRAGMENT,
        WEIGHT_SCALE_FRAGMENT,
        SELECT_SENSOR_DIALOG,
        NEW_GLUCOMETER_WIZARD,
        NEW_BLOOD_PRESSURE_WIZARD,
        NEW_WEIGHT_SCALE_WIZARD,
        NEW_SPIROMETER_WIZARD,
        NEW_DEVICE_SCAN,
        CHECK_FOUND_DEVICE,
        TURN_OFF_DEVICE
    }

//    public enum GlucometerDevices {
//        ACCU_CHEK_GUIDE,
//        ACCU_CHEK_INSTANT,
//        NOT_LISTED
//    }
}
