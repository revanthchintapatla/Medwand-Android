package com.medwand.clientapp.ui.fragments.bluetooth.new_device;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.medwand.clientapp.R;
import com.medwand.clientapp.bluetooth.DeviceCategory;
import com.medwand.clientapp.databinding.FragmentBleTurnOffBinding;
import com.medwand.clientapp.ui.fragments.bluetooth.BleViewModel;
import org.jetbrains.annotations.NotNull;

public class TurnOffDeviceFragment extends Fragment {
    private FragmentBleTurnOffBinding binding;
    private DeviceCategory deviceCategory;
    private BleViewModel bleViewModel;

    public TurnOffDeviceFragment(DeviceCategory deviceCategory) { this.deviceCategory = deviceCategory; }

    @Nullable
    @Override
    public @org.jetbrains.annotations.Nullable View onCreateView(@NonNull @NotNull LayoutInflater inflater, @Nullable @org.jetbrains.annotations.Nullable ViewGroup container, @Nullable @org.jetbrains.annotations.Nullable Bundle savedInstanceState) {
        binding = FragmentBleTurnOffBinding.inflate(inflater, container, false);
        if (bleViewModel == null) bleViewModel = new ViewModelProvider(requireActivity()).get(BleViewModel.class);
        String turnOffText = "";
        switch (deviceCategory) {
            case GLUCOMETER:
                turnOffText = getString(R.string.turn_off_glucometer);
                break;
            case SPIROMETER:
                turnOffText = getString(R.string.turn_off_spirometer);
                break;
            case BLOOD_PRESSURE:
                turnOffText = getString(R.string.turn_off_blood_pressure);
                break;
            case WEIGHT_SCALE:
                turnOffText = getString(R.string.turn_off_weight_scale);
                break;
        }
        binding.textTurnOff.setText(turnOffText);
        binding.buttonDone.setOnClickListener(v -> {
            switch (deviceCategory) {
                case BLOOD_PRESSURE:
                    bleViewModel.bleNavCommand.postValue(BleViewModel.BleNavigation.BLOOD_PRESSURE_FRAGMENT);
                    break;
                case GLUCOMETER:
                    bleViewModel.bleNavCommand.postValue(BleViewModel.BleNavigation.GLUCOMETER_FRAGMENT);
                    break;
                case WEIGHT_SCALE:
                    bleViewModel.bleNavCommand.postValue(BleViewModel.BleNavigation.WEIGHT_SCALE_FRAGMENT);
                    break;
                case SPIROMETER:
                    bleViewModel.bleNavCommand.postValue(BleViewModel.BleNavigation.SPIROMETER_FRAGMENT);
                    break;
                case UNKNOWN:
                    break;
            }

        });
        return binding.getRoot();
    }
}
