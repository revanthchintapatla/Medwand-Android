package com.medwand.clientapp.ui.fragments.bluetooth.new_device;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import com.medwand.clientapp.R;
import com.medwand.clientapp.bluetooth.DeviceCategory;
import com.medwand.clientapp.databinding.FragmentBleNewDeviceWizardBinding;
import com.medwand.clientapp.ui.fragments.bluetooth.BleViewModel;
import com.medwand.clientapp.ui.fragments.sensors.BaseExamFragment;
import org.jetbrains.annotations.NotNull;

public class BleNewDeviceWizardFragment extends BaseExamFragment {
    private FragmentBleNewDeviceWizardBinding binding;
    private BleViewModel bleViewModel;
    private DeviceCategory deviceCategory;

    public BleNewDeviceWizardFragment(DeviceCategory deviceCategory) {
        this.deviceCategory = deviceCategory;
    }

    @Nullable
    @Override
    public @org.jetbrains.annotations.Nullable View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        binding = FragmentBleNewDeviceWizardBinding.inflate(inflater, container, false);
        if (bleViewModel == null) bleViewModel = new ViewModelProvider(requireActivity()).get(BleViewModel.class);
        bleViewModel.selectedDeviceCategory = deviceCategory;
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull @NotNull View view, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        openNewDeviceScan();
        bleViewModel.bleNavCommand.observe(getViewLifecycleOwner(), bleNavigation -> {
            if (bleNavigation == null) return;
            switch (bleNavigation) {
                case GLUCOMETER_FRAGMENT:
                    selfExamFragment.goToGlucometerFragment();
                    break;
                case SPIROMETER_FRAGMENT:
                    selfExamFragment.goToSpirometerFragment();
                    break;
                case BLOOD_PRESSURE_FRAGMENT:
                    selfExamFragment.goToBloodPressureFragment();
                    break;
                case WEIGHT_SCALE_FRAGMENT:
                    selfExamFragment.goToWeightScaleFragment();
                    break;
                case SELECT_SENSOR_DIALOG:
                    if (isRemoteExam()) {
                        if (remoteExamViewModel != null) remoteExamViewModel.sendSelectSensorCommand();
                    }
                    else {
                        selfExamFragment.switchToHomeShowSelectSensor(null);
                    }
                    break;
                case NEW_DEVICE_SCAN:
                    openNewDeviceScan();
                    break;
                case CHECK_FOUND_DEVICE:
                    openCheckDevice();
                    break;
                case TURN_OFF_DEVICE:
                    openTurnOffDevice();
                    break;
                case BLOOD_PRESSURE_MANUAL_ENTRY:
                    selfExamFragment.goToBloodPressureManualEntry();
                    break;
                case GLUCOMETER_MANUAL_ENTRY:
                    selfExamFragment.goToGlucometerManualEntry();
                    break;
                case WEIGHT_SCALE_MANUAL_ENTRY:
                    selfExamFragment.goToWeightScaleManualEntry();
                    break;
                case SPIROMETER_MANUAL_ENTRY:
                    selfExamFragment.goToSpirometerManualEntry();
                    break;
            }
            bleViewModel.bleNavCommand.postValue(null);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (selfExamFragment != null && !isRemoteExam()) selfExamFragment.stopNavigationLock();
    }

    private void openNewDeviceScan() {
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frameWizard, new NewDeviceScanFragment(bleViewModel.selectedDeviceCategory));
        fragmentTransaction.commit();
    }

    private void openCheckDevice() {
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frameWizard, new CheckDeviceFragment(bleViewModel.selectedDeviceCategory));
        fragmentTransaction.commit();
    }

    private void openTurnOffDevice() {
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frameWizard, new TurnOffDeviceFragment(bleViewModel.selectedDeviceCategory));
        fragmentTransaction.commit();
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }
}
