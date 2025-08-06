package com.medwand.clientapp.ui.fragments.bluetooth;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import com.medwand.clientapp.databinding.FragmentBleKnownDevicesBinding;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

public class BleKnownDevicesFragment extends Fragment {
    private BleViewModel bleViewModel;
    private FragmentBleKnownDevicesBinding binding;
    private final DeviceCategory deviceCategory;
    //private AvailableDevicesAdapter adapter;
    private MwBleManager.Callback callback;
    private ArrayList<MwBleObject> availableDevices;

    public BleKnownDevicesFragment(DeviceCategory deviceCategory) {
        this.deviceCategory = deviceCategory;
    }

    @Nullable
    @Override
    public @org.jetbrains.annotations.Nullable View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        binding = FragmentBleKnownDevicesBinding.inflate(inflater, container, false);
        if (bleViewModel == null) bleViewModel = new ViewModelProvider(requireActivity()).get(BleViewModel.class);
        //RecyclerView devicesRecycler = binding.recyclerDevices;
        //devicesRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
        availableDevices = new ArrayList<>();
        //adapter = new AvailableDevicesAdapter(getContext(), availableDevices);
        //adapter.setClickListener(this);
        //devicesRecycler.setAdapter(adapter);
        switch (deviceCategory) {
            case BLOOD_PRESSURE:
                binding.textPreviouslyPaired.setText(getString(R.string.we_found_previously_paired_blood_pressure));
                binding.textInstruction.setText(getString(R.string.blood_pressure_turn_on_instruction));
                binding.buttonManualEntry.setText(getString(R.string.go_to_manual_blood_pressure_entry));
                binding.buttonManualEntry.setOnClickListener(v -> bleViewModel.bleNavCommand.postValue(BleViewModel.BleNavigation.BLOOD_PRESSURE_MANUAL_ENTRY));
                break;
            case GLUCOMETER:
                binding.textPreviouslyPaired.setText(getString(R.string.we_found_previously_paired_glucometer));
                binding.textInstruction.setText(getString(R.string.glucometer_turn_on_instruction));
                binding.buttonManualEntry.setText(getString(R.string.go_to_manual_glucometer_entry));
                binding.buttonManualEntry.setOnClickListener(v -> bleViewModel.bleNavCommand.postValue(BleViewModel.BleNavigation.GLUCOMETER_MANUAL_ENTRY));
                break;
            case WEIGHT_SCALE:
                binding.textPreviouslyPaired.setText(getString(R.string.we_found_previously_paired_weight_scale));
                binding.textInstruction.setText(getString(R.string.weight_scale_turn_on_instruction));
                binding.buttonManualEntry.setText(getString(R.string.go_to_manual_weight_scale_entry));
                binding.buttonManualEntry.setOnClickListener(v -> bleViewModel.bleNavCommand.postValue(BleViewModel.BleNavigation.WEIGHT_SCALE_MANUAL_ENTRY));
                break;
            case SPIROMETER:
                binding.textPreviouslyPaired.setText(getString(R.string.we_found_previously_paired_spirometer));
                binding.textInstruction.setText(getString(R.string.spirometer_turn_on_instruction));
                binding.buttonManualEntry.setText(getString(R.string.go_to_manual_spirometer_entry));
                binding.buttonManualEntry.setOnClickListener(v -> bleViewModel.bleNavCommand.postValue(BleViewModel.BleNavigation.SPIROMETER_MANUAL_ENTRY));
                break;
            case UNKNOWN:
                break;
        }
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull @NotNull View view, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        callback = new MwBleManager.Callback();
        handleKnownDevice();
    }

    @Override
    public void onStop() {
        bleViewModel.mwBleManager.unregisterCallback(callback);
        bleViewModel.mwBleManager.stopSearchingKnownDevices();
        super.onStop();
    }

    private void handleKnownDevice() {
        // If we don't have any known devices for a given category, navigate straight to long path
        if (bleViewModel.mwBleManager.getNumberOfKnownDevices(deviceCategory) == 0) {
            navigateToNewDevice();
            return;
        }
        availableDevices.clear();
        //adapter.notifyDataSetChanged();
        //binding.layoutDevices.setVisibility(View.GONE);
        callback.setOnSearchTimeOut(() -> {
            navigateToNewDevice();
            return null;
        });
        callback.setOnKnownDeviceComplete(device -> {
            //Log.d("KnownDevice", "onKnownDeviceConnected callback address: " + device.getAddress());
            availableDevices.add(device);
            // As soon as we find one device go to take reading
            bleViewModel.mwBleManager.stopSearchingKnownDevices();
            if (!device.isOmronBloodPressure() && !device.isForaP20bBloodPressure())
                bleViewModel.mwBleManager.disconnectDevice(device);
            if (device.isForaP20bBloodPressure())
                bleViewModel.bleNavCommand.postValue(BleViewModel.BleNavigation.CLOSE_KNOWN_DEVICES);
            return null;
        });
        callback.setOnDeviceDisconnected(mwBleObject -> {
            if (mwBleObject == bleViewModel.mwBleManager.getCurrentDevice() && !mwBleObject.isForaP20bBloodPressure())
                bleViewModel.bleNavCommand.postValue(BleViewModel.BleNavigation.CLOSE_KNOWN_DEVICES);
            return null;
        });
        callback.setOnKnownDevicesTimerTick(count -> {
            new Handler(Looper.getMainLooper()).post(() -> binding.textCounter.setText(count.toString()));
            return null;
        });
        bleViewModel.mwBleManager.registerCallback(callback);
        if (deviceCategory == DeviceCategory.WEIGHT_SCALE && bleViewModel.mwBleManager.hasPairedWithWeightScale())
            bleViewModel.mwBleManager.searchForKnownDevices(45, deviceCategory);
        else bleViewModel.mwBleManager.searchForKnownDevices(30, deviceCategory);
    }

    private void navigateToNewDevice() {
        Handler handler = new Handler(Looper.getMainLooper());
        //Log.d("KnownDevice", "onSearchTimeOut callback worked");
        bleViewModel.mwBleManager.unregisterCallback(callback);
        if (!availableDevices.isEmpty()){
            handler.post(() -> binding.progressBar.setVisibility(View.GONE));
            return;
        }
        // First attempt -> try again , second attempt -> pair a new device
        handler.post(() -> {

            BleViewModel.BleNavigation destination = null;
            switch (deviceCategory) {
                case GLUCOMETER:
                    destination = BleViewModel.BleNavigation.NEW_GLUCOMETER_WIZARD;
                    break;
                case SPIROMETER:
                    destination = BleViewModel.BleNavigation.NEW_SPIROMETER_WIZARD;
                    break;
                case BLOOD_PRESSURE:
                    destination = BleViewModel.BleNavigation.NEW_BLOOD_PRESSURE_WIZARD;
                    break;
                case WEIGHT_SCALE:
                    destination = BleViewModel.BleNavigation.NEW_WEIGHT_SCALE_WIZARD;
                default:
                    break;
            }
            bleViewModel.bleNavCommand.setValue(destination);
        });
    }
}
