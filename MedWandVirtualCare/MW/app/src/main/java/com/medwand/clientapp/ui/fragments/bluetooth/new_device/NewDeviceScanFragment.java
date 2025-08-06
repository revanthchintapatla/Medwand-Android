package com.medwand.clientapp.ui.fragments.bluetooth.new_device;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import com.medwand.clientapp.databinding.FragmentBleNewDeviceScanBinding;
import com.medwand.clientapp.ui.dialogs.GenericAlertDialog;
import com.medwand.clientapp.ui.fragments.bluetooth.BleViewModel;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import org.jetbrains.annotations.NotNull;

public class NewDeviceScanFragment extends Fragment {
    private FragmentBleNewDeviceScanBinding binding;
    private BleViewModel bleViewModel;
    private DeviceCategory deviceCategory;
    private MwBleManager.Callback callback;
    private boolean isDeviceFound = false;
    private int retryCount = 0;

    public NewDeviceScanFragment(DeviceCategory deviceCategory) {
        this.deviceCategory = deviceCategory;
        callback = new MwBleManager.Callback();
    }

    @Nullable
    @Override
    public @org.jetbrains.annotations.Nullable View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        binding = FragmentBleNewDeviceScanBinding.inflate(inflater, container, false);
        if (bleViewModel == null) bleViewModel = new ViewModelProvider(requireActivity()).get(BleViewModel.class);
        switch (deviceCategory) {
            case BLOOD_PRESSURE:
                binding.textHeader.setText(getString(R.string.did_not_find_blood_pressure));
                binding.textNewDeviceInstruction.setText(getString(R.string.blood_pressure_pairing_mode));
                binding.textReferToManual.setText(getString(R.string.blood_pressure_refer_to_manual));
                binding.buttonManualEntry.setText(getString(R.string.go_to_manual_blood_pressure_entry));
                break;
            case GLUCOMETER:
                binding.textHeader.setText(getString(R.string.did_not_find_glucometer));
                binding.textNewDeviceInstruction.setText(getString(R.string.glucometer_pairing_mode));
                binding.textReferToManual.setText(getString(R.string.glucometer_refer_to_manual));
                binding.buttonManualEntry.setText(getString(R.string.go_to_manual_glucometer_entry));
                break;
            case WEIGHT_SCALE:
                binding.textHeader.setText(getString(R.string.did_not_find_weight_scale));
                binding.textNewDeviceInstruction.setText(getString(R.string.weight_scale_pairing_mode));
                binding.textReferToManual.setText(getString(R.string.weight_scale_refer_to_manual));
                binding.buttonManualEntry.setText(getString(R.string.go_to_manual_weight_scale_entry));
                break;
            case SPIROMETER:
                binding.textHeader.setText(getString(R.string.did_not_find_spirometer));
                binding.textNewDeviceInstruction.setText(getString(R.string.spirometer_pairing_mode));
                binding.textReferToManual.setText(getString(R.string.spirometer_refer_to_manual));
                binding.buttonManualEntry.setText(getString(R.string.go_to_manual_spirometer_entry));
                break;
            case UNKNOWN:
                break;
        }

        binding.buttonCancel.setOnClickListener(v -> {
            bleViewModel.mwBleManager.stopScanning();
            bleViewModel.resetState();
            bleViewModel.bleNavCommand.postValue(BleViewModel.BleNavigation.SELECT_SENSOR_DIALOG);
        });
        binding.buttonManualEntry.setOnClickListener(v -> {
            bleViewModel.mwBleManager.stopScanning();
            bleViewModel.resetState();
            switch (deviceCategory) {
                case BLOOD_PRESSURE:
                    bleViewModel.bleNavCommand.postValue(BleViewModel.BleNavigation.BLOOD_PRESSURE_MANUAL_ENTRY);
                    break;
                case GLUCOMETER:
                    bleViewModel.bleNavCommand.postValue(BleViewModel.BleNavigation.GLUCOMETER_MANUAL_ENTRY);
                    break;
                case WEIGHT_SCALE:
                    bleViewModel.bleNavCommand.postValue(BleViewModel.BleNavigation.WEIGHT_SCALE_MANUAL_ENTRY);
                    break;
                case SPIROMETER:
                    bleViewModel.bleNavCommand.postValue(BleViewModel.BleNavigation.SPIROMETER_MANUAL_ENTRY);
                    break;
                case UNKNOWN:
                    break;
            }

        });
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull @NotNull View view, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        startScanning();
    }

    private void startScanning() {
        bleViewModel.mwBleManager.stopScanning();
        callback.setOnScanDiscoveredDevice(device -> {
            Handler handler = new Handler(Looper.getMainLooper());
            Log.d("NewDevice", "onScanDiscoveredDevice() address: " + device.getAddress());
            handler.post(() -> checkFoundDevice(device));
            bleViewModel.mwBleManager.stopScanning();
            return null;
        });

        callback.setOnStatusCode(status -> {
            Log.d("NewDevice", "onStatusCode() status: " + status);
            if (status == null) return null;
            switch (status) {
                case 133:
                case 19:
                case 22: // We get status 22 when the tablet is paired but the device is not causing the connection to fail
                    if (!isDeviceFound) {
                        retryCount++;
                        if (retryCount < 3) {
                            try {
                                Thread.sleep(10000);
                            } catch (InterruptedException e) {
                                throw new RuntimeException(e);
                            }
                            startScanning();
                        }
                        else {
                            new Handler(Looper.getMainLooper()).post(() -> {
                                String message = "";
                                switch (deviceCategory) {
                                    case BLOOD_PRESSURE:
                                        message = getString(R.string.having_trouble_pairing_blood_pressure);
                                        break;
                                    case GLUCOMETER:
                                        message = getString(R.string.having_trouble_pairing_glucometer);
                                        break;
                                    case WEIGHT_SCALE:
                                        message = getString(R.string.having_trouble_pairing_weight_scale);
                                        break;
                                    case SPIROMETER:
                                        message = getString(R.string.having_trouble_pairing_spirometer);
                                        break;
                                }
                                GenericAlertDialog genericAlertDialog = new GenericAlertDialog(requireActivity(), getString(R.string.error), message, getString(R.string.ok),
                                        v -> handleResetFragment(), null, null);
                                genericAlertDialog.show();
                            });
                        }
                    }
                    break;
            }
            return null;
        });

        bleViewModel.mwBleManager.registerCallback(callback);
        bleViewModel.mwBleManager.searchForNewDevices(deviceCategory, bleViewModel.excludedScanDevices);
    }

    private void handleResetFragment() {
        retryCount = 0;
        startScanning();
    }

    private void checkFoundDevice(MwBleObject device) {
        if (isDeviceFound) return;
        isDeviceFound = true;
        if (bleViewModel.excludedScanDevices.contains(device)) {
            isDeviceFound = false;
            return;
        }
        bleViewModel.bleNavCommand.postValue(BleViewModel.BleNavigation.CHECK_FOUND_DEVICE);
    }

    @Override
    public void onStop() {
        if (bleViewModel != null && callback != null) bleViewModel.mwBleManager.unregisterCallback(callback);
        super.onStop();
    }
}
