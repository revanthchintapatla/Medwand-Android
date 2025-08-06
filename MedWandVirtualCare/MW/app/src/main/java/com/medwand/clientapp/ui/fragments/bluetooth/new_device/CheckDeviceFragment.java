package com.medwand.clientapp.ui.fragments.bluetooth.new_device;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.medwand.clientapp.R;
import com.medwand.clientapp.bluetooth.DeviceCategory;
import com.medwand.clientapp.bluetooth.MwBleManager;
import com.medwand.clientapp.bluetooth.MwBleObject;
import com.medwand.clientapp.databinding.FragmentCheckDeviceBinding;
import com.medwand.clientapp.ui.fragments.bluetooth.BleViewModel;
import org.jetbrains.annotations.NotNull;

public class CheckDeviceFragment extends Fragment {
    private FragmentCheckDeviceBinding binding;
    private DeviceCategory deviceCategory;
    private BleViewModel bleViewModel;
    private MwBleManager.Callback callback;
    private boolean isDevicePaired = false;

    public CheckDeviceFragment(DeviceCategory deviceCategory) {
        this.deviceCategory = deviceCategory;
    }

    @Nullable
    @Override
    public @org.jetbrains.annotations.Nullable View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        binding = FragmentCheckDeviceBinding.inflate(inflater, container, false);
        if (bleViewModel == null) bleViewModel = new ViewModelProvider(requireActivity()).get(BleViewModel.class);
        String question = "";
        switch (deviceCategory) {
            case BLOOD_PRESSURE:
                question = getString(R.string.is_this_your_blood_pressure);
                break;
            case GLUCOMETER:
                question = getString(R.string.is_this_your_glucometer);
                break;
            case WEIGHT_SCALE:
                question = getString(R.string.is_this_your_weight_scale);
                break;
            case SPIROMETER:
                question = getString(R.string.is_this_your_spirometer);
                break;
            case UNKNOWN:
                break;
        }
        binding.textQuestion.setText(question);
        MwBleObject mwBleObject = bleViewModel.mwBleManager.getCurrentDevice();
        if (mwBleObject != null) {
            binding.textDeviceName.setText(mwBleObject.getDeviceName());
            String manufacturerName = mwBleObject.getManufacturerName();
            String serialNumber = mwBleObject.getSerialNumber();
            String modelNumber = mwBleObject.getModelNumber();
            if (manufacturerName == null || manufacturerName.contains("Manufacturer")) manufacturerName = "N/A";
            if (serialNumber == null || serialNumber.contains("Serial")) serialNumber = "N/A";
            if (modelNumber == null || modelNumber.contains("Model")) modelNumber = "N/A";
            binding.textManufacturer.setText(manufacturerName);
            binding.textSerialNumber.setText(serialNumber);
            binding.textModelNumber.setText(modelNumber);
            binding.buttonYes.setOnClickListener(v -> {
                setUiPleaseWait();
                bleViewModel.mwBleManager.finishPairingDevice(mwBleObject);
            });
            binding.buttonNo.setOnClickListener(v -> {
                bleViewModel.excludedScanDevices.add(mwBleObject);
                bleViewModel.mwBleManager.disconnectDevice(mwBleObject);
                bleViewModel.bleNavCommand.postValue(BleViewModel.BleNavigation.NEW_DEVICE_SCAN);
            });
        }
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull @NotNull View view, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        callback = new MwBleManager.Callback();
        callback.setOnNewDeviceConnected(mwBleObject -> {
            Log.d("CheckDevice", "Paired device: " + mwBleObject.getAddress());
            isDevicePaired = true;
            if (!mwBleObject.isOmronBloodPressure())
                bleViewModel.mwBleManager.disconnectDevice(mwBleObject);
            bleViewModel.bleNavCommand.postValue(BleViewModel.BleNavigation.TURN_OFF_DEVICE);
            return null;
        });
        callback.setOnDeviceDisconnected(mwBleObject -> {
            Log.d("CheckDevice", "Device Disconnected: " + mwBleObject.getAddress());
            bleViewModel.mwBleManager.stopScanning();
            if (!isDevicePaired) bleViewModel.bleNavCommand.postValue(BleViewModel.BleNavigation.NEW_DEVICE_SCAN);
            return null;
        });
        bleViewModel.mwBleManager.registerCallback(callback);
    }

    private void setUiPleaseWait() {
        binding.layoutCheckDeviceContainer.setVisibility(View.GONE);
        binding.layoutPleaseWait.setVisibility(View.VISIBLE);
    }

    @Override
    public void onStop() {
        if(callback != null) bleViewModel.mwBleManager.unregisterCallback(callback);
        super.onStop();
    }
}
