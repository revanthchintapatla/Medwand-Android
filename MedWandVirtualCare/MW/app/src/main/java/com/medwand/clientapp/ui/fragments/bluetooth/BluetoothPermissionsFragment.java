package com.medwand.clientapp.ui.fragments.bluetooth;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.medwand.clientapp.R;
import com.medwand.clientapp.bluetooth.DeviceCategory;
import com.medwand.clientapp.databinding.FragmentBluetoothPermissionsBinding;
import com.medwand.clientapp.ui.fragments.sensors.BaseExamFragment;
import com.medwand.clientapp.utility.Constants;
import com.medwand.clientapp.utility.UtilityManager;
import org.jetbrains.annotations.NotNull;

import static com.medwand.clientapp.utility.Constants.REQUEST_ENABLE_BLUETOOTH;

public class BluetoothPermissionsFragment extends BaseExamFragment {
    private FragmentBluetoothPermissionsBinding binding;
    private DeviceCategory deviceCategory;

    public BluetoothPermissionsFragment(DeviceCategory deviceCategory) {
        this.deviceCategory = deviceCategory;
    }

    @Nullable
    @Override
    public @org.jetbrains.annotations.Nullable View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        binding = FragmentBluetoothPermissionsBinding.inflate(inflater, container, false);
        updateUi();
        binding.buttonNext.setOnClickListener(v -> requestPermission());
        binding.buttonCancel.setOnClickListener(v -> {
            selfExamFragment.switchToHome(null);
            selfExamFragment.onClickId(R.id.buttonSensors);
        });
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull @NotNull View view, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (selfExamFragment != null && !isRemoteExam()) selfExamFragment.stopNavigationLock();
    }

    private void updateUi() {
        if (requiresBluetoothPermission()) binding.textPermission.setText(getString(R.string.bluetooth_permission_required));
        else if (requiresBluetoothEnabled()) binding.textPermission.setText(getString(R.string.bluetooth_enabled_required));
        else {
            switch (deviceCategory) {
                case GLUCOMETER:
                    selfExamFragment.goToGlucometerFragment();
                    break;
                case SPIROMETER:
                    selfExamFragment.goToSpirometerFragment();
                    break;
                case BLOOD_PRESSURE:
                    selfExamFragment.goToBloodPressureFragment();
                    break;
                case WEIGHT_SCALE:
                    selfExamFragment.goToWeightScaleFragment();
                    break;
                default:
                    selfExamFragment.switchToHome(null);
                    selfExamFragment.onClickId(R.id.buttonSensors);
                    break;
            }

        }
    }

    private void requestPermission() {
        String[] permissions = UtilityManager.getBlePermissionListForApiLevel();
        if(requiresBluetoothPermission()) requestPermissions(permissions, Constants.PERMISSION_REQUESTED_BLUETOOTH);
        else if (requiresBluetoothEnabled()) {
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            startActivityForResult(enableBtIntent, REQUEST_ENABLE_BLUETOOTH);
        }
        else updateUi();
    }

    @Override // Respond to enabling bluetooth
    public void onActivityResult(int requestCode, int resultCode, @Nullable @org.jetbrains.annotations.Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // No matter what we get for a response updateUI() to either show another instruction or go to sensor
        if(requestCode == REQUEST_ENABLE_BLUETOOTH) updateUi();
    }

    @Override // Respond to Bluetooth permission
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == Constants.PERMISSION_REQUESTED_BLUETOOTH) updateUi();
    }

    private boolean requiresBluetoothPermission() {
        String[] permissions = UtilityManager.getBlePermissionListForApiLevel();
        return !UtilityManager.hasPermissions(getActivity(), permissions);
    }

    private boolean requiresBluetoothEnabled() {
        BluetoothManager bluetoothManager = (BluetoothManager) getContext().getSystemService(Context.BLUETOOTH_SERVICE);
        BluetoothAdapter bluetoothAdapter = bluetoothManager.getAdapter();
        return !bluetoothAdapter.isEnabled();
    }

    @Override
    public View getCurrentView() {
        return binding.getRoot();
    }
}
